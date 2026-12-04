package com.futuregadgets.client;

import com.futuregadgets.network.TrackingUpdatePacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class TrackingClientData {
    private static boolean active;
    private static String name = "";
    private static String dimension = "";
    private static int x;
    private static int y;
    private static int z;
    private static double distance = -1.0D;
    private static boolean sameDimension;
    private static long remainingTicks;

    private TrackingClientData() {
    }

    public static void update(TrackingUpdatePacket packet) {
        active = packet.active();
        if (!active) {
            name = "";
            dimension = "";
            distance = -1.0D;
            remainingTicks = 0L;
            return;
        }
        name = packet.name();
        dimension = packet.dimension();
        x = packet.x();
        y = packet.y();
        z = packet.z();
        distance = packet.distance();
        sameDimension = packet.sameDimension();
        remainingTicks = packet.remainingTicks();
    }

    public static boolean active() {
        return active;
    }

    public static String name() {
        return name;
    }

    public static String dimension() {
        return dimension;
    }

    public static int x() {
        return x;
    }

    public static int y() {
        return y;
    }

    public static int z() {
        return z;
    }

    public static double distance() {
        return distance;
    }

    public static boolean sameDimension() {
        return sameDimension;
    }

    public static long remainingTicks() {
        return remainingTicks;
    }

    public static void clear() {
        active = false;
        name = "";
        dimension = "";
        distance = -1.0D;
        remainingTicks = 0L;
    }
}
