package com.futuregadgets;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = FutureGadgets.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue POCKET_CAPACITY = BUILDER
            .comment("Maximum future energy stored in the four-dimensional pocket.")
            .defineInRange("pocketCapacity", 10000, 1000, 1000000);

    public static final ForgeConfigSpec.IntValue AIR_CANNON_COOLDOWN = BUILDER
            .comment("Air cannon cooldown in ticks.")
            .defineInRange("airCannonCooldown", 20, 0, 200);

    public static final ForgeConfigSpec.IntValue TIME_CLOTH_COOLDOWN = BUILDER
            .comment("Time cloth cooldown in ticks.")
            .defineInRange("timeClothCooldown", 200, 0, 2400);

    public static final ForgeConfigSpec.IntValue TIME_CLOTH_TICKS = BUILDER
            .comment("How many block ticks the Time Cloth applies per use. 600 ticks = 30 seconds.")
            .defineInRange("timeClothTicks", 600, 20, 2400);

    public static final ForgeConfigSpec.IntValue TIME_CLOTH_STEPS_PER_TICK = BUILDER
            .comment("Maximum safe Time Cloth acceleration steps processed per server tick.")
            .defineInRange("timeClothStepsPerTick", 40, 1, 600);

    public static final ForgeConfigSpec.DoubleValue MALFUNCTION_CHANCE = BUILDER
            .comment("Chance of a comedic malfunction. 0 disables it.")
            .defineInRange("malfunctionChance", 0.02D, 0.0D, 1.0D);

    public static final ForgeConfigSpec.BooleanValue REQUIRE_POCKET = BUILDER
            .comment("Gadgets only work while the player carries a pocket.")
            .define("requirePocket", true);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    public static int pocketCapacity = 10000;
    public static int airCannonCooldown = 20;
    public static int timeClothCooldown = 200;
    public static int timeClothTicks = 600;
    public static int timeClothStepsPerTick = 40;
    public static double malfunctionChance = 0.02D;
    public static boolean requirePocket = true;

    private Config() {
    }

    @SubscribeEvent
    public static void onLoad(ModConfigEvent event) {
        pocketCapacity = POCKET_CAPACITY.get();
        airCannonCooldown = AIR_CANNON_COOLDOWN.get();
        timeClothCooldown = TIME_CLOTH_COOLDOWN.get();
        timeClothTicks = TIME_CLOTH_TICKS.get();
        timeClothStepsPerTick = TIME_CLOTH_STEPS_PER_TICK.get();
        malfunctionChance = MALFUNCTION_CHANCE.get();
        requirePocket = REQUIRE_POCKET.get();
    }
}
