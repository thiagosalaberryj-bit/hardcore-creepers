package ar.hardcorecreepers.core;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;

/** The earned edition belongs to the player, even when the server changes its calendar. */
final class Chronicler {
    static CompoundTag award(CompoundTag history) { return history.getCompound("chronicler"); }

    private static int count(CompoundTag history, EnumSet<WorldEvent> enabled) {
        var wins = history.getCompound("wins");
        return (int) enabled.stream().filter(e -> wins.getInt(e.id()) > 0).count();
    }

    static CompoundTag entry(CompoundTag history, VariantProfiles profiles) {
        var earned = award(history);
        if (!earned.isEmpty()) return earned.copy();
        var enabled = EventGoal.available(profiles);
        var entry = new CompoundTag();
        entry.putInt("target", enabled.size());
        entry.putInt("progress", count(history, enabled));
        entry.putInt("levels", 20);
        entry.putBoolean("items", profiles.goals.items.get());
        return entry;
    }

    static void firstWin(CompoundTag history, WorldEvent event, int day) {
        var dates = EventCalendar.section(history, "firstWin");
        if (dates.contains(event.id())) return;
        dates.putInt(event.id(), day);
        // A short calendar can finish more than one encounter on the same day.
        EventCalendar.section(history, "winOrder").putInt(event.id(), dates.size());
    }

    static boolean complete(CompoundTag history, VariantProfiles profiles, String owner, int day) {
        if (history.contains("chronicler") || !profiles.events.enabled.get()) return false;
        var edition = entry(history, profiles);
        int target = edition.getInt("target");
        if (target == 0 || edition.getInt("progress") != target) return false;
        var dates = history.getCompound("firstWin");
        var sequence = history.getCompound("winOrder");
        var order = new ListTag();
        var signed = new CompoundTag();
        EventGoal.available(profiles).stream()
            .sorted(Comparator.comparingInt((WorldEvent e) -> dates.getInt(e.id()))
                .thenComparingInt(e -> sequence.getInt(e.id())))
            .forEach(e -> {
                order.add(StringTag.valueOf(e.id()));
                // Undated wins from old worlds still count. Never invent their date.
                signed.putInt(e.id(), dates.getInt(e.id()));
            });
        edition.put("order", order);
        edition.put("firstWin", signed);
        edition.putInt("day", Math.max(1, day));
        edition.putString("owner", owner);
        history.put("chronicler", edition);
        return true;
    }

    static List<WorldEvent> order(CompoundTag edition) {
        return edition.getList("order", Tag.TAG_STRING).stream().limit(WorldEvent.values().length)
            .map(tag -> WorldEvent.find(tag.getAsString())).filter(java.util.Objects::nonNull).distinct().toList();
    }

    static void viewed(ServerPlayer player) {
        var world = WorldEvents.get(player.server);
        var edition = award(world.natural.player(player.getUUID()));
        if (!edition.contains("day") || edition.getBoolean("viewed") || !player.isHolding(Bestiary.BOOK.get())) return;
        edition.putBoolean("viewed", true);
        world.setDirty();
    }
}
