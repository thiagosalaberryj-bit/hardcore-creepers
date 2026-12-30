package ar.hardcorecreepers.core;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.stream.IntStream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import static ar.hardcorecreepers.core.WorldEvent.*;

/** Stable journal numbers, keep reserved numbers free across upgrades. */
public enum EventGoal {
    SAND_WIN(44, SAND, "sand"),
    FOREST_WIN(45, FOREST, "forest"),
    MIST_WIN(46, MIST, "mist"),
    VISITORS_WIN(47, VISITORS, "visitors"),
    DEPTHS_WIN(48, DEPTHS, "depths"),
    STORM_WIN(49, STORM, "storm"),
    HORIZON_WIN(50, HORIZON, "horizon"),
    COLLAPSE_WIN(52, COLLAPSE, "collapse"),
    AIR_SHOT(53, SAND, "air_shot"),
    RETURN(54, DEPTHS, "return"),
    CHAIN(55, STORM, "three_targets"),
    MAKE_WAY(56, COLLAPSE, "make_way"),
    CHRONICLER(57, null, "chronicler"),
    VORTEX(58, SAND, "vortex"),
    LIGHT(59, DEPTHS, "borrowed_light"),
    OFFBEAT(60, COLLAPSE, "offbeat");

    public final int id;
    final WorldEvent event;
    final String path;

    EventGoal(int id, WorldEvent event, String path) {
        this.id = id;
        this.event = event;
        this.path = path;
    }

    public static EventGoal find(int id) {
        for (var goal : values()) if (goal.id == id) return goal;
        return null;
    }

    static EventGoal find(ResourceLocation key) {
        for (var goal : values()) if (key.getPath().equals("events/" + goal.path)) return goal;
        return null;
    }

    boolean victory() { return id <= 50 || this == COLLAPSE_WIN; }
    public static int emblem(WorldEvent event) {
        for (var goal : values()) if (goal.event == event && goal.victory()) return goal.id;
        throw new IllegalArgumentException("No victory emblem for " + event);
    }
    public boolean secret() { return this == VORTEX || this == LIGHT || this == OFFBEAT; }
    int bit() { return 1 << (id - 44); }

    // Locked secrets still have a slot, even though their entry is absent from the snapshot.
    public static IntStream bookIds(int mask, boolean secrets) {
        return Arrays.stream(values()).filter(g -> (mask & g.bit()) != 0 && g.secret() == secrets)
            .mapToInt(g -> g.id);
    }

    static EnumSet<WorldEvent> available(VariantProfiles profiles) {
        return profiles.events.available(Integer.MAX_VALUE, profiles);
    }

    static boolean chroniclerPossible(VariantProfiles profiles) {
        return profiles.events.enabled.get() && !available(profiles).isEmpty();
    }

    // Old victories and chain payouts already have a durable record. Never infer a win from lab gear.
    int day(CompoundTag history) {
        if (this == CHRONICLER) return Chronicler.award(history).getInt("day");
        if (victory()) return history.getCompound("wins").getInt(event.id()) > 0
            ? Math.max(1, history.getCompound("firstWin").getInt(event.id())) : 0;
        int day = history.getCompound("eventGoals").getInt(path);
        if (this == CHAIN && day == 0 && history.getBoolean("chainMaster"))
            return Math.max(1, history.getCompound("firstWin").getInt("storm"));
        return day;
    }

    boolean paid(CompoundTag history) {
        if (this == CHRONICLER) return Chronicler.award(history).getBoolean("paid");
        if (victory()) return history.getBoolean("claimed_" + event.id());
        return this == CHAIN && history.getBoolean("chainMaster") || history.getBoolean("paid_" + path);
    }

    void record(CompoundTag history, int day) {
        if (this == CHRONICLER) throw new IllegalStateException("Chronicler requires a signed collection");
        if (day(history) == 0) EventCalendar.section(history, "eventGoals").putInt(path, Math.max(1, day));
    }

    static boolean learned(ServerPlayer p, WorldEvent e) {
        return WorldEvents.get(p.server).natural.player(p.getUUID()).getInt("learned_" + e.id()) > 0;
    }

    void mastery(ServerPlayer player) {
        if (!BestiaryGoals.eligible(player) || !learned(player, event)
            || !available(BestiaryGoals.settings()).contains(event)) return;
        var world = WorldEvents.get(player.server);
        var history = world.natural.player(player.getUUID());
        if (day(history) != 0) return;
        record(history, 1 + (int)(player.server.overworld().getDayTime() / WorldDays.LENGTH));
        world.setDirty();
        sync(player, BestiaryGoals.settings());
    }

    private static void grant(ServerPlayer p, String path) {
        var holder = p.server.getAdvancements().get(ResourceLocation.parse("hc5core:events/" + path));
        if (holder != null && !p.getAdvancements().getOrStartProgress(holder).isDone())
            p.getAdvancements().award(holder, "done");
    }

    static void sync(ServerPlayer p, VariantProfiles profiles) {
        if (!BestiaryGoals.eligible(p)) return;
        var world = WorldEvents.get(p.server);
        var history = world.natural.player(p.getUUID());
        if (Chronicler.complete(history, profiles, p.getGameProfile().getName(),
            Core.read(p.server.getScoreboard(), "#calendar_day", 1))) world.setDirty();
        var enabled = available(profiles);
        boolean opened = profiles.events.enabled.get() && BestiaryGoals.ledger(p).contains("1")
            && !enabled.isEmpty();
        if (opened) grant(p, "root");
        for (var goal : values()) {
            if (goal.day(history) == 0 || goal != CHRONICLER && !enabled.contains(goal.event)) continue;
            if (!opened) grant(p, "root");
            opened = true;
            grant(p, goal.path);
        }
    }

    CompoundTag entry(CompoundTag history, VariantProfiles profiles) {
        if (this == CHRONICLER) return Chronicler.entry(history, profiles);
        var tag = new CompoundTag();
        int day = day(history);
        if (day > 0) tag.putInt("day", day);
        tag.putInt("progress", day > 0 ? 1 : 0);
        tag.putInt("target", 1);
        tag.putBoolean("paid", paid(history));
        if (victory()) {
            var bonus = profiles.events.forEvent(event).reward();
            tag.putInt("levels", bonus.xp());
            tag.putInt("lapis", bonus.lapis());
        } else {
            tag.putInt("levels", switch (this) {
                case MAKE_WAY -> 9;
                case OFFBEAT -> 10;
                case CHAIN, VORTEX, LIGHT -> 6;
                default -> 4;
            });
            tag.putBoolean("items", profiles.goals.items.get());
        }
        return tag;
    }

    static int bookMask(CompoundTag history, VariantProfiles profiles) {
        var enabled = available(profiles);
        int mask = 0;
        for (var goal : values()) {
            int day = goal.day(history);
            if (goal == CHRONICLER ? enabled.isEmpty() && day == 0 : !enabled.contains(goal.event)) continue;
            if (!profiles.events.enabled.get() && day == 0) continue;
            if (goal == LIGHT && day == 0 && !profiles.combat(CreeperBlast.Variant.FLASHBANG).flashEnabled()) continue;
            mask |= goal.bit();
        }
        return mask;
    }

    static void append(CompoundTag history, VariantProfiles profiles, CompoundTag result) {
        int mask = bookMask(history, profiles);
        for (var goal : values()) {
            if ((mask & goal.bit()) == 0) continue;
            int day = goal.day(history);
            if (goal.secret() && day == 0) continue;
            var entry = goal.entry(history, profiles);
            result.put(Integer.toString(goal.id), entry);
            if (day == 0) continue;
            result.putInt("completed", result.getInt("completed") + 1);
            if (!goal.paid(history)) result.putInt("pending", result.getInt("pending") + 1);
        }
        result.putInt("eventMask", mask);
    }

    boolean claim(ServerPlayer p, VariantProfiles profiles) {
        if (this != CHRONICLER && !available(profiles).contains(event)) return false;
        var world = WorldEvents.get(p.server);
        var history = world.natural.player(p.getUUID());
        if (day(history) == 0 || paid(history)) return false;
        if (victory()) return EventBook.claimVictory(p, profiles, event);
        var award = this == CHRONICLER ? Chronicler.award(history) : entry(history, profiles);
        if (!GoalRewards.give(p, id, award)) return false;
        if (this == CHRONICLER) award.putLong("replaceAfter", p.server.overworld().getDayTime() + WorldDays.WEEK);
        else history.putBoolean("paid_" + path, true);
        world.setDirty();
        return true;
    }
}
