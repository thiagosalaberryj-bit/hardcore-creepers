package ar.hardcorecreepers.core;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Disposable cabin with a closed door, intact glass, a blank wall and an actual bed. */
final class Refuge {
    static final int X=336;
    private final ServerLevel level;
    private final int y;
    private final Random r=new Random(421600);

    private Refuge(ServerLevel level) { this.level=level; y=level.getMinBuildHeight()+4; }
    private BlockPos at(int x,int h,int z) { return new BlockPos(X+x,y+h,z); }
    private void set(int x,int h,int z,Block b) { level.setBlock(at(x,h,z),b.defaultBlockState(),18); }
    static BlockPos bed(ServerLevel level) { return new BlockPos(X-3,level.getMinBuildHeight()+4,-4); }

    static void build(ServerLevel level) { new Refuge(level).build(); }

    private static Creeper intruder;
    private static boolean crossing, seen;
    static void check(MinecraftServer server,int t) {
        var l=server.overworld();
        var p=l.players().getFirst();
        var state=WorldEvents.get(server);
        int y=l.getMinBuildHeight()+4;
        var door=new BlockPos(X+5,y,0);
        p.resetLastActionTime();
        if (t==15) {
            EventLab.begin(server);
            state.data.getCompound("episode").putInt("elapsed",-1);
            SandLab.command(server,"gamerule doMobSpawning true");
            SandLab.command(server,"gamerule mobGriefing true");
            SandLab.command(server,"effect give @a minecraft:resistance infinite 4 true");
        }
        if (t>15 && t<64) {
            var group=l.getEntitiesOfClass(Creeper.class,p.getBoundingBox().inflate(44),c->c.getPersistentData().contains("hc5core:visitors"));
            if (!group.isEmpty() && !seen) {
                seen=true;
                System.out.println("VISITORLAB local="+WorldEvents.localAt(l,p.blockPosition())+" reinforcements="+group.size()
                    +" exterior="+group.stream().allMatch(c->l.canSeeSky(c.blockPosition()) && c.getTags().contains("hc4_fantasma")));
            }
        }
        if (t==64) {
            System.out.println("VISITORLAB reinforced="+seen);
            EventLab.cleanup(server);
            intruder=EventLab.example(server,"fantasma",9,0,0);
        }
        if (t>64 && t<=106 && intruder!=null && intruder.goalSelector.getAvailableGoals().stream()
            .anyMatch(g->g.isRunning() && g.getGoal() instanceof Visitors)) crossing=true;
        if (t==106) {
            for (int h=0;h<2;h++) l.setBlock(door.above(h),Blocks.STONE.defaultBlockState(),18);
        }
        if (t==175) {
            System.out.println("VISITORLAB warning="+crossing+" wall="+(intruder!=null && intruder.isAlive() && intruder.getX()>X+5));
            EventLab.cleanup(server);
            intruder=EventLab.example(server,"fantasma",0,0,6);
            if (intruder==null) throw new IllegalStateException("Missing test ghost");
            intruder.setNoAi(true);
        }
        if (t==201) {
            SandLab.command(server,"time set 432000");
            SandLab.command(server,"time add 20");
        }
        if (t==251) {
            System.out.println("VISITORLAB dawn="+state.natural.current()+" credits="+state.natural.player(p.getUUID()).getInt("learned_visitors")
                +" protection="+Visitors.protectedGhost(intruder));
            intruder.ignite();
        }
        if (t==301) System.out.println("VISITORLAB exploded="+!intruder.isAlive()
            +" glass="+l.getBlockState(new BlockPos(X,y+1,5)).is(Blocks.GLASS_PANE));
    }

    private void build() {
        for(int x=-47;x<=47;x+=16) for(int z=-47;z<=47;z+=16) level.getChunkAt(at(x,0,z));
        for(int x=-41;x<=41;x++) for(int z=-41;z<=41;z++) {
            double d=Math.hypot(x,z);
            if (d<8) continue;
            if ((Math.abs(x)<2 && z>0) || (Math.abs(z)<2 && x>0)) {
                set(x,-1,z,r.nextInt(5)==0 ? Blocks.GRAVEL : Blocks.COARSE_DIRT);
                continue;
            }
            if (d>12 && r.nextInt(24)==0) {
                int h=6+r.nextInt(8);
                for(int i=0;i<h;i++) set(x,i,z,Blocks.SPRUCE_LOG);
                for(int i=h-5;i<h+2;i++) {
                    int w=i>=h ? 1 : i%2==0 ? 2 : 3;
                    for(int a=-w;a<=w;a++) for(int b=-w;b<=w;b++) {
                        var p=at(x+a,i,z+b);
                        if (Math.abs(a)+Math.abs(b)<=w+1 && level.isEmptyBlock(p))
                            level.setBlock(p,Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true),18);
                    }
                }
            } else if (r.nextInt(8)==0 && level.isEmptyBlock(at(x,0,z))) set(x,0,z,Blocks.FERN);
        }
        for(int x=-5;x<=5;x++) for(int z=-5;z<=5;z++) {
            set(x,-1,z,Blocks.SPRUCE_PLANKS);
            if (Math.abs(x)==5 || Math.abs(z)==5) {
                for(int h=0;h<=4;h++) {
                    boolean pillar=Math.abs(x)==5 && Math.abs(z)==5 || Math.abs(z)==5 && Math.abs(x)==3;
                    set(x,h,z,pillar ? Blocks.DARK_OAK_LOG : h==0 ? Blocks.STONE_BRICKS : Blocks.SPRUCE_PLANKS);
                }
            } else if (Math.abs(x)==3 || Math.abs(z)==3) set(x,4,z,Blocks.STRIPPED_DARK_OAK_LOG);
        }
        for(int h=0;h<=6;h++) for(int x=-6+h;x<=6-h;x++) for(int z=-6+h;z<=6-h;z++)
            if(h==0 || Math.max(Math.abs(x),Math.abs(z))==6-h) set(x,5+h,z,Blocks.DARK_OAK_PLANKS);
        for(int x=-2;x<=2;x++) for(int h=1;h<=3;h++) {
            var glass=Blocks.GLASS_PANE.defaultBlockState().setValue(IronBarsBlock.EAST,true).setValue(IronBarsBlock.WEST,true);
            level.setBlock(at(x,h,5),glass,18);
            level.setBlock(at(x,h,-5),glass,18);
        }
        for(int z=-2;z<=2;z++) for(int h=1;h<=2;h++) set(-5,h,z,Blocks.GLASS);
        for(int h=0;h<2;h++) level.setBlock(at(5,h,0),Blocks.SPRUCE_DOOR.defaultBlockState()
            .setValue(DoorBlock.FACING,Direction.WEST).setValue(DoorBlock.HALF,h==0?DoubleBlockHalf.LOWER:DoubleBlockHalf.UPPER),18);
        for(int i=0;i<2;i++) level.setBlock(at(-3,0,-4+i),Blocks.CYAN_BED.defaultBlockState()
            .setValue(BedBlock.FACING,Direction.NORTH).setValue(BedBlock.PART,i==0?BedPart.HEAD:BedPart.FOOT),18);
        for(int side:new int[]{-1,1}) {
            for(int h=0;h<3;h++) set(4,h,side*4,Blocks.BOOKSHELF);
            set(side*4,0,4,Blocks.BARREL);
            set(side*4,1,4,Blocks.LANTERN);
            set(4,0,side*2,Blocks.BARREL);
            set(4,1,side*2,Blocks.LANTERN);
            set(side*3,0,9,Blocks.SPRUCE_FENCE);
            set(side*3,1,9,Blocks.SOUL_LANTERN);
            set(side*5,0,14,Blocks.COBBLESTONE_WALL);
            set(side*5,1,14,Blocks.SOUL_LANTERN);
        }
        set(-4,0,3,Blocks.CRAFTING_TABLE);
        set(-4,0,2,Blocks.FURNACE);
        for(int x=-2;x<=2;x++) for (int z=-2;z<=2;z++)
            set(x,-1,z,Math.abs(x)==2 || Math.abs(z)==2 ? Blocks.DARK_OAK_PLANKS : Blocks.OAK_PLANKS);
        for(int side : new int[]{-1,1}) {
            for(int h=0;h<=3;h++) set(side*5,h,6,Blocks.SPRUCE_FENCE);
            set(side*5,4,6,Blocks.SPRUCE_LOG);
            level.setBlock(at(side*4,4,6),Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING,true),18);
            for(int h=0;h<3;h++) level.setBlock(at(side*4,h,7),Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true),18);
        }
        for(int h=6;h<=11;h++) set(-3,h,1,Blocks.STONE_BRICKS);
        set(-3,12,1,Blocks.CAMPFIRE);
    }
}
