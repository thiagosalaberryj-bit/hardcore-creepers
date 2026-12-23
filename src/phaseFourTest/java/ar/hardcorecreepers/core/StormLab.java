package ar.hardcorecreepers.core;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;

final class StormLab {
    // Keep the manual selector's desert intact. Standalone recording worlds use the spawn chunks.
    static final int X=EventFilm.enabled()?0:512;
    private static boolean built;
    private static Creeper tempest;
    static void build(ServerLevel w){
        if(built) return;
        built=true;
        var rand=new java.util.Random(997);
        int y=w.getMinBuildHeight()+4;
        for(int z=-13;z<66;z++)for(int x=-52;x<=52;x++){
            double r=Math.hypot(x,z),edge=Math.max(0,Math.min(1,(r-17)/28));
            int h=(int)(edge*(7+Math.sin(x*.25+z*.06)*4+Math.cos(z*.27)*3+Math.cos(x*.09)*3));
            var p=new BlockPos(X+x,y-1,z);
            for(int i=0;i<=Math.max(h,13);i++) {
                var pos=p.above(i);
                if(i<=h) w.setBlock(pos,(i==h?Blocks.GRASS_BLOCK:i>h-3?Blocks.DIRT:Blocks.STONE).defaultBlockState(),2);
                else if(!w.isEmptyBlock(pos)) w.removeBlock(pos,false);
            }
        }
        for(int z=18;z<60;z+=2)for(int x=-47;x<48;x+=2) {
            if(rand.nextFloat()>.16 || Math.abs(x)<12 && z<52) continue;
            var p=w.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,new BlockPos(X+x,y,z));
            int h=5+rand.nextInt(8);
            for(int i=0;i<h;i++) w.setBlock(p.above(i),Blocks.SPRUCE_LOG.defaultBlockState(),2);
            for(int i=2;i<=h+1;i++){
                int width=Math.min(3,(h+2-i)/3+(i%2));
                for(int dx=-width;dx<=width;dx++) for(int dz=-width;dz<=width;dz++)
                    if(dx*dx+dz*dz<=width*width+1 && (i>=h || dx!=0 || dz!=0))
                        w.setBlock(p.offset(dx,i,dz),Blocks.SPRUCE_LEAVES.defaultBlockState()
                            .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT,true),2);
            }
        }
        for(int i:new int[]{-1,1}) for(int z:new int[]{5,13,21}){
            var p=new BlockPos(X+i*(4+z/3),y,z);
            for(int j=0;j<4;j++)w.setBlock(p.above(j), (j==0?Blocks.DEEPSLATE_BRICKS:j==3?Blocks.CUT_COPPER:Blocks.DARK_OAK_LOG).defaultBlockState(),2);
            w.setBlock(p.above(4),Blocks.LIGHTNING_ROD.defaultBlockState(),3);
            w.setBlock(p.offset(0,2,-1),Blocks.DARK_OAK_FENCE.defaultBlockState(),3);
            w.setBlock(p.offset(0,3,-1),Blocks.LANTERN.defaultBlockState(),3);
        }
        var p=w.players().getFirst();
        if(EventFilm.enabled()){
            p.getInventory().setItem(2,new ItemStack(Items.BOW));
            p.getInventory().setItem(6,new ItemStack(Items.CROSSBOW));
            p.getInventory().setItem(8,new ItemStack(Items.ARROW,64));
        } else {
            p.getInventory().add(new ItemStack(Items.CROSSBOW));
        }
    }

    static void test(Minecraft mc,MinecraftServer server,int t){
        mc.options.hideGui=true;
        mc.player.setYRot(0);
        mc.player.setXRot(t>=46 && t<92 ? 23 : t<135?-21:t<165?-36:t<224?7:-12);
        if(t==12 || t==35 || t==65 || t==84 || t==123 || t==151 || t==184 || t==201 || t==210 || t==223 || t==263 || t==309 || t==356)
            SandLab.capture(mc,"sky"+t);
        if(t==900){ mc.stop();return; }
        server.execute(()->{
            var state=WorldEvents.get(server);
            if(t==4){
                EventLab.begin(server);
                var ep=state.data.getCompound("episode");
                // Allow multiple ordinary volleys in phase V.
                ep.putInt("duration",40);
                ep.putInt("elapsed",-1);
            }
            if(t==32) {
                var player=server.overworld().players().getFirst();
                EternalStorm.residual(server.overworld(),player.position(),11f);
            }
            if(t==97){
                tempest=EventLab.example(server,"tempestad",2,0,7);
                tempest.setNoAi(true);
            }
            if(t==172) {
                tempest.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)
                    .addOrReplacePermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                        net.minecraft.resources.ResourceLocation.parse("hc5core:tempestad_charge"),.1,
                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
                tempest.ignite();
            }

            if(t==650) {
                // Check overlapping phase V warnings in an open area away from the crater.
                var level=server.overworld();
                var player=level.players().getFirst();
                player.teleportTo(X+.5,level.getMinBuildHeight()+4,-36.5);
            }
            if(t%40==10) System.out.println("SKY "+t+" "+state.natural.stormPhase()+" left="+state.natural.remaining());
            if(t==860)System.out.println("SKY learned "+state.natural.player(server.overworld().players().getFirst().getUUID()).getInt("learned_storm"));
        });
    }
}
