package ar.hardcorecreepers.core;

import net.neoforged.neoforge.common.ModConfigSpec;

final class GoalSettings {
    static final int COUNT = 43;
    private static final int[] LEVELS = {0, 1, 2, 5, 5, 10, 15, 30, 1, 5, 8, 10, 15, 30, 5, 10, 10, 15,
        10, 2, 8, 5, 5, 10, 5, 8, 3, 20, 5, 8, 8, 12, 10, 10, 12, 10, 15, 12, 10, 15, 20, 25, 15, 18};
    private static final int[] TARGETS = {0, 1, 1, 5, 3, 5, 11, 11, 1, 50, 100, 250, 500, 1000, 50, 1, 10, 1,
        1, 1, 1, 10, 1, 5, 1, 3, 5, 100, 25, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1};
    final ModConfigSpec.BooleanValue rewards, items, trophies, automatic, creative, laboratory, adaptiveMastery;
    private final ModConfigSpec.IntValue[] levels = new ModConfigSpec.IntValue[COUNT + 1];
    private final ModConfigSpec.IntValue[] targets = new ModConfigSpec.IntValue[COUNT + 1];

    GoalSettings(ModConfigSpec.Builder builder) {
        builder.push("achievements");
        rewards = builder.comment("Allow claiming rewards. Turning this off keeps pending rewards.").define("rewards", true);
        items = builder.comment("Include items with newly earned rewards.").define("items", true);
        trophies = builder.comment("Include placeable trophies in new variant rewards when items are enabled.")
            .define("trophies", true);
        automatic = builder.comment("Automatically claim earned rewards when there is room.").define("autoClaim", false);
        creative = builder.define("allowCreative", false);
        laboratory = builder.define("allowLab", false);
        adaptiveMastery = builder.comment("Limit discovery goals and museum requirements to enabled variants, including future unlocks.")
            .define("adaptiveMastery", false);
        builder.push("levels");
        for (int i = 1; i <= COUNT; i++) levels[i] = builder.defineInRange("goal" + i, LEVELS[i], 0, 1000);
        builder.pop();
        builder.push("targets");
        for (int i : new int[]{3, 4, 5, 9, 10, 11, 12, 13, 14, 16, 26, 27, 28})
            targets[i] = builder.defineInRange("goal" + i, TARGETS[i], 1, i <= 5 ? 11 : i == 14 ? 256 : 1000000);
        builder.pop();
        builder.pop();
    }

    int levels(int id) { return levels[id].get(); }
    int target(int id) { return targets[id] == null ? TARGETS[id] : targets[id].get(); }
}
