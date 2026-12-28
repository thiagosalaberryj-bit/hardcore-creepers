package ar.hardcorecreepers.core;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;

/** Fixed camera looking south across the lake in a new flat test world. */
final class SouthRidge {
    private final ServerLevel level;
    private final BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos();
    private final int y;
    private SouthRidge(ServerLevel level) {
        this.level=level;
        y=level.getMinBuildHeight()+3;
    }
    private void place(int x,int h,int z,Block block) {
        var state=block.defaultBlockState();
        if(block instanceof LeavesBlock) state=state.setValue(LeavesBlock.PERSISTENT,true);
        level.setBlock(pos.set(-z,y+h,x),state,2);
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
        for(int x=-3;x<=95;x++) for(int z=-66;z<=66;z++) {
            double shore=5+x*.30+Math.cos(x*.3)*2;
            double ridge=Math.max(x-48+6*Math.sin(z*.32),Math.abs(z)-shore);
            if (ridge<0) { place(x,0,z,Blocks.WATER); continue; }
            int h=(int)Math.min(ridge*.78, 9+6*Math.cos(z*.19+x*.27)+6*Math.sin(x*.29-z*.09)+x*.19);
            for(int j=1;j<=h;j++) place(x,j,z,j==h? (h>21?Blocks.SNOW_BLOCK:Blocks.GRASS_BLOCK):Blocks.STONE);
            if (h>0 && h<13 && rand.nextInt(29)==0) pine(x,h,z,6+rand.nextInt(7));
        }
        // Continue the shoreline behind the camera for the view facing west.
        for (int x=-34;x<=-4;x++) for (int z=-12;z<=45;z++) {
            int h=(int)Math.min(z-6+2*Math.sin(x*.3),9+3*Math.cos(z*.24)+4*Math.sin(x*.21));
            for(int j=1;j<=h;j++) place(x,j,z,j==h ? Blocks.GRASS_BLOCK:Blocks.STONE);
            if(h>1 && rand.nextInt(34)==0) pine(x,h,z,6+rand.nextInt(7));
        }
        pine(13,1,12,12);
        pine(16,1,-14,11);
        for(int x=-2;x<=7;x++) for(int z=-1;z<=1;z++) place(x,1,z,Blocks.SPRUCE_PLANKS);
        for(int z:new int[]{-1,1}) {
            place(7,1,z,Blocks.STRIPPED_SPRUCE_LOG);
            place(7,2,z,Blocks.SPRUCE_FENCE);
        }
        place(7,3,-1,Blocks.LANTERN);
        place(7,3,1,Blocks.LANTERN);
        // A beacon at the bend in the shore for a fixed scale and warm light.
        for(int h=1;h<=17;h++) for(int a=-2;a<=2;a++) for(int b=-2;b<=2;b++) {
            int rim=Math.max(Math.abs(a),Math.abs(b));
            if(h<13 && rim==2) place(44+a,h,-25+b,h==11?Blocks.POLISHED_ANDESITE:Blocks.STONE_BRICKS);
            if(h==13) place(44+a,h,-25+b,Blocks.DARK_OAK_PLANKS);
            if(h>=14 && h<=16) {
                if(Math.abs(a)==2 && Math.abs(b)==2) place(44+a,h,-25+b,Blocks.STRIPPED_SPRUCE_LOG);
                if(rim==0) place(44,h,-25,Blocks.SHROOMLIGHT);
                if(h==14 && rim==2) place(44+a,h,-25+b,Blocks.SPRUCE_FENCE);
            }
        }
        for(int h=17;h<=20;h++) for(int a=h-20;a<=20-h;a++) for(int b=h-20;b<=20-h;b++)
            place(44+a,h,-25+b,Blocks.DEEPSLATE_TILES);
        place(44,21,-25,Blocks.LIGHTNING_ROD);
    }

    // Flat clearing. Pairs of ground lights are the only scale references.
    private void clearing() {
        var rng=new java.util.Random(54);
        for(int x=-48;x<=48;x++) for(int z=-70;z<=70;z++) {
            if(CollapseStudy.PULSES)
                for(int layer=1;layer<8;layer++) place(x,layer,z,layer>=6?Blocks.DIRT:Blocks.STONE);
            place(x,8,z,Blocks.GRASS_BLOCK);
            if(Math.abs(z)>4 && rng.nextInt(19)==0) place(x,9,z,Blocks.SHORT_GRASS);
        }
        for(int r:new int[]{16,24,32}) for(int sign:new int[]{-1,1}) {
            place(0,8,r*sign,Blocks.SEA_LANTERN);
            place(r*sign,8,0,Blocks.SEA_LANTERN);
        }
        for(int i=-48;i<=48;i+=5) {
            for(int sign:new int[]{-1,1}) {
                pine(i,8,sign*41,7+rng.nextInt(7));
                pine(sign*42,8,i,7+rng.nextInt(7));
            }
        }
    }

    private void valley() {
        var rng=new java.util.Random(715);
        for(int x=CollapseStudy.TEMPEST?-26:-8;x<88;x++) for(int z=-57;z<=57;z++) {
            int ridge=CollapseStudy.TEMPEST?Math.max(x-50,Math.abs(z)-37):Math.max(x-37,Math.abs(z)-32);
            int h=8+(int)Math.max(0,Math.min(ridge*.83,10+5*Math.sin(x*.44+z*.27)+6*Math.sin(z*.37-x*.18)+x*.16));
            for(int k=1;k<=h;k++) place(x,k,z,k==h?(h>27?Blocks.SNOW_BLOCK:Blocks.GRASS_BLOCK):
                k==h-1?Blocks.DIRT:rng.nextInt(6)==0?Blocks.ANDESITE:Blocks.STONE);
            if(ridge>1 && h<23 && rng.nextInt(23)==0) pine(x,h,z,7+rng.nextInt(7));
        }
        for(int x=-5;x<3;x++) for(int z=-3;z<=3;z++) {
            place(x,CollapseStudy.TEMPEST?14:12,z,Blocks.SPRUCE_PLANKS);
            if(!CollapseStudy.TEMPEST && Math.abs(z)==3 && x==2) {
                for(int k=9;k<14;k++) place(x,k,z,Blocks.SPRUCE_LOG);
                place(x,14,z,Blocks.LANTERN);
            }
        }
        for(int i=0;i<2;i++) {
            int side=i==0?1:-1;
            pine(9,8,side*13,12);
            pine(16,8,side*24,14);
            pine(34,8,side*13,9);
            for(int k=0;k<14;k++) pine(38+rng.nextInt(4),8,side*(2+3*k),6+rng.nextInt(6));
        }
        for(int i=0;i<180;i++) {
            int x=6+rng.nextInt(30),z=rng.nextInt(61)-30;
            if(IslandLab.centres(level).stream().allMatch(p->Math.hypot(p.getZ()-x,p.getX()+z)>5.8)
                && level.isEmptyBlock(new BlockPos(-z,y+9,x)))
                place(x,9,z,i%21==0?Blocks.DANDELION:Blocks.SHORT_GRASS);
        }
        // Low shelves, with enough exposed rock to read the depth of the lift.
        for(var c:IslandLab.centres(level)) {
            int x=c.getZ(),z=-c.getX();
            for(int u=-4;u<=4;u++) for(int v=-4;v<=4;v++) {
                if(u*u+v*v>(Math.abs(c.getX())>20?21:11)+rng.nextInt(5)) continue;
                place(x+u,7,z+v,(u+v)%3==0?Blocks.ANDESITE:Blocks.STONE);
                place(x+u,8,z+v,(u*u+v*v)<5?Blocks.STONE:Blocks.DIRT);
                place(x+u,9,z+v,Blocks.GRASS_BLOCK);
            }
        }
    }

    static void build(MinecraftServer s) {
        var stage=new SouthRidge(s.overworld());
        for(String cmd:new String[]{"hc5_profile advanced","gamerule doDaylightCycle false",
                "gamerule doMobSpawning false","gamerule doWeatherCycle false","weather clear","time set 13400"})
            s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(),cmd);
        if(CollapseStudy.ISLANDS) {
            s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(),"gamerule randomTickSpeed 0");
            if(CollapseStudy.SINGULARITY) {
                stage.clearing();
                s.getPlayerList().getPlayers().getFirst().connection.teleport(.5,stage.y+9,.5,0,0);
                return;
            }
            stage.valley();
            s.getPlayerList().getPlayers().getFirst().connection.teleport(.5,stage.y+(CollapseStudy.TEMPEST?15:13),CollapseStudy.TEMPEST?2.25:.5,0,-12);
            return;
        }
        stage.lake();
        s.getPlayerList().getPlayers().getFirst().connection.teleport(.5,stage.y+2,.5,0,-19);
    }
}
