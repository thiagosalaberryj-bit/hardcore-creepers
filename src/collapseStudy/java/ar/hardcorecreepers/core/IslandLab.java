package ar.hardcorecreepers.core;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Single-player stage. Only the test seed and sight lines are fixed, never the terrain motion. */
@EventBusSubscriber(modid="hc5core")
final class IslandLab {
    static final int[] FRAMES={315,356,373,394,425,510,690,830,969,994,1014,1038,1062,1086,1110,1135,1190,1425};
    static final String[] SHOTS={"antes","pulso","despegue","ascenso","flotando","conjunto","maximo","vista",
        "suspension","caida1","caida2","caida3","caida4","caida5","caida6","polvo","regreso","amanecer"};
    static volatile int age=-1;
    private static volatile MinecraftServer server;
    private static volatile boolean passed;
    private static long start;
    private static volatile List<PulseIsland> flight=List.of();
    private static PulseIsland orphan;
    private static net.minecraft.world.entity.animal.Cow victim;
    private static void probe(ServerLevel l,PulseIsland island) {
        var home=island.originals().keySet().iterator().next();
        victim=net.minecraft.world.entity.EntityType.COW.create(l);
        victim.setNoAi(true);
        victim.setNoGravity(true);
        victim.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(80);
        victim.setHealth(80);
        l.addFreshEntity(victim);
        var delta=island.getY()+3-home.getY();
        var low=island.originals().keySet().stream().filter(p->p.getX()==home.getX() && p.getZ()==home.getZ())
            .mapToInt(BlockPos::getY).min().orElseThrow()+delta;
        var edge=island.originals().keySet().stream().filter(p->p.getY()==home.getY())
            .max(java.util.Comparator.comparingInt(BlockPos::getX)).orElseThrow();
        var x=island.getX();
        var z=island.getZ();
        victim.setPos(x,low-victim.getBbHeight()-.2,z);
        victim.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(0,1,0));
        check(Math.abs(victim.getBoundingBox().maxY-low)<.001,"underside");
        victim.setPos(edge.getX()+1.2+victim.getBbWidth()/2.,home.getY()+delta+.05,edge.getZ()+.5);
        victim.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(-1,0,0));
        check(Math.abs(victim.getBoundingBox().minX-edge.getX()-1)<.001,"side");
        victim.setPos(x,home.getY()+delta+1.2,z);
        victim.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(0,-1,0));
        check(Math.abs(victim.getY()-home.getY()-delta-1)<.001,"top");
        victim.setPos(x,home.getY()+1,z);
        victim.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        System.out.println("ISLAND underside, side and top OK");
    }
    private static List<PulseIsland> natural=List.of();
    private static boolean live=true;
    private static final List<String> impacts=new ArrayList<>();
    static final int PULSE=240;

    static List<BlockPos> centres(ServerLevel l) {
        int y=l.getMinBuildHeight()+12;
        return List.of(new BlockPos(8,y,12),new BlockPos(-8,y,12),
            new BlockPos(5,y,28),new BlockPos(-5,y,28),
            new BlockPos(23,y,26),new BlockPos(-23,y,26));
    }

    static void begin(MinecraftServer s) { server=s; }
    private static void check(boolean ok,String why) {
        if(!ok) throw new AssertionError("ISLAND "+why);
    }
    private static void returned(ServerLevel l,PulseIsland e) {
        e.originals().forEach((p,b)->check(l.getBlockState(p)==b,"Material mismatch "+p));
    }

    private static void exercise(ServerLevel l) {
        var pos=centres(l).getFirst();
        var rng=RandomSource.create(422);
        var only=List.of(pos);
        var old=l.getBlockState(pos);
        l.setBlockAndUpdate(pos,Blocks.CHEST.defaultBlockState());
        check(PulseIsland.launch(l,only,rng,()->true).isEmpty() && l.getBlockEntity(pos)!=null,"chest");
        l.setBlockAndUpdate(pos,old);
        boolean[] live={true};
        var cancelled=PulseIsland.launch(l,only,rng,()->live[0]).getFirst();
        check(PulseIsland.launch(l,only,rng,()->true).isEmpty(),"overlap");
        live[0]=false;
        cancelled.tick();
        returned(l,cancelled);
        check(cancelled.isRemoved() && !cancelled.landed,"cancellation");
        orphan=PulseIsland.launch(l,only,rng,()->true).getFirst();
        orphan.discard();
        System.out.println("ISLAND chest, overlap and cancellation passed");
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        if(server==null || event.getServer()!=server || passed) return;
        var level=server.overworld();
        if(start==0) {
            start=level.getGameTime();
            exercise(level);
        }
        int now=(int)(level.getGameTime()-start);
        if(now==100) {
            returned(level,orphan);
            System.out.println("ISLAND orphan recovery passed");
        }
        if(now==110) {
            var ground=centres(level).getFirst();
            natural=PulseIsland.around(level,ground.above(),RandomSource.create(512),()->live,0,true);
            check(natural.size()>10,"automatic search found "+natural.size());
            check(natural.getFirst().originals().containsKey(ground),"ride starts underfoot");
            check(natural.stream().map(i->i.hold).distinct().count()==natural.size(),"staggered impact");
        }
        if(now==165) live=false;
        if(now==168) {
            for(var island:natural) {
                check(island.isRemoved() && !island.landed,"airborne cancellation");
                for(var cell:island.originals().keySet()) check(!RisingBlock.reserved(level,cell),"unreleased cell");
            }
            System.out.println("ISLAND automatic search and airborne cancellation passed count="+natural.size());
        }
        // Keep the recovery tests out of the recording.
        now-=200;
        if(now<0) return;
        if(now==PULSE) {
            flight=PulseIsland.launch(level,centres(level),RandomSource.create(5172),()->true);
            check(flight.size()==6,"expected six islands, found "+flight.size());
            Set<Integer> slots=new HashSet<>(),heights=new HashSet<>(),widths=new HashSet<>();
            for(var island:flight) {
                check(island.hold>=360 && island.hold<=440 && slots.add(island.hold),"hold or duplicate");
                check(island.offset(0)==0 && island.offset(island.duration())==0,"trajectory");
                int n=island.originals().size();
                check(n>12 && n<=PulseIsland.MAX_BLOCKS && island.shape().length==4*n,"shape");
                check(island.height>=7 && island.height<=19 && heights.add(island.height),"height");
                var bounds=island.originals().keySet().stream().mapToInt(BlockPos::getX).summaryStatistics();
                int width=bounds.getMax()-bounds.getMin()+1;
                widths.add(width);
                System.out.println("ISLAND width="+width+" height="+island.height+" hold="+island.hold+" blocks="+n);
            }
            check(widths.size()>=3,"widths "+widths);
        }
        for(var island:flight) {
            int dt=now-PULSE;
            if(island==flight.getFirst() && dt==island.duration()-21) probe(level,island);
            if(dt<island.duration()) {
                check(!island.isRemoved(),"early despawn tick="+dt);
                if(dt>0) check(Math.abs(island.getY()-(island.originals().keySet().iterator().next().getY()-3+island.offset(dt)))<.001,"trajectory "+dt);
                if(dt%40==0) for(var p:island.originals().keySet()) check(RisingBlock.reserved(level,p),"reservation "+dt);
            } else if(dt==island.duration()) {
                returned(level,island);
                check(island.landed,"impact");
                if(island==flight.getFirst()) {
                    System.out.println("ISLAND crush damage="+(80-victim.getHealth()));
                    check(victim.getHealth()==60,"single crush");
                    victim.discard();
                }
                impacts.add(now+","+island.getX()+","+island.getZ()+","+island.pitch+","+island.hold+","+island.originals().size());
                System.out.println("ISLAND landed "+impacts.getLast());
            }
        }
        if(now==800) {
            check(impacts.size()==6,"impact count");
            for(var island:flight) {
                check(island.isRemoved(),"carrier survived landing");
                returned(level,island);
            }
        }
        age=now;
        if(now>=960) passed=true;
    }
    static void verify(Path dir) throws IOException {
        check(age>=959 && impacts.size()==6,"incomplete");
        Files.write(dir.resolve("impacts.csv"),impacts);
        server=null;
    }
    static void camera(LocalPlayer player,float t) {
        float turn=CollapseSky.ramp(t,18,21)-CollapseSky.ramp(t,21,25)
            -CollapseSky.ramp(t,24,27)+CollapseSky.ramp(t,27,31);
        float sky=CollapseSky.ramp(t,2,7)-CollapseSky.ramp(t,8,12);
        float up=CollapseSky.ramp(t,12,15)-CollapseSky.ramp(t,32,38);
        float shake=0;
        for(var island:flight) {
            float dt=t-(PULSE+island.duration())/20f;
            if(dt>=0 && dt<.5) shake+=.68f*(float)(Math.exp(-7*dt)*Math.sin(42*dt));
        }
        player.yRotO=14*turn;
        player.setYRot(player.yRotO);
        player.xRotO=4-25*sky-20*up+shake;
        player.setXRot(player.xRotO);
    }
}
