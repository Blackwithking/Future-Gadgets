package com.futuregadgets.pocket;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * 休克枪的“真定身”状态：
 * - 命中 Mob 后关闭 AI、清空目标与导航、强制向下坠落（飞行生物也会落地）；
 * - 到期恢复原来的 NoAI / NoGravity 状态；
 * - 区块卸载或服务器停止前恢复，避免 NoAI 被永久写进存档。
 */
public final class StunManager {
    public record State(WeakReference<Mob> mob, long expiresAt,
                        boolean previousNoAi, boolean previousNoGravity) {
    }

    private static final Map<UUID, State> STUNNED = new HashMap<>();

    private StunManager() {
    }

    public static void apply(Mob mob, long until) {
        UUID uuid = mob.getUUID();
        State existing = STUNNED.get(uuid);
        boolean previousNoAi = existing != null ? existing.previousNoAi() : mob.isNoAi();
        boolean previousNoGravity = existing != null ? existing.previousNoGravity() : mob.isNoGravity();
        STUNNED.put(uuid, new State(new WeakReference<>(mob), until, previousNoAi, previousNoGravity));
        freeze(mob);
    }

    public static void tick(Mob mob, long now) {
        State state = STUNNED.get(mob.getUUID());
        if (state == null) {
            return;
        }
        if (now >= state.expiresAt() || !mob.isAlive() || mob.isRemoved()) {
            restore(mob, state);
            STUNNED.remove(mob.getUUID());
            return;
        }
        freeze(mob);
    }

    private static void freeze(Mob mob) {
        mob.setNoAi(true);
        mob.setNoGravity(false);
        mob.setTarget(null);
        mob.getNavigation().stop();
        if (mob instanceof Bat bat) {
            bat.setResting(false);
        }
        // FlyingMob / Bat 的自定义移动会抵消重力，这里每 tick 强制向下移动。
        mob.setDeltaMovement(0.0D, -0.6D, 0.0D);
        mob.move(MoverType.SELF, new Vec3(0.0D, -0.6D, 0.0D));
        mob.hurtMarked = true;
    }

    private static void restore(Mob mob, State state) {
        mob.setNoAi(state.previousNoAi());
        mob.setNoGravity(state.previousNoGravity());
        mob.setDeltaMovement(Vec3.ZERO);
        mob.hurtMarked = true;
    }

    /** 服务器停止前恢复全部状态，避免 NoAI 随存档保存。 */
    public static void restoreAll() {
        for (State state : STUNNED.values()) {
            Mob mob = state.mob().get();
            if (mob != null) {
                restore(mob, state);
            }
        }
        STUNNED.clear();
    }

    /** 区块卸载前恢复该区块内被定身的生物。 */
    public static void restoreInChunk(LevelAccessor level, ChunkPos chunkPos) {
        Iterator<Map.Entry<UUID, State>> iterator = STUNNED.entrySet().iterator();
        while (iterator.hasNext()) {
            State state = iterator.next().getValue();
            Mob mob = state.mob().get();
            if (mob == null) {
                iterator.remove();
                continue;
            }
            if (mob.level() == level
                    && new ChunkPos(mob.blockPosition()).equals(chunkPos)) {
                restore(mob, state);
                iterator.remove();
            }
        }
    }

    /** 调试/测试用：当前是否处于定身状态。 */
    public static boolean isStunned(Mob mob) {
        return STUNNED.containsKey(mob.getUUID());
    }
}
