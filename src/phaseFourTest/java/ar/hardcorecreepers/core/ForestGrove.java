package ar.hardcorecreepers.core;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.core.Direction;

/** Fixed seed, only in the throwaway flat test world. Z+ faces the clearing. */
final class ForestGrove {
    static final int X = 144;
    private final ServerLevel level;
    private final Random r = new Random(27344);
    private final int y;

    ForestGrove(ServerLevel level) {
        this.level=level;
        y=level.getMinBuildHeight()+4;
    }

    private BlockPos at(int x,int h,int z) { return new BlockPos(X+x,y+h,z); }
    private void put(int x,int h,int z,Block b) { level.setBlock(at(x,h,z),b.defaultBlockState(),18); }

    void plant() {
        for(int x=-64;x<64;x+=16) for(int z=-64;z<64;z+=16) level.getChunkAt(at(x,0,z));
        for(int x=-64;x<64;x+=32) for(int z=-64;z<64;z+=32)
            SandLab.command(level.getServer(),"fillbiome "+(X+x)+" "+(y-4)+" "+z+" "+(X+x+31)+" "+(y+23)+" "+(z+31)+" minecraft:forest");
        for(int x=-50;x<=50;x++) for(int z=-50;z<=50;z++) {
            if (Math.abs(x)<=2 && Math.abs(z)<22) {
                if (Math.abs(x)<2 || r.nextBoolean()) put(x,-1,z,r.nextInt(4)==0 ? Blocks.COARSE_DIRT : Blocks.PODZOL);
                continue;
            }
            if (Math.abs(x)<5 && Math.abs(z)<12) continue;
            int plant=r.nextInt(80);
            if (plant<16) put(x,0,z,Blocks.SHORT_GRASS);
            else if(plant<21) put(x,0,z,Blocks.FERN);
            else if(plant<24) put(x,0,z,plant==21?Blocks.AZURE_BLUET:plant==22?Blocks.LILY_OF_THE_VALLEY:Blocks.DANDELION);
        }
        for (int x=-48;x<=48;x+=5) for (int z=-48;z<=48;z+=5) {
            int a=x+r.nextInt(4), b=z+r.nextInt(4);
            if (Math.abs(a)<=5 && Math.abs(b)<=21 || Math.abs(a)<=10 && Math.abs(b)<11) continue;
            tree(a,b,4+r.nextInt(5),r.nextInt(5)==0);
        }
        tree(-6,3,7,true);
        tree(6,1,6,false);
        tree(5,8,5,false);
        tree(-7,8,7,false);
        tree(-4,-5,6,false);
        tree(5,-7,7,true);
        // Overhanging bough with an open approach and a path underneath.
        for(int x=1; x<=4; x++) leaf(x,4,8);
        for(int x=0; x<=3; x++) leaf(x,4,7);
        for(int x=0; x<=2; x++) for(int h=5; h<=7; h++) put(x,h,7,Blocks.AIR);
        for(int x=-1;x<=1;x++) for(int z : new int[]{-5,-10,-15})
            level.setBlock(at(x,0,z),Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS,Direction.Axis.X),18);
    }

    private void leaf(int x,int h,int z) {
        if (level.isEmptyBlock(at(x,h,z)))
            level.setBlock(at(x,h,z),Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE,2),18);
    }

    private void tree(int x,int z,int height,boolean birch) {
        for(int h=0;h<height;h++) put(x,h,z,birch ? Blocks.BIRCH_LOG : Blocks.OAK_LOG);
        for(int h=-2; h<=1; h++) {
            int width = h==1 ? 1 : h==0 || birch ? 2 : 3;
            for(int i=-width;i<=width;i++) for(int j=-width;j<=width;j++) {
                if(i*i+j*j>width*width+1 || (Math.abs(i)==width || Math.abs(j)==width) && r.nextInt(5)==0) continue;
                leaf(x+i,height+h,z+j);
            }
        }
        if(!birch && r.nextBoolean()) put(x+1,0,z,Blocks.MOSSY_COBBLESTONE);
    }
}
