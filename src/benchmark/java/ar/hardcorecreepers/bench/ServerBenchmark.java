package ar.hardcorecreepers.bench;

import com.mojang.authlib.GameProfile;
import com.sun.management.OperatingSystemMXBean;
import io.netty.channel.embedded.EmbeddedChannel;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Runs only in a new loopback instance created by gradle/benchmark.gradle. */
@Mod("hcbench")
public final class ServerBenchmark {
    private static final int[] COUNTS = {0, 10, 25, 50, 100, 200};
    private static final String[] TYPES = ("normal acechador emboscador demoledor cazador kamikaze "
        + "fantasma corruptor tempestad flashbang singularidad").split(" ");
    private enum Scenario { NORMAL, MIXED, CHASE, BLAST, GAS }

    @jdk.jfr.Name("hcbench.Window")
    static final class Window extends jdk.jfr.Event {
        String scenario;
        int count;
    }

    private final String mode = System.getProperty("hcbench.mode");
    private final ServerChecks checks = Boolean.getBoolean("hcbench.checks") ? new ServerChecks() : null;
    private final int samples = Integer.getInteger("hcbench.ticks");
    private final OperatingSystemMXBean os = ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class);
    private final List<Creeper> creepers = new ArrayList<>();
    private final List<FakePlayer> targets = new ArrayList<>();
    private final Path output = Path.of("samples.csv");
    private final StringBuilder rows = new StringBuilder();
    private int scenario, size, step = -20, y, explosions, pursuing;
    private long start, cpu;
    private boolean finished;
    private Window window;

    public ServerBenchmark() {
        NeoForge.EVENT_BUS.addListener(this::tick);
        NeoForge.EVENT_BUS.addListener(this::explosion);
    }

    private void explosion(ExplosionEvent.Detonate event) {
        if (event.getExplosion().getDirectSourceEntity() instanceof Creeper) explosions++;
    }

    private void command(ServerLevel level, String command) {
        var server = level.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
    }

    private void initialize(ServerLevel level) throws IOException {
        var mods = ModList.get();
        if (mods.isLoaded("hc5core") != mode.startsWith("mod")
            || mods.isLoaded("improvedmobs") != mode.endsWith("-im")
            || mods.isLoaded("tenshilib") != mode.endsWith("-im")) throw new IllegalStateException("Wrong mods");
        for (String rule : List.of("doMobSpawning", "mobGriefing", "doDaylightCycle", "doWeatherCycle", "doMobLoot"))
            command(level, "gamerule " + rule + " false");
        command(level, "time set noon");
        command(level, "weather clear");
        command(level, "forceload add -48 -48 47 47");
        y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0);
        if (checks == null) Files.writeString(output, "mode,scenario,count,tick,ns,elapsed_ns,cpu_ns,heap_bytes,explosions,pursuing\n",
            StandardOpenOption.CREATE_NEW);
    }

    static FakePlayer simulatedPlayer(ServerLevel level, GameProfile profile) {
        var player = new FakePlayer(level, profile);
        // TenshiLib queries negotiated channels on join. NeoForge's fake players
        // share a single dummy connection with no transport. Keep it in memory.
        var connection = player.connection.getConnection();
        if (ModList.get().isLoaded("tenshilib") && connection.channel() == null)
            new EmbeddedChannel(connection);
        return player;
    }

    private void prepare(ServerLevel level, Scenario test, int count) {
        explosions = pursuing = 0;
        if (test == Scenario.CHASE) {
            for (int i = 0; i < 2; i++) {
                var player = simulatedPlayer(level, new GameProfile(new UUID(1, i), "Bench" + i));
                player.moveTo(i == 0 ? -8 : 8, y, 14);
                targets.add(player);
            }
        }
        for (int i = 0; i < count; i++) {
            var mob = new Creeper(EntityType.CREEPER, level);
            mob.moveTo((i % 20) * 1.5 - 14, y, (i / 20) * 1.5 - 14);
            mob.setPersistenceRequired();
            if (!level.addFreshEntity(mob)) throw new IllegalStateException("Cannot spawn creeper");
            if (mode.startsWith("mod")) {
                String type = switch (test) {
                    case MIXED -> TYPES[i % TYPES.length];
                    case CHASE -> "cazador";
                    default -> "normal";
                };
                command(level, "execute as " + mob.getUUID() + " at @s run function hc4:variant/" + type);
                if (!mob.getTags().contains("hc5_ready") || !mob.getTags().contains("hc4_" + type))
                    throw new IllegalStateException("Variant failed: " + type);
                var published = level.getServer().getCommandStorage().get(ResourceLocation.parse("hc4:variant_profiles"))
                    .getCompound("values").getCompound(type);
                var actual = mob.saveWithoutId(new CompoundTag());
                if (actual.getShort("Fuse") != published.getInt("fuseTicks")
                    || actual.getByte("ExplosionRadius") != published.getInt("baseExplosionPower")
                    || Math.abs(mob.getMaxHealth() - published.getDouble("maxHealth")) > .001)
                    throw new IllegalStateException("Profile mismatch: " + type);
            }
            if (test == Scenario.BLAST) {
                mob.setNoAi(true);
                mob.setInvulnerable(true);
            }
            creepers.add(mob);
        }
    }

    private void start(ServerLevel level, Scenario test, int count) {
        if (Boolean.getBoolean("hcbench.profile")) {
            window = new Window();
            window.scenario = test.name();
            window.count = count;
            window.begin();
        }
        if (test == Scenario.CHASE) {
            targets.forEach(level::addNewPlayer);
            for (int i = 0; i < count; i++) creepers.get(i).setTarget(targets.get(i % 2));
        }
        if (test == Scenario.BLAST) creepers.forEach(Creeper::ignite);
        if (test == Scenario.GAS) {
            for (int i = 0; i < count; i += 10) {
                var cloud = new AreaEffectCloud(level, (i % 50) / 2 - 10, y, (i / 50) * 5 - 8);
                cloud.setWaitTime(0);
                cloud.setDuration(samples + 20);
                cloud.setRadius(32);
                cloud.addTag("hc4_cloud");
                if (!level.addFreshEntity(cloud)) throw new IllegalStateException("Cannot spawn cloud");
            }
        }
        cpu = os.getProcessCpuTime();
        start = System.nanoTime();
    }

    private void sample(ServerLevel level, Scenario test, int count) throws IOException {
        var server = level.getServer();
        var times = server.getTickTimesNanos();
        long ns = times[server.getTickCount() % times.length];
        if (ns <= 0) throw new IllegalStateException("Missing tick sample");
        if (test == Scenario.CHASE) {
            pursuing = 0;
            for (var mob : creepers) if (mob.isAlive() && mob.getTarget() instanceof FakePlayer) pursuing++;
        }
        var runtime = Runtime.getRuntime();
        rows.append(mode).append(',').append(test).append(',').append(count).append(',').append(step)
            .append(',').append(ns).append(',').append(System.nanoTime() - start)
            .append(',').append(os.getProcessCpuTime() - cpu).append(',').append(runtime.totalMemory() - runtime.freeMemory())
            .append(',').append(explosions).append(',').append(pursuing).append('\n');
        if (step != samples) return;
        if (window != null) {
            window.commit();
            window = null;
        }
        if (count > 0 && creepers.getFirst().tickCount == 0) throw new IllegalStateException("Inactive chunks");
        if (test == Scenario.BLAST && explosions != count)
            throw new IllegalStateException("Expected " + count + " explosions, got " + explosions);
        Files.writeString(output, rows, StandardOpenOption.APPEND);
        rows.setLength(0);
        System.out.println("HCbench " + mode + " " + test + " " + count);
        for (var target : targets) level.removePlayerImmediately(target, Entity.RemovalReason.DISCARDED);
        targets.clear();
        creepers.forEach(Entity::discard);
        creepers.clear();
        var clouds = new ArrayList<Entity>();
        for (var entity : level.getAllEntities()) if (entity instanceof AreaEffectCloud) clouds.add(entity);
        clouds.forEach(Entity::discard);
        if (++size == COUNTS.length) {
            size = 0;
            scenario++;
        }
        step = -21;
        if (scenario == Scenario.values().length) {
            Files.writeString(Path.of("complete.txt"), mode + " " + samples + "\n");
            finished = true;
            server.halt(false);
        }
    }

    private void tick(ServerTickEvent.Post event) {
        var server = event.getServer();
        if (finished || server.getTickCount() < 20) return;
        try {
            var level = server.overworld();
            if (server.getTickCount() == 20) initialize(level);
            if (server.getTickCount() < 100) return;
            if (checks != null) {
                if (checks.tick(level, y, server.getTickCount() - 100, TYPES)) {
                    finished = true;
                    server.halt(false);
                }
                return;
            }
            var test = Scenario.values()[scenario];
            int count = COUNTS[size];
            if (step == -20) prepare(level, test, count);
            if (step == 0) start(level, test, count);
            if (step > 0) sample(level, test, count);
            step++;
        } catch (Exception error) {
            error.printStackTrace();
            finished = true;
            server.halt(false);
        }
    }
}
