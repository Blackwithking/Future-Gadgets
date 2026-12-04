package com.futuregadgets.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@OnlyIn(Dist.CLIENT)
public final class CloakClientState {
    private static final Set<UUID> HIDDEN = new HashSet<>();
    private static final Set<UUID> RELEASED = new HashSet<>();

    private CloakClientState() {
    }

    public static void set(UUID playerId, boolean hidden) {
        if (hidden) {
            HIDDEN.add(playerId);
            RELEASED.remove(playerId);
        } else if (HIDDEN.remove(playerId)) {
            RELEASED.add(playerId);
        }
    }

    public static boolean isHidden(UUID playerId) {
        return HIDDEN.contains(playerId);
    }

    public static Set<UUID> consumeReleased() {
        Set<UUID> released = new HashSet<>(RELEASED);
        RELEASED.clear();
        return released;
    }

    public static Set<UUID> all() {
        return HIDDEN;
    }

    public static void clear() {
        HIDDEN.clear();
        RELEASED.clear();
    }
}
