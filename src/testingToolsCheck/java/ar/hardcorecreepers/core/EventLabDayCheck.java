package ar.hardcorecreepers.core;

import java.util.EnumSet;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import ar.hardcorecreepers.core.EventLabDay.Progress;

public final class EventLabDayCheck {
    public static void main(String[] args) {
        var enabled = EnumSet.allOf(WorldEvent.class);
        var expected = Map.of(WorldEvent.FOREST, 4, WorldEvent.SAND, 10, WorldEvent.MIST, 15,
            WorldEvent.VISITORS, 18, WorldEvent.DEPTHS, 18, WorldEvent.STORM, 24,
            WorldEvent.HORIZON, 27, WorldEvent.COLLAPSE, 50);
        for (var event : WorldEvent.values()) {
            int first = EventLabDay.firstDay(day -> WorldEvent.unlocked(day, WorldDays::unlock, enabled).contains(event));
            if (first != expected.get(event)) throw new AssertionError(event + " day " + first);
        }
        if (EventLabDay.firstDay(day -> WorldEvent.unlocked(day,
            id -> id.equals("singularidad") ? 74 : WorldDays.unlock(id), enabled).contains(WorldEvent.COLLAPSE)) != 77)
            throw new AssertionError("custom unlock day");
        enabled.remove(WorldEvent.STORM);
        if (EventLabDay.firstDay(day -> WorldEvent.unlocked(day, WorldDays::unlock, enabled).contains(WorldEvent.COLLAPSE)) != 0)
            throw new AssertionError("disabled dependency");
        var lab = new EventLabDay(Balance.HARDCORE, 250, true, 50, expected);
        if (lab.points(30) != 75 || lab.points(150) != 250 || lab.points(50) != 100)
            throw new AssertionError("Hardcore preview");
        var original = new Progress(89 * WorldDays.LENGTH + 852, 345);
        var progress = original;
        for (int day : new int[]{150, 30, 30, 4, EventLabDay.MAX}) {
            var trial = new CompoundTag();
            progress.save(trial);
            progress = Progress.start(day);
            if (progress.day() != day || progress.fraction() != 0 || progress.ticks() % WorldDays.LENGTH != 0)
                throw new AssertionError("selection " + day);
            progress = Progress.load(trial.copy());
            if (progress.day() != 90 || !progress.equals(original)) throw new AssertionError("restore " + day);
        }
        System.out.println("Lab: eight unlocks, custom/disabled dependencies, difficulty, repeat and restore OK");
    }
}
