package ar.hardcorecreepers.core;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;

/** Fixed camera looking east from a dock in a new flat test world. */
final class LakeStage {
    private final ServerLevel level;
    private final BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos();
    private final int y;
    private LakeStage(ServerLevel level) {
        this.level=level;
        y=level.getMinBuildHeight()+3;
    }
    private void place(int x,int h,int z,Block block) {
        var state=block.defaultBlockState();
        if(block instanceof LeavesBlock) state=state.setValue(LeavesBlock.PERSISTENT,true);
        level.setBlock(pos.set(x,y+h,z),state,2);
    }
    private void pine(int x,int h,int z,int height) {
        for(int j=3;j<=height;j++) {
            int radius=j>=height-1?0:(height-j)/5+(j%3==0 ? 0:1);
            for(int dx=-radius;dx<=radius;dx++) for(int dz=-radius;dz<=radius;dz++)
                if(dx*dx+dz*dz<=radius*radius+1) place(x+dx,h+j,z+dz,Blocks.SPRUCE_LEAVES);
        }
        for (int j=1;j<height;j++) place(x,h+j,z,Blocks.SPRUCE_LOG);
    }

    private void lake() {
        var rand=new java.util.Random(514);
        for(int x=-3;x<=87;x++) for(int z=-45;z<=45;z++) {
            double shore=5+x*.30+Math.cos(x*.3)*2;
            double ridge=Math.max(x-48+6*Math.sin(z*.32),Math.abs(z)-shore);
            if (ridge<0) { place(x,0,z,Blocks.WATER); continue; }
            int h=(int)Math.min(ridge*.69, 9+6*Math.cos(z*.19+x*.27)+6*Math.sin(x*.29-z*.09)+x*.13);
            for(int j=1;j<=h;j++) place(x,j,z,j==h? (h>18?Blocks.SNOW_BLOCK:Blocks.GRASS_BLOCK):Blocks.STONE);
            if (h>0 && h<15 && rand.nextInt(29)==0) pine(x,h,z,6+rand.nextInt(7));
        }
        pine(13,1,9,12);
        pine(16,1,-10,10);
        for(int x=-2;x<=7;x++) for(int z=-1;z<=1;z++) place(x,1,z,Blocks.SPRUCE_PLANKS);
        for(int z:new int[]{-1,1}) {
            place(7,1,z,Blocks.STRIPPED_SPRUCE_LOG);
            place(7,2,z,Blocks.SPRUCE_FENCE);
        }
        place(7,3,-1,Blocks.LANTERN);
    }

    static void build(MinecraftServer s) {
        var stage=new LakeStage(s.overworld());
        for(String cmd:new String[]{"hc5_profile advanced","gamerule doDaylightCycle false",
                "gamerule doMobSpawning false","gamerule doWeatherCycle false","weather clear","time set 14700"})
            s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(),cmd);
        stage.lake();
        s.getPlayerList().getPlayers().getFirst().connection.teleport(.5,stage.y+2,.5,-90,-14);
    }
}
