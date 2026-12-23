package ar.hardcorecreepers.core;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;

/** A dry path, shallow channels to rinse off scent and roots to break line of sight. */
final class MistMarsh {
    static final int X=-176;

    static void plant(ServerLevel level) {
        int y=level.getMinBuildHeight()+4;
        var r=new Random(83412);
        for(int x=-64;x<64;x+=16) for(int z=-64;z<64;z+=16) level.getChunkAt(new BlockPos(X+x,y,z));
        for(int x=-64;x<64;x+=32) for(int z=-64;z<64;z+=32)
            SandLab.command(level.getServer(),"fillbiome "+(X+x)+" "+(y-4)+" "+z+" "+(X+x+31)+" "+(y+23)+" "+(z+31)+" minecraft:mangrove_swamp");
        for(int x=-49;x<=49;x++) for(int z=-49;z<=49;z++) {
            var pos=new BlockPos(X+x,y-1,z);
            if (Math.abs(x)<=3 && Math.abs(z)<24) {
                level.setBlock(pos,r.nextInt(4)==0?Blocks.COARSE_DIRT.defaultBlockState():Blocks.MUD.defaultBlockState(),18);
                continue;
            }
            double pool=Math.sin(x*.26+Math.sin(z*.23))+Math.cos(z*.19)+.5*Math.cos(x*.43-z*.25);
            if (pool>1 || Math.abs(x)>=4 && Math.abs(x)<=7 && Math.abs(z)<5) {
                level.setBlock(pos,Blocks.WATER.defaultBlockState(),18);
                if (r.nextInt(14)==0) level.setBlock(pos.above(),Blocks.LILY_PAD.defaultBlockState(),18);
            } else if (r.nextInt(4)==0) {
                level.setBlock(pos.above(),r.nextBoolean()?Blocks.FERN.defaultBlockState():Blocks.SHORT_GRASS.defaultBlockState(),18);
            }
        }
        var leaves=Blocks.MANGROVE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT,true);
        for(int x=-45;x<=45;x+=7) for(int z=-45;z<=45;z+=7) {
            var pos=new BlockPos(X+x+r.nextInt(4),y,z+r.nextInt(4));
            if (Math.abs(pos.getX()-X)<6 || r.nextInt(5)==0) continue;
            int height=5+r.nextInt(4);
            for(int h=0;h<height;h++) level.setBlock(pos.above(h),Blocks.MANGROVE_LOG.defaultBlockState(),18);
            for(var dir:net.minecraft.core.Direction.Plane.HORIZONTAL) {
                level.setBlock(pos.relative(dir).above(),Blocks.MANGROVE_ROOTS.defaultBlockState(),18);
                level.setBlock(pos.relative(dir,2),Blocks.MANGROVE_ROOTS.defaultBlockState(),18);
            }
            for (int a=-3;a<=3;a++) for (int b=-3;b<=3;b++) {
                int d=a*a+b*b;
                if (d>10 || d>6 && r.nextBoolean()) continue;
                for(int h=d>6?-1:0;h<=(d>5?0:1);h++) level.setBlock(pos.offset(a,height+h,b),leaves,18);
                if(d>6 && r.nextInt(5)==0) level.setBlock(pos.offset(a,height-2,b),leaves,18);
            }
        }
    }
}
