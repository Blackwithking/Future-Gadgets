package com.futuregadgets.gadget;

import com.futuregadgets.FutureGadgets;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 每道具 TOML 配置 + 黑白名单(GADGET_CANDIDATES.md §2)。
 *
 * 结构:
 * - {@code [gadgets]} 全局段:whitelist / blacklist / defaultEnabled / dangerousDefault / existing;
 * - 每道具一段 {@code [gadgets.<id>]}:enabled / energyCost / cooldownTicks,
 *   默认值取自 {@link GadgetType} 常量,服主可按道具覆盖。
 *
 * 线程模型:所有读取走一份 volatile 快照,由 {@link #refresh()} 整体重建。
 * 配置首次加载(Loading)在加载线程上同步重建;
 * 热重载(Reloading)发生在 NightConfig 的文件监视线程上,绝不能在该线程读值,
 * 只置脏标记,由下一次 isEnabled/resolved* 调用在逻辑线程上惰性重建。
 */
@Mod.EventBusSubscriber(modid = FutureGadgets.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class GadgetConfig {
    private GadgetConfig() {
    }

    /**
     * 已存在于存档/背包里的被禁用道具的处理方式(§2.2 existing)。
     * 下一 wave 的 reload/存量清理逻辑消费,本 wave 只定义与读取。
     */
    public enum GadgetExisting {
        /** 保留物品但不可使用。 */
        KEEP,
        /** 删除物品。 */
        REMOVE,
        /** 转化为 FP。 */
        CONVERT
    }

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    // ---- [gadgets] 全局段(§2.2) ----
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> WHITELIST;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLACKLIST;
    private static final ForgeConfigSpec.BooleanValue DEFAULT_ENABLED;
    private static final ForgeConfigSpec.BooleanValue DANGEROUS_DEFAULT;
    private static final ForgeConfigSpec.EnumValue<GadgetExisting> EXISTING;

    // ---- 每道具段 [gadgets.<id>]:开关/能量/冷却 ----
    private static final Map<GadgetType, ForgeConfigSpec.BooleanValue> ENABLED =
            new EnumMap<>(GadgetType.class);
    private static final Map<GadgetType, ForgeConfigSpec.IntValue> ENERGY_COST =
            new EnumMap<>(GadgetType.class);
    private static final Map<GadgetType, ForgeConfigSpec.IntValue> COOLDOWN_TICKS =
            new EnumMap<>(GadgetType.class);

    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("gadgets");
        WHITELIST = BUILDER
                .comment("白名单:为空表示不启用白名单;非空时只有列表里的道具启用。",
                        "条目写注册名,可带 futuregadgets: 前缀,也可直接写裸 id。")
                .defineList("whitelist", Collections.<String>emptyList(), entry -> entry instanceof String);
        BLACKLIST = BUILDER
                .comment("黑名单:永远禁用,优先级高于白名单。条目格式同白名单。")
                .defineList("blacklist", Collections.<String>emptyList(), entry -> entry instanceof String);
        DEFAULT_ENABLED = BUILDER
                .comment("没有出现在黑白名单里的道具是否默认启用(§2.3 第 3 步)。")
                .define("defaultEnabled", true);
        DANGEROUS_DEFAULT = BUILDER
                .comment("带 DANGEROUS 标签的道具是否默认启用(§2.3 第 4 步)。")
                .define("dangerousDefault", false);
        EXISTING = BUILDER
                .comment("已在存档/背包里的被禁用道具怎么处理:KEEP 保留但不可用 / REMOVE 删除 / CONVERT 转 FP。")
                .defineEnum("existing", GadgetExisting.KEEP);
        // 每道具一段 [gadgets.<id>]:默认值取自 GadgetType 常量,服主可按道具覆盖。
        for (GadgetType type : GadgetType.values()) {
            BUILDER.push(type.id());
            ENABLED.put(type, BUILDER
                    .comment("本道具是否启用(§2.3 判定的最后一步)。")
                    .define("enabled", true));
            ENERGY_COST.put(type, BUILDER
                    .comment("每次使用的未来能量消耗。")
                    .defineInRange("energyCost", type.energyCost(), 0, 100000));
            COOLDOWN_TICKS.put(type, BUILDER
                    .comment("使用后的冷却 tick 数。")
                    .defineInRange("cooldownTicks", type.cooldownTicks(), 0, 24000));
            BUILDER.pop();
        }
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    /**
     * 配置快照:一次原子读取的全部判定输入。
     * 重建时整体替换 volatile 引用,读取方永远看到一致视图,不会读到半新半旧的配置。
     */
    private static final class Snapshot {
        final Set<String> blacklist;
        final Set<String> whitelist;
        final boolean defaultEnabled;
        final boolean dangerousDefault;
        final GadgetExisting existing;
        final Map<GadgetType, Boolean> enabled = new EnumMap<>(GadgetType.class);
        final Map<GadgetType, Integer> energyCost = new EnumMap<>(GadgetType.class);
        final Map<GadgetType, Integer> cooldownTicks = new EnumMap<>(GadgetType.class);

        Snapshot(Set<String> blacklist, Set<String> whitelist, boolean defaultEnabled,
                 boolean dangerousDefault, GadgetExisting existing) {
            this.blacklist = blacklist;
            this.whitelist = whitelist;
            this.defaultEnabled = defaultEnabled;
            this.dangerousDefault = dangerousDefault;
            this.existing = existing;
        }
    }

    /**
     * 类加载早于配置文件读取,先以代码内置默认值(全启用、GadgetType 常量数值)占位,
     * Loading 事件到达后由 refresh() 覆盖为配置值;此后所有读取都走快照。
     */
    private static volatile Snapshot snapshot = defaultSnapshot();

    /** NightConfig 文件监视线程热重载后置位,由下一次读取在逻辑线程上消费。 */
    private static volatile boolean dirty;

    /** 代码内置默认值快照:不触碰任何 ConfigValue,可在配置加载前安全调用。 */
    private static Snapshot defaultSnapshot() {
        Snapshot result = new Snapshot(Set.of(), Set.of(), true, false, GadgetExisting.KEEP);
        for (GadgetType type : GadgetType.values()) {
            result.enabled.put(type, true);
            result.energyCost.put(type, type.energyCost());
            result.cooldownTicks.put(type, type.cooldownTicks());
        }
        return result;
    }

    /** 从已加载的配置值构建新快照;名单条目统一规范化后入快照。 */
    private static Snapshot buildSnapshot() {
        Snapshot result = new Snapshot(normalizeAll(BLACKLIST.get()), normalizeAll(WHITELIST.get()),
                DEFAULT_ENABLED.get(), DANGEROUS_DEFAULT.get(), EXISTING.get());
        for (GadgetType type : GadgetType.values()) {
            result.enabled.put(type, ENABLED.get(type).get());
            result.energyCost.put(type, ENERGY_COST.get(type).get());
            result.cooldownTicks.put(type, COOLDOWN_TICKS.get(type).get());
        }
        return result;
    }

    private static Set<String> normalizeAll(List<? extends String> raw) {
        Set<String> result = new HashSet<>();
        for (String entry : raw) {
            result.add(normalize(entry));
        }
        return result;
    }

    /** 规范化名单条目:去首尾空白 → 转小写 → 去可选的 futuregadgets: 前缀,保留裸 id。 */
    private static String normalize(String raw) {
        String id = raw.trim().toLowerCase(Locale.ROOT);
        String prefix = FutureGadgets.MOD_ID + ":";
        if (id.startsWith(prefix)) {
            id = id.substring(prefix.length());
        }
        return id;
    }

    /**
     * 同步重建快照。先清脏位再构建:构建期间若再次触发 Reloading 会重新置位,
     * 下一次调用会再重建一次,事件不会丢失。
     */
    private static void refresh() {
        dirty = false;
        snapshot = buildSnapshot();
    }

    /** 读取入口:配置被热重载过时,先在调用方线程上惰性重建快照。 */
    private static void consumeDirty() {
        if (dirty) {
            refresh();
        }
    }

    /**
     * §2.3 判定顺序(任一步不通过即禁用):
     * 1) 黑名单命中 → 永远禁用(优先级最高);
     * 2) 白名单非空 → 只放行白名单内的道具;
     * 3) 未列入黑白名单的道具看 defaultEnabled(全局默认开关);
     * 4) 危险道具(dangerous 标记)看 dangerousDefault;
     * 5) 以上全部通过 → 看每道具的 enabled 配置值。
     */
    public static boolean isEnabled(GadgetType type) {
        consumeDirty();
        Snapshot current = snapshot;
        String id = type.id();
        if (current.blacklist.contains(id)) {
            return false;
        }
        boolean whitelisted = current.whitelist.contains(id);
        if (!current.whitelist.isEmpty() && !whitelisted) {
            return false;
        }
        if (!whitelisted && !current.defaultEnabled) {
            return false;
        }
        if (type.dangerous() && !current.dangerousDefault) {
            return false;
        }
        return current.enabled.get(type);
    }

    /** 每道具解析后的能量消耗(默认与 GadgetType 常量一致)。 */
    public static int resolvedEnergy(GadgetType type) {
        consumeDirty();
        return snapshot.energyCost.get(type);
    }

    /** 每道具解析后的冷却 tick 数(默认与 GadgetType 常量一致)。 */
    public static int resolvedCooldown(GadgetType type) {
        consumeDirty();
        return snapshot.cooldownTicks.get(type);
    }

    /** 被禁用道具的存量处理方式(§2.2 existing,下一 wave 的 reload/清理逻辑消费)。 */
    public static GadgetExisting existing() {
        consumeDirty();
        return snapshot.existing;
    }

    /** 同步强制重建快照:下一 wave 的 /futuregadgets reload 命令在服务端线程调用。 */
    public static void forceReload() {
        refresh();
    }

    /**
     * 配置首次加载:在配置加载流程的线程上同步重建快照。
     * 必须按 spec 过滤:ModConfigEvent 对每个已注册配置各发一次,
     * Config.SPEC 先加载时本 spec 尚未就绪,不过滤直接读值会崩溃。
     */
    @SubscribeEvent
    public static void onLoading(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() != SPEC) {
            return;
        }
        refresh();
    }

    /**
     * 配置热重载:回调发生在 NightConfig 的文件监视线程上,
     * NightConfig 非线程安全,绝不能在该线程读取配置值;
     * 只置脏标记,由下一次 isEnabled/resolved* 调用在逻辑线程上惰性重建快照。
     */
    @SubscribeEvent
    public static void onReloading(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() != SPEC) {
            return;
        }
        try {
            dirty = true;
        } catch (Throwable t) {
            FutureGadgets.LOGGER.error("GadgetConfig: 置热重载脏标记失败", t);
        }
    }
}
