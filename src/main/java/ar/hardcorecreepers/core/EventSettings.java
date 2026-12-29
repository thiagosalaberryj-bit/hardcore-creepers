package ar.hardcorecreepers.core;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.*;
import static ar.hardcorecreepers.core.WorldEvent.*;

/** Server controls shared by the calendar, encounters and bestiary. */
final class EventSettings {
    record Activity(int homeRadius, int homeSeconds, int caveSeconds, int travelSeconds,
                    int travelBlocks, int biomeSeconds) {
        static final Activity DEFAULT = new Activity(128, 600, 300, 1800, 1000, 120);
    }

    record Timing(int warning, int duration, int rest, int selection, int radius, int participation,
                  boolean blockSleep) {
        static Timing defaults(WorldEvent event) {
            int selection = switch (event) {
                case STORM, HORIZON -> 5;
                default -> 1;
            };
            return new Timing(event == HORIZON ? 45 : event == COLLAPSE ? 30 : 15, event.global() ? 0 : 180, event.global() ? 0 : 3,
                selection, 128, 50, event.global());
        }

        int durationFor(WorldEvent event, int left) {
            if (!event.global() && event != VISITORS) return duration;
            int available = Math.max(1, left - warning - 1);
            return duration == 0 ? available : Math.min(duration, available);
        }
    }

    record Schedule(int minDays, int maxDays, int legendaryRest, int emptySeconds,
                    Map<WorldEvent, Timing> rules) {
        static final Schedule DEFAULT = new Schedule(5, 10, 10, 15, Map.of());

        Schedule {
            maxDays = Math.max(minDays, maxDays);
            rules = Map.copyOf(rules);
        }

        Timing rule(WorldEvent event) {
            var rule = rules.get(event);
            return rule == null ? Timing.defaults(event) : rule;
        }

        int nextDay(int day, java.util.random.RandomGenerator rng) {
            return day + minDays + rng.nextInt(maxDays - minDays + 1);
        }
    }

    record Price(int xp, int lapis) {
        static final Price FREE = new Price(0, 0);
    }

    private record Amount(IntValue xp, IntValue lapis) {
        Amount(Builder builder, String name, int xp, int lapis) {
            this(builder.defineInRange(name + "Levels", xp, 1, 1000),
                 builder.defineInRange(name + "Lapis", lapis, 0, 64));
        }
        Price read() { return new Price(xp.get(), lapis.get()); }
    }

    static final class Options {
        private final WorldEvent event;
        private final IntValue warning, duration, rest, selection, participation, radius;
        final BooleanValue blockSleep, protectBlocks, reinforcements;
        final IntValue interval, limit, ordinaryLimit, maxDepth;
        final DoubleValue blastDamage;
        private final Amount reward;
        private final Amount[] costs;

        Options(Builder b, WorldEvent event) {
            this.event = event;
            var defaults = Timing.defaults(event);
            boolean global = event.global(), legendary = event.legendary();
            b.push(event.id());
            selection = global
                ? b.comment("Chance per eligible window, in percent.").defineInRange("chancePercent", defaults.selection, 1, 100)
                : b.comment("Relative weight among eligible local events.").defineInRange("eventWeight", defaults.selection, 1, 1000);
            rest = b.defineInRange("restDays", defaults.rest, 0, 3650);
            warning = b.defineInRange("warningSeconds", defaults.warning, 1, 240);
            duration = global
                ? b.comment("0 uses the remaining day or night. Positive values cap combat time.")
                    .defineInRange("durationSeconds", 0, 0, 600)
                : b.defineInRange("durationSeconds", defaults.duration, 1, 3600);
            radius = global ? null : b.defineInRange("eventRadius", defaults.radius, 16, 512);
            participation = b.defineInRange("participationPercent", defaults.participation, 1, 100);
            blockSleep = b.define("blockSleep", defaults.blockSleep);
            protectBlocks = b.comment("Prevent craters from mod creepers exploding in the combat area. " +
                "Disabling this never bypasses mobGriefing, variant limits or visitor protection.")
                .define("protectBlocks", event == VISITORS);
            blastDamage = b.comment("Explosion damage of this encounter's featured variants. Does not change terrain or secondary attacks.")
                .defineInRange("eventBlastDamage", 1.0, 0.0, 10.0);
            b.push("reinforcementRules");
            reinforcements = b.define("extraSpawns", true);
            interval = b.comment("0 follows the balance profile and phase.").defineInRange("intervalSeconds", 0, 0, 600);
            limit = b.comment("0 follows the encounter's own cap.").defineInRange("creeperLimit", 0, 0, 128);
            ordinaryLimit = event == HORIZON ? b.defineInRange("ordinaryMonsterLimit", 10, 0, 128) : null;
            maxDepth = event == HORIZON ? b.defineInRange("singularityDepth", 20, 0, 384) : null;
            b.pop();
            b.push("eventRewards");
            reward = new Amount(b, "victory", legendary ? 6 : global ? 8 : 3, legendary ? 16 : global ? 24 : 8);
            costs = legendary ? new Amount[]{new Amount(b,"rank1",8,24), new Amount(b,"rank2",12,48), new Amount(b,"rank3",16,64)}
                : global ? new Amount[]{new Amount(b,"rank1",10,32), new Amount(b,"rank2",18,64)}
                : new Amount[]{new Amount(b,"rank1",5,16), new Amount(b,"rank2",8,32), new Amount(b,"rank3",12,48)};
            b.pop(2);
        }

        Timing timing() {
            return new Timing(warning.get(), duration.get(), rest.get(), selection.get(),
                radius == null ? 0 : radius.get(), participation.get(), blockSleep.get());
        }

        int intervalSeconds(Balance balance, int phase) {
            if (interval.get() != 0) return interval.get();
            boolean sand = event == SAND;
            int base = switch (balance) {
                case VANILLA -> sand ? 7 : 16;
                case HARDCORE -> sand ? 4 : 8;
                default -> sand ? 5 : 11;
            };
            return event == STORM ? StormRules.reinforcementInterval(base, phase) : base;
        }

        int slots(int phase, int players, int index) {
            if (limit.get() != 0) return limit.get();
            if (event == HORIZON) return 8;
            if (event == STORM) return StormRules.reinforcementSlots(phase, players, index);
            return event == SAND ? 7 : 4;
        }

        Price reward() { return reward.read(); }
        int ranks() { return costs.length; }
        Price price(int current, int credits) {
            return current == 0 && credits > 0 ? Price.FREE : costs[current].read();
        }
    }

    final BooleanValue enabled;
    private final EnumMap<WorldEvent, BooleanValue> switches = new EnumMap<>(WorldEvent.class);
    private final EnumMap<WorldEvent, Options> options = new EnumMap<>(WorldEvent.class);
    private final IntValue minDays, maxDays, legendaryRest, emptySeconds;
    private final IntValue homeRadius, homeSeconds, caveSeconds, travelSeconds, travelBlocks, biomeSeconds;

    EventSettings(ModConfigSpec.Builder b) {
        b.push("events");
        enabled = b.comment("Enable the natural event calendar.").define("worldEvents", true);
        // Keep existing boolean paths. A TOML key cannot also be a table.
        for (var event : values()) switches.put(event, b.define(event.id(), true));
        b.push("eventCalendar");
        var schedule = Schedule.DEFAULT;
        minDays = b.defineInRange("minDays", schedule.minDays, 1, 3650);
        maxDays = b.comment("Never lower than minDays at runtime.").defineInRange("maxDays", schedule.maxDays, 1, 3650);
        legendaryRest = b.defineInRange("legendaryRestDays", schedule.legendaryRest, 0, 3650);
        emptySeconds = b.defineInRange("emptySeconds", schedule.emptySeconds, 1, 600);
        b.pop();
        b.push("eventActivity");
        var activity = Activity.DEFAULT;
        homeRadius = b.defineInRange("homeRadius", activity.homeRadius, 16, 512);
        homeSeconds = b.defineInRange("homeSeconds", activity.homeSeconds, 1, 86400);
        caveSeconds = b.defineInRange("caveSeconds", activity.caveSeconds, 1, 86400);
        travelSeconds = b.defineInRange("travelSeconds", activity.travelSeconds, 1, 86400);
        travelBlocks = b.defineInRange("travelBlocks", activity.travelBlocks, 1, 100000);
        biomeSeconds = b.defineInRange("biomeSeconds", activity.biomeSeconds, 1, 86400);
        b.pop();
        b.push("eventRules");
        for (var event : values()) options.put(event, new Options(b, event));
        b.pop(2);
    }

    Options forEvent(WorldEvent event) { return options.get(event); }

    Schedule schedule() {
        var rules = new EnumMap<WorldEvent, Timing>(WorldEvent.class);
        options.forEach((event, config) -> rules.put(event, config.timing()));
        return new Schedule(minDays.get(), maxDays.get(), legendaryRest.get(), emptySeconds.get(), rules);
    }

    Activity activity() {
        return new Activity(homeRadius.get(), homeSeconds.get(), caveSeconds.get(), travelSeconds.get(),
            travelBlocks.get(), biomeSeconds.get());
    }

    EnumSet<WorldEvent> available(int day, VariantProfiles profiles) {
        var allowed = EnumSet.allOf(WorldEvent.class);
        allowed.removeIf(e -> !switches.get(e).get());
        return unlocked(day, id -> profiles.enabled(id) ? profiles.unlock(id) : 0, allowed);
    }
}
