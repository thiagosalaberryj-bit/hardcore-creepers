package ar.hardcorecreepers.core;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import static ar.hardcorecreepers.core.WorldEvent.DEPTHS;

final class Cavern {
    static final int X=-336;
    private static Creeper ghost, ordinary, hunter;
    private static volatile int revision;
    private static double speed;

    static void build(ServerLevel level) {
        var rng=new java.util.Random(2002);
        int floor=level.getMinBuildHeight()+4;
        for(int x=-28;x<=28;x++) for(int z=-23;z<=30;z++) {
            var at=new BlockPos(X+x,floor,z);
            double edge=Math.hypot(x*.95,z-3)+1.8*Math.sin(x*.42)+Math.cos(z*.65);
            int ceiling=(int)(9+Math.cos(x*.36)*1.6+Math.sin(z*.4)*1.7+rng.nextDouble()*2);
            boolean pool=Math.hypot(x+9,z-12)<6;
            level.setBlock(at.below(),(pool?Blocks.WATER:rng.nextInt(5)==0?Blocks.TUFF:Blocks.DEEPSLATE).defaultBlockState(),2);
            if (pool) level.setBlock(at.below(2),Blocks.DEEPSLATE.defaultBlockState(),2);
            int base=edge>24 || z==-23 || Math.abs(x)==28 || z==30 ? 0 : edge>22 ? rng.nextInt(4)+1 : ceiling;
            boolean pillar=Math.hypot(Math.abs(x)-7,z-7)<2.1 || Math.hypot(x-9,z+6)<2.8;
            // Always leave three solid blocks overhead, even at the tallest arches.
            for(int h=pillar?0:base;h<Math.max(15,ceiling+3);h++) {
                var block=h>=11?Blocks.STONE:rng.nextInt(4)==0?Blocks.TUFF:Blocks.DEEPSLATE;
                if (h<ceiling && rng.nextInt(45)==0) block=Blocks.DEEPSLATE_DIAMOND_ORE;
                level.setBlock(at.above(h),block.defaultBlockState(),2);
            }
            if (base==ceiling && !pillar && rng.nextInt(30)==0)
                for(int i=0;i<rng.nextInt(4)+1;i++) level.setBlock(at.above(ceiling-i-1),Blocks.DRIPSTONE_BLOCK.defaultBlockState(),2);
        }
        for(int[] dot:new int[][]{{-4,3},{5,6},{-2,14},{9,-4},{-9,-9},{11,14},{-15,11},{1,20}}) {
            var at=new BlockPos(X+dot[0],floor,dot[1]);
            level.setBlock(at,Blocks.COBBLED_DEEPSLATE.defaultBlockState(),2);
            level.setBlock(at.above(),(dot[0]==5||dot[1]<0?Blocks.TORCH:Blocks.SOUL_TORCH).defaultBlockState(),2);
        }
        for(int i=0;i<10;i++) {
            var at=new BlockPos(X+9+rng.nextInt(4),floor,8+rng.nextInt(4));
            int h=1+rng.nextInt(3);
            for(int y=0;y<h;y++) level.setBlock(at.above(y),Blocks.AMETHYST_BLOCK.defaultBlockState(),2);
            level.setBlock(at.above(h),Blocks.AMETHYST_CLUSTER.defaultBlockState(),2);
        }
    }

    static void test(Minecraft mc,MinecraftServer s,int t) {
        if(t==3) mc.options.hideGui=true;
        if(t==60) SandLab.capture(mc,"depths");
        if(t==111) SandLab.capture(mc,"blackout");
        if(t==140) SandLab.capture(mc,"blackout-wall");
        if(t==53 || t==68 || t==79) Bestiary.eventAction(DEPTHS,-2,0,0);
        if(t==242) Bestiary.eventAction(DEPTHS,39,revision,0);
        if(t==262 || t==316 || t==405) key(mc,true);
        if(t==264 || t==318 || t==432) key(mc,false);
        if(t==342) SandLab.capture(mc,"thread");
        if(t==430) {
            mc.options.hideGui=false;
            System.out.println("CAVERN controls="+(mc.screen==null?"missing":mc.screen.getTitle().getString()));
            SandLab.capture(mc,"thread-menu");
        }
        if(t==435) { mc.setScreen(null); mc.options.hideGui=true; }
        if(t==480) SandLab.capture(mc,"thread-flash");
        if(t==570) { mc.stop(); return; }
        s.execute(()->{
            var p=s.getPlayerList().getPlayers().getFirst();
            var w=WorldEvents.get(s);
            var h=w.natural.player(p.getUUID());
            var ep=w.data.getCompound("episode");
            var y=s.overworld().getMinBuildHeight()+4;
            p.resetLastActionTime();
            if(t==10) {
                EventLab.begin(s);
                ep=w.data.getCompound("episode");
                ep.putInt("elapsed",-1);
                ep.putInt("duration",9);
                SandLab.command(s,"effect give @p minecraft:resistance 30 4 true");
                System.out.println("CAVERN day="+Progression.day(s.getScoreboard())+" cave="+EventActivity.cave(s.overworld(),p.blockPosition()));
            }
            if(t==45) {
                for (int slot=0;slot<36;slot++) if (p.getInventory().getItem(slot).isEmpty())
                    p.getInventory().setItem(slot,new net.minecraft.world.item.ItemStack(Items.BRICKS,64));
            }
            if(t==62) {
                System.out.println("CAVERN full="+p.getInventory().getFreeSlot()+" current="+w.natural.current()+" before="+EventBook.pictures(h,DEPTHS));
                for (int slot=0;slot<36;slot++) if (p.getInventory().getItem(slot).is(Items.BRICKS))
                    p.getInventory().removeItemNoUpdate(slot);
            }
            if(t==80) {
                ghost=EventLab.example(s,"fantasma",-1,0,7);
                ghost.setNoAi(true);
                ordinary=EventLab.example(s,"normal",0,0,7);
                ordinary.setNoAi(true);
                ordinary.setGlowingTag(true);
                hunter=EventLab.example(s,"cazador",3,0,7);
                hunter.setNoAi(true);
                speed=ghost.getAttributeValue(Attributes.MOVEMENT_SPEED);
            }
            if(t==90) {
                System.out.println("CAVERN claimed="+p.getInventory().countItem(Items.PAINTING)+" left="+EventBook.pictures(h,DEPTHS));
                // A player under a full roof still sees the reveal if the explosion is
                // under a thin arch. Keep an opaque ceiling but only two natural blocks.
                var column=new BlockPos(X+1,y,3);
                for (int i=4;i<18;i++) s.overworld().setBlock(column.above(i),
                    (i==12 || i==13 ? Blocks.STONE : Blocks.AIR).defaultBlockState(),2);
                System.out.println("CAVERN thin roof="+!EventActivity.cave(s.overworld(),column));
                var c=EventLab.example(s,"flashbang",1,0,3);
                c.setNoAi(true);
                c.ignite();
            }
            if(t==114) System.out.println("CAVERN flash="+p.hasEffect(Flashbang.FLASHED)+" speed="+ghost.getAttributeValue(Attributes.MOVEMENT_SPEED)/speed+" range="+ghost.getAttributeValue(Attributes.FOLLOW_RANGE));
            if(t==130 || t==146) {
                for(int i=0;i<3;i++) for(int dx=-1;dx<=0;dx++)
                    s.overworld().setBlock(new BlockPos(X+dx,y+i,4),(t==130?Blocks.STONE:Blocks.AIR).defaultBlockState(),2);
            }
            if(t==230) {
                var pages=Bestiary.snapshot(p).getCompound("events");
                revision=pages.getInt("revision");
                System.out.println("CAVERN won="+h.getInt("learned_depths")+" speed="+ghost.getAttributeValue(Attributes.MOVEMENT_SPEED)/speed);
                EventLab.cleanup(s);
            }
            if(t==252) System.out.println("CAVERN helmet="+SoulThread.rank(p));
            if(t>=270 && t<=309 && t%3==0)
                p.connection.teleport(X+.5,y,(t-270)/3+.5,180,22);
            if(t>=351 && t<=390 && t%3==0)
                p.connection.teleport(X+.5,y,(390-t)/3+.5,180,22);
            if(t==309 || t==399) System.out.println("CAVERN route="+h.getCompound("routes"));
            if(t==440) {
                p.connection.teleport(X+.5,y,.5,0,5);
                ordinary=EventLab.example(s,"normal",0,0,7);
                ordinary.setNoAi(true);
                ghost=EventLab.example(s,"fantasma",-3,0,6);
                ghost.setNoAi(true);
                hunter=EventLab.example(s,"cazador",3,0,7);
                hunter.setNoAi(true);
            }
            if(t==454) {
                var flash=EventLab.example(s,"flashbang",1,0,3);
                flash.setNoAi(true);
                flash.ignite();
            }
            if(t==484 || t==501) {
                for(int i=0;i<3;i++) s.overworld().setBlock(new BlockPos(X,y+i,4),
                    (t==484?Blocks.STONE:Blocks.AIR).defaultBlockState(),2);
            }
        });
        if (t==120 || t==140 || t==170 || t==450 || t==478 || t==493 || t==509 || t==562) {
            boolean flashing=mc.player.hasEffect(Flashbang.FLASHED);
            boolean expected=t!=450 && t!=562;
            boolean normal=outlined(mc,ordinary), blue=outlined(mc,ghost), special=outlined(mc,hunter);
            boolean pass=flashing==expected && normal==(t==478 || t==509) && blue==(expected && t!=140)
                && (!expected || special==(t>=478));
            System.out.println("CAVERN flash t="+t+" active="+flashing+" normal="+normal+" ghost="+blue
                +" hunter="+special+" "+(pass?"PASS":"FAIL"));
        }
    }

    private static boolean outlined(Minecraft mc,Creeper creeper) {
        var c=mc.level.getEntity(creeper.getId());
        if(c==null) throw new IllegalStateException("Missing test creeper");
        return mc.shouldEntityAppearGlowing(c);
    }

    private static void key(Minecraft mc,boolean pressed) {
        for (var key:mc.options.keyMappings) if (key.getName().equals("key.hc5core.thread")) key.setDown(pressed);
    }
}
