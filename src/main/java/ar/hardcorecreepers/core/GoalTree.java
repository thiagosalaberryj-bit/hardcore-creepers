package ar.hardcorecreepers.core;

import java.util.*;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Change only the outgoing view. Keep vanilla visibility, secret entries and the saved tree intact. */
public final class GoalTree {
    static final int[][] ROWS = {
        {2, 3, 4, 5, 6, 7},          // discovery and study
        {8, 9, 10, 11, 12, 13},      // cumulative kill milestones
        {14, 16, 15, 17, 43},        // independent combat feats
        {18, 22, 24, 26, 25, 27},    // surviving explosions
        {19, 21, 20, 23, 42},        // surviving variant powers
        {28, 29, 30, 31, 37, 33},    // study challenges in default unlock order
        {32, 35, 34, 36, 41},
        {38, 39, 40}                 // only revealed secrets
    };
    private static final Map<ResourceLocation, Integer> IDS = new HashMap<>();
    static {
        for (int i = 1; i <= GoalSettings.COUNT; i++)
            IDS.put(ResourceLocation.fromNamespaceAndPath("hc5core", "bestiary/goal_" + i), i);
    }

    public static Collection<AdvancementHolder> display(ServerPlayer player, Set<AdvancementHolder> visible,
                                                        Collection<AdvancementHolder> added) {
        if (added.stream().noneMatch(h -> IDS.containsKey(h.id()) || eventTab(h))) return added;
        var known = new ResourceLocation[GoalSettings.COUNT + 1];
        for (var h : visible) {
            Integer id = IDS.get(h.id());
            if (id != null && Core.visibleAdvancement(h.id())) known[id] = h.id();
        }
        var result = new ArrayList<AdvancementHolder>(added.size());
        for (var h : added) {
            if (eventTab(h) && h.value().display().isPresent()) {
                result.add(phenomenon(h));
                continue;
            }
            Integer id = IDS.get(h.id());
            result.add(id == null || known[id] == null || h.value().display().isEmpty()
                ? h : present(player, h, id, known));
        }
        return result;
    }

    private static boolean eventTab(AdvancementHolder h) {
        return h.id().getNamespace().equals("hc5core") && h.id().getPath().startsWith("events/");
    }

    // Keep the mastery beside its source and reserve the bottom row for earned secrets.
    private static AdvancementHolder phenomenon(AdvancementHolder h) {
        var goal = EventGoal.find(h.id());
        if (goal == null && !h.id().getPath().equals("events/root")) return h;
        var a = h.value();
        var original = a.display().orElseThrow();
        var info = new DisplayInfo(original.getIcon(), original.getTitle(), original.getDescription(),
            original.getBackground(), original.getType(), original.shouldShowToast(),
            original.shouldAnnounceChat(), original.isHidden());
        var parent = a.parent();
        if (goal == null) info.setLocation(0, (WorldEvent.values().length - 1) * .5f);
        else if (goal == EventGoal.CHRONICLER) info.setLocation(3.75f, (WorldEvent.values().length - 1) * .5f);
        else if (goal.secret()) {
            info.setLocation(1.25f * (goal.id - 57), WorldEvent.values().length);
            parent = Optional.of(ResourceLocation.parse("hc5core:events/root"));
        } else info.setLocation(goal.victory() ? 1.25f : 2.5f, goal.event.ordinal());
        return new AdvancementHolder(h.id(), new Advancement(parent, Optional.of(info),
            a.rewards(), a.criteria(), a.requirements(), a.sendsTelemetryEvent()));
    }

    private static AdvancementHolder present(ServerPlayer player, AdvancementHolder h, int id, ResourceLocation[] known) {
        var a = h.value();
        var original = a.display().orElseThrow();
        var info = new DisplayInfo(original.getIcon(), original.getTitle(), BestiaryGoals.objective(player, id),
            original.getBackground(), original.getType(), original.shouldShowToast(),
            original.shouldAnnounceChat(), original.isHidden());
        info.setLocation(0, 3);
        // A line between two awards should not imply an unrelated prerequisite.
        ResourceLocation parent = id == 1 ? null : known[1];
        int previous = switch (id) {
            case 6 -> 3;
            case 5 -> 4;
            case 7 -> 5;
            case 9, 10, 11, 12, 13 -> id - 1;
            default -> 0;
        };
        if (known[previous] != null) parent = known[previous];
        for (int row = 0; row < ROWS.length; row++) {
            int col = 0;
            for (int goal : ROWS[row]) {
                // Reserve a fixed cell even when a different secret is earned first.
                if (known[goal] == null && (goal < 38 || goal > 40)) continue;
                if (goal == id) info.setLocation(1.2f * (col + 1), row);
                col++;
            }
        }
        return new AdvancementHolder(h.id(), new Advancement(Optional.ofNullable(parent), Optional.of(info),
            a.rewards(), a.criteria(), a.requirements(), a.sendsTelemetryEvent()));
    }

}
