package ar.hardcorecreepers.core;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;
import static ar.hardcorecreepers.core.WorldEvent.*;

/** Personal presentation. The server never reads these settings. */
public final class EventPreferences {
    public final BooleanValue timers, softerFlashes, stillSky, silhouettes, caveEyes, stormClouds;
    private final IntValue master, rain;
    public final Options sand, forest, mist, visitors, depths, storm;

    EventPreferences(ModConfigSpec.Builder b) {
        b.push("eventPresentation");
        timers = b.define("eventTimers", true);
        softerFlashes = b.define("softEventFlashes", false);
        stillSky = b.define("stillEventSky", false);
        master = percent(b, "eventVolume");
        sand = new Options(b, SAND);
        b.pop();
        forest = new Options(b, FOREST);
        b.pop();
        mist = new Options(b, MIST);
        b.pop();
        visitors = new Options(b, VISITORS);
        silhouettes = b.define("eventSilhouettes", true);
        b.pop();
        depths = new Options(b, DEPTHS);
        caveEyes = b.define("caveEyes", true);
        b.pop();
        storm = new Options(b, STORM);
        stormClouds = b.define("stormClouds", true);
        rain = percent(b, "stormRain");
        b.pop(2);
    }

    private static IntValue percent(ModConfigSpec.Builder b, String key) {
        return b.defineInRange(key, 100, 0, 100);
    }

    public float rain() { return rain.get() / 100f; }

    public final class Options {
        private final IntValue atmosphere, particles, ambient, warning;

        private Options(ModConfigSpec.Builder b, WorldEvent event) {
            b.push(event.id());
            atmosphere = percent(b, "eventAtmosphere");
            particles = event == STORM ? null : percent(b, "eventParticles");
            ambient = event == SAND || event == MIST ? null : percent(b, "eventAmbience");
            warning = event == DEPTHS ? null : percent(b, "eventWarnings");
        }

        public float atmosphere() { return atmosphere.get() / 100f; }
        public float particles() { return particles == null ? 1 : particles.get() / 100f; }
        public float ambient() { return gain(ambient); }
        public float warning() { return gain(warning); }
        private float gain(IntValue channel) {
            return master.get() * (channel == null ? 100 : channel.get()) / 10000f;
        }
        public boolean emit(net.minecraft.util.RandomSource random) {
            float amount = particles();
            return amount == 1 || amount > 0 && random.nextFloat() < amount;
        }
    }

    /** Only event-specific sound ids, including server-originated cues and looping sounds. */
    public float soundGain(String path) {
        return switch (path) {
            case "event.sand.wind" -> sand.warning();
            case "event.forest.leaves", "event.forest.attack" -> forest.warning();
            case "event.visitors.glass", "event.visitors.door", "event.visitors.cross" -> visitors.warning();
            case "depths.hollow", "depths.answer", "depths.rubble" -> depths.ambient();
            case "storm.distant", "storm.roll" -> storm.ambient();
            case "storm.ground", "storm.static", "storm.tempest", "storm.tension" -> storm.warning();
            default -> 1;
        };
    }
}
