package com.futuregadgets.client;

import com.futuregadgets.network.RadarDataPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public final class RadarClientData {
    private static List<RadarDataPacket.RadarTarget> targets = List.of();

    private RadarClientData() {
    }

    public static void update(List<RadarDataPacket.RadarTarget> newTargets) {
        targets = List.copyOf(newTargets);
    }

    public static List<RadarDataPacket.RadarTarget> targets() {
        return new ArrayList<>(targets);
    }

    public static void clear() {
        targets = List.of();
    }
}
