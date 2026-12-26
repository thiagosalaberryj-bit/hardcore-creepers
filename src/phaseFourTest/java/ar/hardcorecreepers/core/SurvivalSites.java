package ar.hardcorecreepers.core;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import static ar.hardcorecreepers.core.WorldEvent.*;

/** Natural terrain only. Never fill, excavate or replace blocks to make a landing. */
final class SurvivalSites {
    enum Destination {
        DESERT("Desierto"), SAVANNA("Sabana"), BADLANDS("Badlands"),
        WOODS("Bosque"), TAIGA("Taiga"), CHERRY("Cerezos"), WINDSWEPT("Bosque ventoso"), SWAMP("Pantano"), JUNGLE("Selva"), MANGROVE("Manglar");

        final String label;
        Destination(String label) { this.label=label; }
        boolean matches(Holder<Biome> b) {
            return switch (this) {
                case DESERT -> b.is(Biomes.DESERT);
                case SAVANNA -> b.is(BiomeTags.IS_SAVANNA);
                case BADLANDS -> b.is(BiomeTags.IS_BADLANDS);
                case WOODS -> b.is(BiomeTags.IS_FOREST);
                case CHERRY -> b.is(Biomes.CHERRY_GROVE);
                case WINDSWEPT -> b.is(Biomes.WINDSWEPT_FOREST);
                case TAIGA -> b.is(BiomeTags.IS_TAIGA);
                case SWAMP -> b.is(Biomes.SWAMP);
                case JUNGLE -> b.is(BiomeTags.IS_JUNGLE);
                case MANGROVE -> b.is(Biomes.MANGROVE_SWAMP);
            };
        }
    }

    // Use actual village beds even before villagers claim their POIs.
    static BlockPos bedroom(ServerLevel level,BlockPos center) {
        for (int radius=0;radius<=5;radius++) {
            for (int x=-radius;x<=radius;x++) for (int z=-radius;z<=radius;z++) {
                if (Math.max(Math.abs(x),Math.abs(z))!=radius) continue;
                var chunk=level.getChunkAt(center.offset(16*x,0,16*z));
                for (var bed:List.copyOf(chunk.getBlockEntities().values())) {
                    if (!(bed instanceof net.minecraft.world.level.block.entity.BedBlockEntity)) continue;
                    var pos=bed.getBlockPos();
                    if (level.getBlockState(pos).getValue(net.minecraft.world.level.block.BedBlock.PART)
                        != net.minecraft.world.level.block.state.properties.BedPart.HEAD) continue;
                    boolean door=false,glass=false;
                    for (var near:BlockPos.betweenClosed(pos.offset(-6,-1,-6),pos.offset(6,3,6))) {
                        var b=level.getBlockState(near);
                        door|=b.is(BlockTags.WOODEN_DOORS);
                        glass|=b.is(Blocks.GLASS_PANE) || b.is(Blocks.GLASS);
                    }
                    if (door && glass && beside(level,pos)!=null) return pos;
                }
            }
        }
        return null;
    }

    static BlockPos beside(ServerLevel level,BlockPos bed) {
        for (var next:BlockPos.betweenClosed(bed.offset(-2,0,-2),bed.offset(2,0,2)))
            if (safe(level,next) && !level.canSeeSky(next)) return next.immutable();
        return null;
    }

    private static boolean safe(ServerLevel level,BlockPos pos) {
        var floor = pos.below();
        var block = level.getBlockState(floor);
        return block.isSolidRender(level,floor) && !block.is(BlockTags.LEAVES) && !block.is(BlockTags.LOGS)
            && !block.is(Blocks.MAGMA_BLOCK) && !block.is(Blocks.CACTUS) && !block.is(Blocks.POWDER_SNOW)
            && level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above());
    }

    private static boolean openRoute(ServerLevel level,BlockPos start,BlockPos end) {
        var from=net.minecraft.world.phys.Vec3.atBottomCenterOf(start).add(0,1.45,0);
        var to=net.minecraft.world.phys.Vec3.atBottomCenterOf(end).add(0,1.45,0);
        return level.clip(new net.minecraft.world.level.ClipContext(from,to,
            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,
            net.minecraft.world.phys.shapes.CollisionContext.empty())).getType()==net.minecraft.world.phys.HitResult.Type.MISS;
    }

    static BlockPos find(ServerLevel level, WorldEvent event, BlockPos origin,Destination destination) {
        BlockPos center = origin;
        if (event == VISITORS) {
            center = level.findNearestMapStructure(StructureTags.VILLAGE,origin,64,false);
            return center==null ? null : bedroom(level,center);
        } else if (event.followsBiome()) {
            var chunks = level.getChunkSource();
            var match = chunks.getGenerator().getBiomeSource().findBiomeHorizontal(
                origin.getX(),72,origin.getZ(),12000,8,b -> destination.matches(b) && EventActivity.family(b)==event,level.random,true,
                chunks.randomState().sampler());
            if (match == null) return null;
            center = match.getFirst();
            if (destination==Destination.JUNGLE) {
                // Prefer a clearing to a steep bamboo hillside for the first wave.
                var sparse=chunks.getGenerator().getBiomeSource().findBiomeHorizontal(origin.getX(),72,origin.getZ(),
                    6400,8,b -> b.is(Biomes.SPARSE_JUNGLE),level.random,true,chunks.randomState().sampler());
                if (sparse!=null) center=sparse.getFirst();
            }
        }
        if (event == DEPTHS) {
            BlockPos cavern=null;
            int bestFloor=0;
            for (int dx=-32;dx<=32;dx+=4) for (int dz=-32;dz<=32;dz+=4) {
                var column = center.offset(dx,0,dz);
                level.getChunkAt(column);
                for (int y=24;y>=-40;y--) {
                    var pos=column.atY(y);
                    if (safe(level,pos) && level.isEmptyBlock(pos.above(2)) && EventActivity.cave(level,pos)
                            && level.isEmptyBlock(pos.east()) && level.isEmptyBlock(pos.west())
                            && level.isEmptyBlock(pos.north()) && level.isEmptyBlock(pos.south())) {
                        int open=0;
                        for (int i=0;i<16;i++) {
                            var ray=pos.offset((int)(15*Math.cos(i*Math.PI/8)),0,(int)(15*Math.sin(i*Math.PI/8)));
                            for (int dy=-4;dy<=4;dy++) if (safe(level,ray.above(dy))
                                && level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK,ray.above(dy))==0
                                && openRoute(level,pos,ray.above(dy))) { open++; break; }
                        }
                        if (cavern==null || open>bestFloor) { cavern=pos; bestFloor=open; }
                        if (open>=6) return pos;
                    }
                }
            }
            return cavern;
        }
        BlockPos best=null;
        int score=-1;
        for (int radius=0;radius<=48;radius+=4) {
            for (int x=-radius;x<=radius;x+=4) for (int z=-radius;z<=radius;z+=4) {
                if (Math.max(Math.abs(x),Math.abs(z))!=radius) continue;
                var column=center.offset(x,0,z);
                level.getChunkAt(column);
                var pos=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,column);
                if (!safe(level,pos)) continue;
                if (event.followsBiome()) {
                    if (!destination.matches(level.getBiome(pos)) || EventActivity.family(level,pos)!=event) continue;
                    int points=0;
                    for(int i=0;i<12;i++) {
                        var test=pos.offset((int)(34*Math.cos(i*Math.PI/6)),0,(int)(34*Math.sin(i*Math.PI/6)));
                        level.getChunkAt(test);
                        var ground=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,test);
                        if (Math.abs(ground.getY()-pos.getY())<=6 && EventActivity.family(level,ground)==event
                            && level.getFluidState(ground.below()).isEmpty()) points++;
                    }
                    if (points>score) { best=pos; score=points; }
                    if (score>=8) return best;
                    continue;
                }
                if (event.global() && !level.canSeeSky(pos)) continue;
                return pos;
            }
        }
        return best;
    }
}
