# 新增道具作业指导 / GADGET_AUTHORING

> 适用：22世纪未来道具（Future Gadgets）· Forge 1.20.1 · Java 17
> 依据：`GADGET_CANDIDATES.md`（原著考据版）、`GADGETS.md`（已实现清单）、`AGENTS.md`（项目约束）
> 定位：**以后所有新道具都按本文件执行**。本文件与代码冲突时，以代码为准，并回来修正本文件。

## 0. 三条铁律

1. **效果跟着原著走，不跟着中文名走。** 立项前必须查 `GADGET_CANDIDATES.md` 里该条的「日文原名 / 首次出处 / 原著效果」；标「未确认」的先定名，不许按名字臆测。
2. **id 是唯一事实源。** 注册名、贴图名、配方名、语言键后缀、枚举 id 全部使用同一个 `GadgetType.id()`。
3. **服务端权威。** 玩法逻辑放服务端；`client/` 只做界面与渲染，专用服务器不得加载客户端类。

## 1. 选型与立项（写代码之前）

### 1.1 从哪里选

- 打开 `GADGET_CANDIDATES.md` §5，按分类挑候选。
- 优先级：**置信度高 → 评级 S/A → 能复用现有系统**（口袋解锁、FP 能量、冷却、黑白名单、状态包）。
- 先看 §0.3 的合并/改名清单，别把同一件道具做成两个。
- 已实现清单以 `GadgetType.values()` 为准，不要以 README 的历史数字为准。

### 1.2 立项工作单（必须先填完）

```text
中文名：
日文原名：
首次出处（漫画卷/话 或 动画集/电影）：
原著效果（2-4 句）：
Minecraft 化差异（哪些原著机制不做/等价替换）：
能量消耗：        冷却（tick）：
dangerous（默认关？）：      exclusiveGroup（如 head）：
opensFilterGui（仅壁垒球类）： 
需要新方块 / 实体 / 网络包 / GUI：
评级（S/A/B/C/D）：
验收场景（1-2 条，可观察的结果）：
```

### 1.3 先做一致性检查

- 搜一遍 `GadgetType.java`：id、中文名、效果是否已存在。
- 需要新方块/实体/网络包时，先确认是否已有同类实现可复用（任意门、云朵、竹马、雷达）。
- 破坏平衡不是否决理由：用 `dangerous` + `dangerousDefault=false` 或黑白名单处理。

## 2. 五步落地

> 框架已经就位：新增道具**不需要**改 `ModItems`、不需要手写 item 模型、不需要改配置类。

### Step 1 — `GadgetType` 加枚举

文件：`src/main/java/com/futuregadgets/gadget/GadgetType.java`

```java
EXAMPLE("example", 60, 200, false, false, null, false),
```

构造参数（按顺序）：

| 参数 | 类型 | 含义 | 约定 |
|---|---|---|---|
| `id` | String | 注册名 / 贴图名 / 配方名 / 语言键后缀 | 小写 snake_case，全模组唯一 |
| `energyCost` | int | 每次使用消耗 FP | 默认值，可被 `futuregadgets-gadgets.toml` 覆盖 |
| `cooldownTicks` | int | 使用后冷却 | 20 tick = 1 秒；默认值可被配置覆盖 |
| `toggle` | boolean | 开关型标记 | **当前运行时不消费**，仅语义/预留；开关判定请自己用 `PocketData.isActive` |
| `dangerous` | boolean | 危险道具 | `dangerousDefault=false` 时默认禁用 |
| `exclusiveGroup` | String/null | 互斥组 | 如 `"head"`：同组激活会互相顶掉（`PocketData.setActive` 内处理） |
| `opensFilterGui` | boolean | 是否打开过滤 GUI | 目前仅壁垒球；客户端潜行点击时使用 |

注意：
- `id` 一旦发布不要改名（存档/配方/语言/测试都依赖它）。
- 能量/冷却先给合理默认值，调参交给配置。

### Step 2 — 写实现类

目录：`src/main/java/com/futuregadgets/gadget/impl/`
命名：`<中文名拼音或英文名>Gadget.java`，如 `AirCannonGadget`。

#### 2.1 一次性道具（`Gadget`）

```java
package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;

/** 一句话：原著效果 + MC 化方式。 */
public final class ExampleGadget implements Gadget {
    @Override
    public GadgetType type() {
        return GadgetType.EXAMPLE;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        // 1) 先扣能量：失败会自动提示并返回 false
        if (!ctx.spendEnergy()) {
            return false;
        }
        // 2) 只做服务端逻辑：伤害、方块、实体、粒子、音效
        //    ctx.player() / ctx.data() / ctx.now() 可用
        // 3) 成功才进冷却
        ctx.setCooldown();
        ctx.feedback("message.futuregadgets.example_used", true);
        return true;
    }
}
```

#### 2.2 持续状态道具（同时实现 `StatefulGadget`）

```java
package com.futuregadgets.gadget.impl;

import com.futuregadgets.gadget.Gadget;
import com.futuregadgets.gadget.GadgetContext;
import com.futuregadgets.gadget.GadgetType;
import com.futuregadgets.gadget.StatefulGadget;
import com.futuregadgets.pocket.PocketData;
import com.futuregadgets.pocket.PocketHelper;
import net.minecraft.server.level.ServerPlayer;

/** 持续型：用 PocketData.active 记开关，每 tick 结算。 */
public final class ExampleStatefulGadget implements Gadget, StatefulGadget {
    @Override
    public GadgetType type() {
        return GadgetType.EXAMPLE;
    }

    @Override
    public boolean onUse(GadgetContext ctx) {
        boolean enabling = !ctx.data().isActive(type());
        if (enabling) {
            ctx.data().setActive(type()); // 会自动顶掉同 exclusiveGroup 的道具
        } else {
            ctx.data().clearActive(type());
            cleanup(ctx.player());
        }
        ctx.feedback(enabling ? "message.futuregadgets.example_on"
                              : "message.futuregadgets.example_off", true);
        return true;
    }

    @Override
    public void onPlayerTick(ServerPlayer player, PocketData data, long now) {
        if (data == null || !data.isActive(type())) {
            return;
        }
        if (!player.isCreative() && !player.isSpectator()) {
            if (!data.spendEnergy(5)) { // 例：每 20 tick 扣 5 FP（=5 FP/秒）
                data.clearActive(type());
                PocketHelper.save(player, data);
                PocketHelper.sync(player);
                PocketHelper.feedback(player, "message.futuregadgets.example_empty", false);
                cleanup(player);
                return;
            }
            PocketHelper.save(player, data);
            PocketHelper.sync(player);
        }
        // 持续效果：移动、状态、清除仇恨等
    }

    @Override
    public int tickInterval() {
        return 20; // 每 20 tick 回调一次；默认 1
    }

    @Override
    public void onLogout(ServerPlayer player) {
        cleanup(player);
    }

    @Override
    public void onServerStop() {
        // 有全局静态状态时清理
    }

    private void cleanup(ServerPlayer player) {
        // 撤销飞行、清缓存、移除临时实体等
    }
}
```

`StatefulGadget` 生命周期钩子（由 `event/CommonEvents` 统一派发）：

| 钩子 | 时机 | 典型用途 |
|---|---|---|
| `onPlayerTick(player, data, now)` | 服务端玩家 tick（按 `tickInterval()` 节流） | 持续扣能量、维持状态 |
| `onLogout` | 退出服务器；**死亡克隆重建也复用它** | 撤销飞行/清全局缓存 |
| `onClone` | 预留钩子（当前 `CommonEvents` 在克隆时派发的是 `onLogout`，不是它） | 需要克隆专用迁移时，先改 `CommonEvents.onClone` 的派发 |
| `onDimensionChange` | 切维度 | 迁移临时实体/传送状态 |
| `onServerStop` | 服务器停止 | 清理静态表 |
| `onStartTracking(viewer, target)` | 旁观者进入同步范围 | 推送可见状态（壁垒球/隐身这类） |

#### 2.3 复用工具

- 目标筛选：`GadgetTargeting`（动物/敌对/掉落物/视线目标等）。
- 能量与冷却：只用 `ctx.spendEnergy()` / `ctx.setCooldown()`；**不要**直接读 `GadgetConfig` 原始值（内部已用 `resolved*`）。
- 反馈：`ctx.feedback("message.futuregadgets.xxx", true/false)`；直接在 tick 里用 `PocketHelper.feedback`。
- 伤害：`player.damageSources().playerAttack(player)`；避免自己构造伤害源。
- 粒子/音效：服务端 `level.sendParticles(...)` / `level.playSound(...)`。
- 新 GUI：`client/` 下写 `Screen`，通过 `network/` 发请求包；服务端校验权限与状态。

### Step 3 — 注册实现

文件：`src/main/java/com/futuregadgets/gadget/ModGadgets.java`

```java
GadgetRegistry.register(GadgetType.EXAMPLE, new ExampleGadget());
```

- 启动时 `GadgetRegistry.selfCheck()` 会校验：每个枚举都有实现、`type()` 匹配。漏注册/写错类型 = 启动直接失败。
- `ModItems` 已按枚举循环注册，**不需要改**。

### Step 4 — 资源（贴图 + 配方）

| 资源 | 位置 | 做法 |
|---|---|---|
| 贴图 | `src/main/resources/assets/futuregadgets/textures/item/<id>.png` | 16×16 PNG；可参考 `tools/gen_textures.py` 的写法加一段生成占位图（脚本目前只画已列出的贴图） |
| 配方 | `src/main/resources/data/futuregadgets/recipes/<id>.json` | 手写，`result.item` 必须是 `futuregadgets:<id>` |
| item 模型 | `src/generated/resources/assets/futuregadgets/models/item/<id>.json` | **不要手写**，`runData` 自动生成 |

配方示例（与现有格式一致）：

```json
{
  "type": "minecraft:crafting_shaped",
  "pattern": [
    "III",
    "IRI",
    "III"
  ],
  "key": {
    "I": { "item": "minecraft:iron_ingot" },
    "R": { "item": "minecraft:redstone" }
  },
  "result": { "item": "futuregadgets:example" }
}
```

需要新方块/实体时：
- 方块：`registry/ModBlocks` + blockstate/方块模型/掉落/音效；方块实体加 `ModBlockEntities` 并注册客户端渲染（仅客户端）。
- 实体：`registry/ModEntities` + 属性/渲染器；服务端逻辑放实体类，渲染放 `client/`。

### Step 5 — 语言（双语）与数据生成

文件：
- `src/main/java/com/futuregadgets/datagen/ModEnUsLangProvider.java`
- `src/main/java/com/futuregadgets/datagen/ModZhCnLangProvider.java`

每个道具至少加这些键（en/zh 键必须完全一致）：

```text
item.futuregadgets.<id>             物品名
gadget.futuregadgets.<id>           口袋/轮盘显示名
tooltip.futuregadgets.<id>.usage    用法提示
message.futuregadgets.<id>_used     使用反馈（按需增加 _on/_off/_empty/_fail 等）
```

- zh_cn 的中文值在 Java 源码里用 `\uXXXX` 转义（现状如此，避免编码问题）；`runData` 会输出 UTF-8 JSON。
- 新道具的 `message.*` 反馈键必须同时加到 en/zh。

生成与提交：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
.\gradlew.bat runData
```

产物在 `src/generated/resources`，**已纳入 git，必须一起提交**。

## 3. 配置、开关与兼容

- `GadgetConfig` 会按枚举**自动**生成 `[gadgets.<id>] enabled / energyCost / cooldownTicks`，不要手改配置类。
- 黑白名单判定顺序见 `GADGET_CANDIDATES.md` §2；`dangerousDefault` 只影响 `dangerous=true` 的道具。
- 被禁用时：不出创造栏、不可使用、制作不解锁（`GadgetUseService` 已处理）。
- 口袋数据在物品 NBT 根 `FutureGadgetsPocket` 下，用 `PocketData`（能量、解锁、收藏、冷却、active、selected、owner）。
- 改/加 NBT key 必须兼容旧 key（参考已有的 `ActiveHead` 迁移逻辑）。
- 持续型道具优先用 `PocketData.active`，不要新开玩家附件/全局表。

## 4. 网络（只有需要时）

- 客户端只能发请求；服务端校验后再改世界/发状态。
- 新包：在 `network/ModNetwork.register()` 注册，并**递增 `PROTOCOL`**（当前 `"9"`）。不升协议号会导致客户端/服务端不同步、连不上。
- 广播范围要明确：
  - 只给本人：`sendToPlayer`（GUI、私人提示）
  - 所有能看见的人：`sendToTrackingAndSelf`（壁垒球、隐身等可见状态）
- 三种布尔状态已收敛为 `PlayerGadgetStatePacket`，同类状态优先复用它，不要每件道具加一个包。

## 5. 测试与验收（全绿才算完成）

### 5.1 命令

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'

.\gradlew.bat runData                                   # 改了语言/模型后必须先跑
.\gradlew.bat test                                      # 资源完整性（纯文件断言）
.\gradlew.bat build                                     # 产物 build/libs/futuregadgets-<version>.jar
.\gradlew.bat runServer -x downloadAssets -x extractNatives   # 专用服务器冒烟
.\gradlew.bat runClient                                 # 客户端实机
```

`ResourceIntegrityTest` 会以语言文件里的 `gadget.futuregadgets.<id>` 为锚点，检查每个 id 是否有：
`item.*`、`tooltip.*.usage`、生成模型、贴图、配方，以及双语键集合一致。**漏一项就 red。**

### 5.2 必测场景

- 创造模式：物品出现在创造栏；口袋可解锁；轮盘可收藏；`R` 可快速使用。
- 生存模式：能量扣除正确；冷却正确；能量不足/冷却中提示正确。
- 开关型：开/关都正常；同 `exclusiveGroup` 会互斥；退出重进状态正确。
- 持续型：到期/能量耗尽自动关闭；死亡/切维度/退出不残留。
- 配置：`blacklist` 命中后不可用；`enabled=false` 不可用；`dangerous` 默认关闭。
- 多人（涉及可见状态时）：另一客户端能看到/看不到该状态。
- 专用服务器：日志出现 `Done (...)!`，无 `ModLoadingException`，无客户端类加载错误。
- 客户端：按 `TEST_PLAN_*.md` 对应项手动验收；资源/渲染问题只在客户端日志暴露。

## 6. 文档与收尾

- `GADGETS.md`：加 `- [x] **中文名** \`id\` — 效果。✅ 版本号`；更新「进度总览」「冷却与能量总表」。
- `GADGET_CANDIDATES.md`：把对应条目标为已实现（保持效果原文，补版本/† 标记）。
- `CHANGELOG.md`：Added 下写一条。
- `gradle.properties`：递增 `mod_version`（唯一版本源）；`mods.toml` 是模板，不要手改展开产物。
- `README.md`：版本号与道具数（如引用）。
- 提交：一个道具或一组同主题一个 commit，风格参考 `git log`（如 `feat: 新增 X 道具`）。

## 7. 常见坑（逐条对照）

- 忘记在 `ModGadgets` 注册 → `selfCheck` 启动崩溃。
- 忘记贴图/配方/语言键 → `gradlew test` 失败。
- 语言只加 `item.*`，漏 `gadget.*` 或 `tooltip.*.usage` → 口袋/提示显示 raw key。
- zh_cn 直接写中文或贴乱码 → 用 `\uXXXX`，`runData` 重生成。
- 改了包字段/新增包不升 `PROTOCOL` → 客户端连不上。
- 服务端代码 import `client.*` → 专用服务器崩溃。
- 先 `setCooldown()` 后 `spendEnergy()` → 失败也进冷却。
- 直接用 `GadgetConfig` 原始字段 → 用 `ctx.spendEnergy()` / `ctx.setCooldown()`（内部走 `resolved*`）。
- 依赖 `GadgetType.toggle()` → 当前无运行时消费，自己判 `PocketData.isActive`。
- 状态型不清理全局静态状态 → 服务器停止/重载泄漏。
- 以为 `StatefulGadget.onClone` 会被调用 → 当前克隆事件派发的是 `onLogout`；要克隆专用逻辑先改 `CommonEvents`。
- 手写 item 模型 → 被 `runData` 覆盖；统一交给 datagen。
- 提交 `run/`、`build/`、`dist/`、`run-*.log`、`.codegraph/` 等（均被 gitignore）。

## 8. 快速索引

| 我要改什么 | 文件 |
|---|---|
| 加道具类型/能量/冷却/危险标记 | `gadget/GadgetType.java` |
| 写玩法 | `gadget/impl/XxxGadget.java` |
| 注册实现 | `gadget/ModGadgets.java` |
| 口袋状态/能量/冷却读写 | `pocket/PocketData.java`、`pocket/PocketHelper.java` |
| 统一使用管线/权限顺序 | `gadget/GadgetUseService.java` |
| 目标筛选 | `gadget/GadgetTargeting.java` |
| 每道具配置/黑白名单 | `gadget/GadgetConfig.java` |
| 生命周期派发 | `event/CommonEvents.java` |
| 新网络包/协议号 | `network/ModNetwork.java` |
| 双语/模型 datagen | `datagen/ModEnUsLangProvider.java`、`ModZhCnLangProvider.java`、`ModItemModelProvider.java` |
| 资源完整性测试 | `src/test/java/com/futuregadgets/ResourceIntegrityTest.java` |
| 占位贴图 | `tools/gen_textures.py` |
