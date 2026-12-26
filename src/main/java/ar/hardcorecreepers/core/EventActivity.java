package ar.hardcorecreepers.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import static ar.hardcorecreepers.core.WorldEvent.*;

/** The short-lived sample is discarded on logout. Only earned activity is persistent. */
final class EventActivity {
    private long lastCm = -1;
    private long action;
    private int idle;
    private BlockPos previous;

    private static long walking(ServerPlayer p) {
        var stats = p.getStats();
        return (long)stats.getValue(Stats.CUSTOM.get(Stats.WALK_ONE_CM))
            + stats.getValue(Stats.CUSTOM.get(Stats.SPRINT_ONE_CM))
            + stats.getValue(Stats.CUSTOM.get(Stats.CROUCH_ONE_CM));
    }

    static BlockPos home(CompoundTag state, ServerLevel level) {
        if (!state.contains("bed")) return null;
        var bed = BlockPos.of(state.getLong("bed"));
        if (!level.hasChunkAt(bed)) return bed;
        var block = level.getBlockState(bed);
        if (block.getBlock() instanceof BedBlock && block.getValue(BedBlock.PART) == BedPart.HEAD) return bed;
        invalidate(state);
        return null;
    }

    static void bind(CompoundTag state, ServerLevel level, BlockPos position) {
        if (home(state, level) != null || position == null || !level.hasChunkAt(position)) return;
        var block = level.getBlockState(position);
        if (!(block.getBlock() instanceof BedBlock)) return;
        BlockPos head = block.getValue(BedBlock.PART) == BedPart.HEAD ? position : position.relative(block.getValue(BedBlock.FACING));
        state.putLong("bed", head.asLong());
        state.putInt("home", 0);
        state.putInt("outside", 0);
    }

    static void invalidate(CompoundTag state) {
        state.remove("bed");
        state.putInt("home", 0);
        state.putInt("outside", 0);
    }

    static boolean cave(ServerLevel level, BlockPos pos) {
        if (level.canSeeSky(pos)) return false;
        int solid = 0;
        var point = pos.mutable();
        for (int i = 1; i <= 32 && pos.getY() + i < level.getMaxBuildHeight(); i++) {
            var block = level.getBlockState(point.setY(pos.getY() + i));
            if (block.is(BlockTags.BASE_STONE_OVERWORLD) || block.is(BlockTags.DIRT)
                || block.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)) solid++;
            if (solid >= 3) return true;
        }
        return false;
    }

    static WorldEvent family(ServerLevel level, BlockPos pos) {
        return family(level.getBiome(pos));
    }

    static WorldEvent family(net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> b) {
        if (b.is(Biomes.DESERT) || b.is(BiomeTags.IS_SAVANNA) || b.is(BiomeTags.IS_BADLANDS)) return SAND;
        if (b.is(Biomes.SWAMP) || b.is(Biomes.MANGROVE_SWAMP) || b.is(BiomeTags.IS_JUNGLE)) return MIST;
        if (b.is(BiomeTags.IS_FOREST) || b.is(BiomeTags.IS_TAIGA)
            || b.is(Biomes.CHERRY_GROVE) || b.is(Biomes.WINDSWEPT_FOREST)) return FOREST;
        return null;
    }

    // Rivers carry an existing encounter across the water, but do not qualify for a new one.
    static boolean continues(WorldEvent event, ServerLevel level, BlockPos pos) {
        var biome=level.getBiome(pos);
        return family(biome)==event || event.followsBiome() && biome.is(BiomeTags.IS_RIVER);
    }

    // A negative sample pauses all counters, including presence in an episode.
    int activeDistance(BlockPos pos, long current, long lastAction) {
        long delta = lastCm < 0 ? 0 : current - lastCm;
        lastCm = current;
        boolean jump = previous != null && !previous.closerThan(pos, 32);
        previous = pos;
        if (action != lastAction || delta > 0 && !jump) idle = 0;
        else idle = Math.min(idle + 1, 90);
        action = lastAction;
        return idle >= 90 || jump ? -1 : (int)Math.clamp(delta, 0, 2500);
    }

    EventCalendar.Visitor sample(ServerPlayer p, CompoundTag state, EventSettings.Activity rules) {
        var level = p.serverLevel();
        var pos = p.blockPosition();
        int cm = activeDistance(pos, walking(p), p.getLastActionTime());
        if (cm < 0) return null;
        BlockPos bed = home(state, level);
        if (bed == null && p.getRespawnDimension() == Level.OVERWORLD) {
            bind(state, level, p.getRespawnPosition());
            bed = home(state, level);
        }
        double distance = bed == null ? Double.POSITIVE_INFINITY : Math.hypot(pos.getX() - bed.getX(), pos.getZ() - bed.getZ());
        boolean underground = (distance > rules.homeRadius() || pos.getY() < bed.getY() - 32) && cave(level, pos);
        boolean pending = !underground && bed != null && distance <= rules.homeRadius() && !level.hasChunkAt(bed);
        var opportunity = pending ? null : progress(state, distance, underground, cm, family(level, pos),
            SectionPos.asLong(pos.getX() >> 4, 0, pos.getZ() >> 4), rules);
        BlockPos center = opportunity == VISITORS ? bed : pos;
        return new EventCalendar.Visitor(p.getUUID(), pos.getX(), pos.getY(), pos.getZ(), opportunity,
            center.getX(), center.getY(), center.getZ());
    }

    private static int add(CompoundTag s, String key, int amount, int limit) {
        int next = Math.min(limit, s.getInt(key) + amount);
        s.putInt(key, next);
        return next;
    }

    // Counters are active seconds, walking distance is in centimetres.
    static WorldEvent progress(CompoundTag s, double distance, boolean cave, int cm, WorldEvent family, long sector) {
        return progress(s, distance, cave, cm, family, sector, EventSettings.Activity.DEFAULT);
    }

    static WorldEvent progress(CompoundTag s, double distance, boolean cave, int cm, WorldEvent family, long sector,
                               EventSettings.Activity rules) {
        int outside = rules.homeRadius() + 16;
        if (distance <= outside) s.putInt("outside", 0);
        if (cave) return add(s, "cave", 1, rules.caveSeconds()) >= rules.caveSeconds() ? DEPTHS : null;
        if (distance <= rules.homeRadius()) return add(s, "home", 1, rules.homeSeconds()) >= rules.homeSeconds() ? VISITORS : null;
        if (distance <= outside || s.contains("bed") && add(s, "outside", 1, 30) < 30) return null;
        int seconds = add(s, "travel", 1, rules.travelSeconds());
        int walked = add(s, "walked", cm, rules.travelBlocks() * 100);
        if (family == null) {
            if (add(s, "away", 1, 45) == 45) clearBiome(s);
            return null;
        }
        s.remove("away");
        if (!s.getString("family").equals(family.id())) {
            clearBiome(s);
            s.putString("family", family.id());
            s.putLong("sector", sector);
        }
        if (sector != s.getLong("sector")) s.putBoolean("moved", true);
        int stay = add(s, "stay", 1, rules.biomeSeconds());
        return stay >= rules.biomeSeconds() && s.getBoolean("moved") && (walked >= rules.travelBlocks() * 100 || seconds >= rules.travelSeconds()) ? family : null;
    }

    private static void clearBiome(CompoundTag s) {
        for (String key : new String[]{"family", "sector", "moved", "stay", "away"}) s.remove(key);
    }

    static void consume(CompoundTag s, WorldEvent e) {
        if (e == VISITORS) s.remove("home");
        else if (e == DEPTHS) s.remove("cave");
        else if (!e.global()) {
            s.remove("travel");
            s.remove("walked");
            clearBiome(s);
        }
    }
}
