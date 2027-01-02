package ar.hardcorecreepers.core;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;

/** Search actual terrain without constructing an arena or changing the respawn point. */
record EventLabSite(BlockPos feet, BlockPos anchor) {
    record Terrain(String label, Predicate<Holder<Biome>> matches) {}
    static List<Terrain> choices(WorldEvent event) {
        return switch (event) {
            case SAND -> List.of(new Terrain("Desierto", b -> b.is(Biomes.DESERT)),
                new Terrain("Sabana", b -> b.is(BiomeTags.IS_SAVANNA)),
                new Terrain("Badlands", b -> b.is(BiomeTags.IS_BADLANDS)));
            case FOREST -> List.of(new Terrain("Bosque", b -> b.is(BiomeTags.IS_FOREST)),
                new Terrain("Taiga", b -> b.is(BiomeTags.IS_TAIGA)),
                new Terrain("Cerezos", b -> b.is(Biomes.CHERRY_GROVE)),
                new Terrain("Bosque ventoso", b -> b.is(Biomes.WINDSWEPT_FOREST)));
            case MIST -> List.of(new Terrain("Pantano", b -> b.is(Biomes.SWAMP)),
                new Terrain("Selva", b -> b.is(BiomeTags.IS_JUNGLE)),
                new Terrain("Manglar", b -> b.is(Biomes.MANGROVE_SWAMP)));
            default -> List.of();
        };
    }

    private static boolean safe(ServerLevel level, BlockPos pos) {
        var floor = level.getBlockState(pos.below());
        return level.getWorldBorder().isWithinBounds(pos) && floor.isSolidRender(level, pos.below())
            && !floor.is(BlockTags.LEAVES) && !floor.is(BlockTags.LOGS) && !floor.is(Blocks.MAGMA_BLOCK)
            && !floor.is(Blocks.CACTUS) && level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above());
    }

    static EventLabSite locate(ServerLevel level, WorldEvent event, Terrain terrain) {
        var center = level.getSharedSpawnPos();
        if (event == WorldEvent.VISITORS) {
            var village = level.findNearestMapStructure(StructureTags.VILLAGE, center, 64, false);
            if (village == null) return null;
            for (var offset : BlockPos.withinManhattan(BlockPos.ZERO, 5, 0, 5)) {
                var chunk = level.getChunkAt(village.offset(offset.getX()*16, 0, offset.getZ()*16));
                for (var entity : List.copyOf(chunk.getBlockEntities().values())) {
                    if (!(entity instanceof BedBlockEntity)) continue;
                    var bed = entity.getBlockPos();
                    for (var pos : BlockPos.withinManhattan(bed, 2, 0, 2))
                        if (safe(level, pos) && !level.canSeeSky(pos)) return new EventLabSite(pos.immutable(), bed);
                }
            }
            return null;
        }
        if (event.followsBiome()) {
            var chunks = level.getChunkSource();
            var match = chunks.getGenerator().getBiomeSource().findBiomeHorizontal(
                center.getX(), 72, center.getZ(), 12000, 8,
                b -> EventActivity.family(b) == event && (terrain == null || terrain.matches.test(b)),
                level.random, true, chunks.randomState().sampler());
            if (match == null) return null;
            center = match.getFirst();
        }
        for (var offset : BlockPos.withinManhattan(BlockPos.ZERO, 18, 0, 18)) {
            var column = center.offset(4 * offset.getX(), 0, 4 * offset.getZ());
            level.getChunkAt(column);
            if (event == WorldEvent.DEPTHS) {
                for (int y = 24; y >= -48; y--) {
                    var pos = column.atY(y);
                    if (safe(level, pos) && level.isEmptyBlock(pos.above(2)) && EventActivity.cave(level, pos)
                        && level.isEmptyBlock(pos.east()) && level.isEmptyBlock(pos.west())
                        && level.isEmptyBlock(pos.north()) && level.isEmptyBlock(pos.south()))
                        return new EventLabSite(pos, pos);
                }
            } else {
                var pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
                if (!safe(level, pos) || !level.canSeeSky(pos)) continue;
                if (event.followsBiome() && EventActivity.family(level, pos) != event) continue;
                if (terrain == null || terrain.matches.test(level.getBiome(pos))) return new EventLabSite(pos, pos);
            }
        }
        return null;
    }
}
