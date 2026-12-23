package ar.hardcorecreepers.core;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.random.RandomGenerator;
import net.minecraft.nbt.CompoundTag;
import static ar.hardcorecreepers.core.WorldEvent.*;

/** Server clock. One step per played second, never per player or per skipped second. */
final class EventCalendar {
    record Visitor(UUID id, int x, int y, int z, WorldEvent opportunity, int anchorX, int anchorY, int anchorZ) {
        Visitor(UUID id, int x, int y, int z, WorldEvent opportunity) {
            this(id, x, y, z, opportunity, x, y, z);
        }
    }
    record Window(int day, long solarTicks, boolean cycle, boolean fullMoon, EnumSet<WorldEvent> available,
                  EventSettings.Schedule schedule) {
        Window(int day, long solarTicks, boolean cycle, boolean fullMoon, EnumSet<WorldEvent> available) {
            this(day, solarTicks, cycle, fullMoon, available, EventSettings.Schedule.DEFAULT);
        }
        boolean night() { return solarTicks % 24000 >= 12000; }
        long slot() { return solarTicks / 12000; }
        int left() { return (int)(12000 - solarTicks % 12000) / 20; }
    }
    record Notice(WorldEvent event, String phase, Set<UUID> audience, Set<UUID> winners) {}

    private final CompoundTag data;
    private final RandomGenerator rng;
    private final boolean test;

    EventCalendar(CompoundTag data, RandomGenerator rng, boolean test) {
        this.data = data;
        this.rng = rng;
        this.test = test;
    }

    static CompoundTag section(CompoundTag parent, String key) {
        if (!parent.contains(key)) parent.put(key, new CompoundTag());
        return parent.getCompound(key);
    }

    int due() { return data.getInt("due"); }
    boolean participating(UUID id) { return data.getCompound("episode").getCompound("seen").contains(id.toString()); }
    boolean sandAt(int x, int y, int z) {
        return localAt(x, y, z) == SAND;
    }
    WorldEvent localAt(int x, int y, int z) {
        if (test || !data.contains("episode")) return null;
        var ep = data.getCompound("episode");
        if (ep.getInt("elapsed") < 0 || !liveLocal(ep)) return null;
        var e = current();
        return inside(e, ep, x, y, z) ? e : null;
    }
    private static boolean liveLocal(CompoundTag ep) {
        return ep.getBoolean("sandstorm") || ep.getBoolean("shadowForest") || ep.getBoolean("toxicMist")
            || ep.getBoolean("haunted") || ep.getBoolean("depths");
    }
    long serial() { return data.getLong("serial"); }

    // Extra waves guarantee two Kamikazes per Demolisher even for short encounters.
    String sandReinforcement(boolean kamikaze, boolean demolisher) {
        var ep = data.getCompound("episode");
        if (test || !ep.getBoolean("sandstorm") || ep.getInt("elapsed") < 0 || !kamikaze && !demolisher) return null;
        return kamikaze && (!demolisher || ep.getInt("sandStreak") < 2) ? "kamikaze" : "demoledor";
    }

    void sandSpawned(String variant) {
        var ep = data.getCompound("episode");
        ep.putInt("sandStreak", variant.equals("kamikaze") ? Math.min(2, ep.getInt("sandStreak")+1) : 0);
    }
    WorldEvent combat() {
        var ep = data.getCompound("episode");
        return !test && ep.getBoolean("globalCombat") && ep.getInt("elapsed") >= 0 ? current() : null;
    }
    int stormPhase() {
        if (combat() != STORM) return 0;
        var ep = data.getCompound("episode");
        return 1 + Math.min(4, ep.getInt("elapsed") * 5 / Math.max(1, ep.getInt("duration")));
    }
    int stormPhaseRemaining() {
        int phase=stormPhase();
        if(phase==0) return 0;
        var ep=data.getCompound("episode");
        return Math.ceilDiv(phase*ep.getInt("duration"),5)-ep.getInt("elapsed");
    }
    WorldEvent current() { return WorldEvent.find(data.getCompound("episode").getString("type")); }
    int remaining() {
        var ep = data.getCompound("episode");
        return ep.getInt("duration") - ep.getInt("elapsed");
    }
    CompoundTag player(UUID id) { return section(section(data, "players"), id.toString()); }

    private boolean qualified(WorldEvent event, List<Visitor> visitors) {
        for (var v : visitors) {
            var history = player(v.id).getCompound("wins");
            if (event == MOON && history.size() >= 2) return true;
            if (event == COLLAPSE && history.contains(STORM.id()) && history.contains(HORIZON.id())) return true;
        }
        return false;
    }

    private boolean eligible(Window w, WorldEvent event) {
        String key = "last_" + event.id();
        return w.available.contains(event) && (!data.contains(key) || w.day - data.getInt(key) >= w.schedule.rule(event).rest());
    }

    private WorldEvent rare(Window w, List<Visitor> visitors, boolean night, boolean fullMoon) {
        if (!w.cycle) return null;
        if (night && eligible(w, COLLAPSE) && qualified(COLLAPSE, visitors) && rng.nextInt(100) < w.schedule.rule(COLLAPSE).selection()) return COLLAPSE;
        if (night && fullMoon && eligible(w, MOON) && qualified(MOON, visitors) && rng.nextInt(100) < w.schedule.rule(MOON).selection()) return MOON;
        var legend = night ? HORIZON : STORM;
        if (eligible(w, legend) && w.day >= data.getInt("legendAfter") && rng.nextInt(100) < w.schedule.rule(legend).selection()) return legend;
        return null;
    }

    // Each kind gets one weight regardless of the number of players sharing a base.
    private Visitor local(Window w, List<Visitor> visitors) {
        var groups = new EnumMap<WorldEvent, List<Visitor>>(WorldEvent.class);
        for (var v : visitors) {
            var e = v.opportunity;
            if (e == null || e.global() || !eligible(w, e) || !e.fits(w.night())) continue;
            groups.computeIfAbsent(e, ignored -> new ArrayList<>()).add(v);
        }
        double total = 0;
        Visitor choice = null;
        for (var group : groups.entrySet()) {
            var e = group.getKey();
            double weight = w.schedule.rule(e).selection() * (e.id().equals(data.getString("previous")) ? .25 : 1) / (1 + data.getInt("count_" + e.id()));
            total += weight;
            if (rng.nextDouble() * total < weight) {
                var groupPlayers = group.getValue();
                choice = groupPlayers.get(rng.nextInt(groupPlayers.size()));
            }
        }
        return choice;
    }

    Notice step(Window w, List<Visitor> visitors) {
        if (current() != null) return advance(w, visitors);
        if (test || visitors.isEmpty()) return null;
        if (due() == 0) data.putInt("due", w.schedule.nextDay(w.day, rng));
        if (w.day < due() || w.left() < 480 || data.getLong("checked") >= w.slot() + 1) return null;
        data.putLong("checked", w.slot() + 1);
        WorldEvent selected = null;
        boolean reserved = w.night() && data.getLong("reservedSlot") == w.slot();
        if (reserved) {
            var e = WorldEvent.find(data.getString("reserved"));
            if (e != null && eligible(w, e) && w.cycle && (e != MOON || w.fullMoon)
                && (e.legendary() || qualified(e, visitors))) selected = e;
        }
        data.remove("reserved");
        data.remove("reservedSlot");
        if (!reserved) selected = rare(w, visitors, w.night(), w.fullMoon);
        if (selected == null && !w.night() && w.cycle) {
            // Roll the coming night once, before the morning's local candidates can consume the date.
            WorldEvent evening = rare(w, visitors, true, w.fullMoon);
            boolean home = eligible(w, VISITORS) && visitors.stream().anyMatch(v -> v.opportunity == VISITORS);
            if (evening != null || home && rng.nextBoolean()) {
                data.putLong("reservedSlot", w.slot() + 1);
                if (evening != null) data.putString("reserved", evening.id());
                return null;
            }
        }
        if (selected != null) return begin(selected, visitors.getFirst(), w, visitors);
        Visitor v = local(w, visitors);
        return v == null ? null : begin(v.opportunity, v, w, visitors);
    }

    Notice force(WorldEvent event, Visitor host, Window w, List<Visitor> visitors) {
        if (!test || current() != null) throw new IllegalStateException("Test calendar required");
        return begin(event, host, w, visitors);
    }

    Notice begin(WorldEvent event, Visitor host, Window w, List<Visitor> visitors) {
        var ep = new CompoundTag();
        long number = data.getLong("serial") + 1;
        data.putLong("serial", number);
        ep.putLong("number", number);
        ep.putString("type", event.id());
        if (event == SAND && !test) ep.putBoolean("sandstorm", true);
        if (event == FOREST && !test) ep.putBoolean("shadowForest", true);
        if (event == MIST && !test) ep.putBoolean("toxicMist", true);
        if (event == DEPTHS && !test) ep.putBoolean("depths", true);
        if (event == VISITORS && !test) ep.putBoolean("haunted", true);
        if (!test && (event.legendary() || event == COLLAPSE)) ep.putBoolean("globalCombat", true);
        ep.putInt("x", host.anchorX);
        ep.putInt("y", host.anchorY);
        ep.putInt("z", host.anchorZ);
        ep.putLong("clock", w.solarTicks);
        var timing = test ? EventSettings.Timing.defaults(event) : w.schedule.rule(event);
        ep.putInt("elapsed", test ? -5 : -timing.warning());
        ep.putInt("duration", test ? 30 : timing.durationFor(event, w.left()));
        ep.putInt("radius", timing.radius());
        ep.putInt("participation", timing.participation());
        ep.putBoolean("blockSleep", !test && timing.blockSleep());
        data.put("episode", ep);
        var audience = inside(event, ep, visitors);
        for (var id : audience) section(ep, "warned").putBoolean(id.toString(), true);
        return new Notice(event, "warning", audience, Set.of());
    }

    private Set<UUID> inside(WorldEvent event, CompoundTag ep, List<Visitor> visitors) {
        var people = new HashSet<UUID>();
        for (var v : visitors) if (inside(event, ep, v.x, v.y, v.z)) people.add(v.id);
        return people;
    }

    private static boolean inside(WorldEvent event, CompoundTag ep, int x, int y, int z) {
        double dx = x - ep.getInt("x"), dz = z - ep.getInt("z");
        int dy = y - ep.getInt("y");
        boolean sameFloor = event == VISITORS ? dy >= -32 : Math.abs(dy) <= 32;
        int radius = ep.contains("radius") ? ep.getInt("radius") : 128;
        return event.global() || dx * dx + dz * dz <= radius * radius && sameFloor;
    }

    boolean blocksSleep(int x, int y, int z) {
        var event = current();
        if (test || event == null) return false;
        var ep = data.getCompound("episode");
        boolean blocked = ep.contains("blockSleep") ? ep.getBoolean("blockSleep") : event == STORM;
        return blocked && inside(event, ep, x, y, z);
    }

    void died(UUID id) {
        var ep = data.getCompound("episode");
        var e = current();
        if (e == null || ep.getCompound("dead").contains(id.toString())) return;
        if (!test && ep.getCompound("seen").contains(id.toString())) increment(player(id), "deaths", e);
        section(ep, "dead").putBoolean(id.toString(), true);
    }

    Notice cancel() {
        var event = current();
        if (event == null) return null;
        var people = new HashSet<UUID>();
        for (String group : new String[]{"warned", "seen"})
            for (var id : data.getCompound("episode").getCompound(group).getAllKeys()) people.add(UUID.fromString(id));
        data.remove("episode");
        return new Notice(event, "cancel", people, Set.of());
    }

    private Notice advance(Window w, List<Visitor> visitors) {
        var e = current();
        var ep = data.getCompound("episode");
        long delta = w.solarTicks - ep.getLong("clock");
        if (!test && e == VISITORS && !w.night()) return cancel();
        if (!test && (!w.available.contains(e) || delta < 0 || delta > 20 || e.global() && !w.cycle)) return cancel();
        ep.putLong("clock", w.solarTicks);
        var present = inside(e, ep, visitors);
        int empty = present.isEmpty() ? ep.getInt("empty") + 1 : 0;
        if (empty >= w.schedule.emptySeconds()) return cancel();
        ep.putInt("empty", empty);
        int elapsed = ep.getInt("elapsed") + 1;
        ep.putInt("elapsed", elapsed);
        if (elapsed < 0) return null;
        var seen = section(ep, "seen");
        if (elapsed == 0) {
            if (present.isEmpty()) return cancel();
            if (!test) {
                if (!e.global() && visitors.stream().noneMatch(v -> present.contains(v.id) && v.opportunity == e)) return cancel();
                if ((e == MOON || e == COLLAPSE) && !qualified(e, visitors)) return cancel();
                data.putInt("due", w.schedule.nextDay(w.day, rng));
                if (e.legendary()) data.putInt("legendAfter", w.day + w.schedule.legendaryRest());
                data.putString("previous", e.id());
                data.putInt("last_" + e.id(), w.day);
                data.putInt("count_" + e.id(), data.getInt("count_" + e.id()) + 1);
                for (var v : visitors) if (present.contains(v.id) && v.opportunity == e)
                    EventActivity.consume(player(v.id), e);
            }
        }
        var newcomers = new HashSet<UUID>();
        for (var id : present) {
            String key = id.toString();
            if (!seen.contains(key)) {
                newcomers.add(id);
                if (!test) {
                    increment(player(id), "encounters", e);
                    var first = section(player(id), "firstSeen");
                    if (!first.contains(e.id())) first.putInt(e.id(), w.day);
                }
            }
            seen.putInt(key, seen.getInt(key) + (elapsed == 0 ? 0 : 1));
        }
        int duration = ep.getInt("duration");
        if (elapsed < duration) return newcomers.isEmpty() ? null : new Notice(e, "start", newcomers, Set.of());
        int required = ep.contains("participation") ? ep.getInt("participation") : 50;
        var winners = new HashSet<UUID>();
        var audience = new HashSet<UUID>();
        for (var key : seen.getAllKeys()) {
            UUID id = UUID.fromString(key);
            audience.add(id);
            if (seen.getInt(key) * 100L >= duration * required && present.contains(id) && !ep.getCompound("dead").getBoolean(key)) {
                winners.add(id);
                if (!test) {
                    increment(player(id), "wins", e);
                    if (liveLocal(ep) || e == STORM && ep.getBoolean("globalCombat")) EventBook.award(player(id), e);
                    section(player(id), "lastWin").putInt(e.id(), w.day);
                    var first = section(player(id), "firstWin");
                    if (!first.contains(e.id())) first.putInt(e.id(), w.day);
                }
            }
        }
        data.remove("episode");
        return new Notice(e, "end", audience, winners);
    }

    private static void increment(CompoundTag player, String field, WorldEvent e) {
        var counts = section(player, field);
        counts.putInt(e.id(), counts.getInt(e.id()) + 1);
    }
}
