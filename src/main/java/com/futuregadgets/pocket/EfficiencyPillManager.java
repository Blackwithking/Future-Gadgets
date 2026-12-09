package com.futuregadgets.pocket;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** 提高效率丸的叠加层数与到期时间；到期后由道具把增益翻转成对应等级的减益。 */
public final class EfficiencyPillManager {
    public record State(int stacks, long expiresAt) {
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    private EfficiencyPillManager() {
    }

    public static State get(UUID uuid) {
        return STATES.get(uuid);
    }

    public static void set(UUID uuid, State state) {
        STATES.put(uuid, state);
    }

    public static void clear(UUID uuid) {
        STATES.remove(uuid);
    }

    public static void clearAll() {
        STATES.clear();
    }
}
