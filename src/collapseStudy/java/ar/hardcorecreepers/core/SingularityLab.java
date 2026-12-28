package ar.hardcorecreepers.core;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

@EventBusSubscriber(modid="hc5core")
final class SingularityLab {
    static final int[] FRAMES={35,87,105,164,219,280,410,425,460,497,533,570,620,741,845,889,905,935,965,999,1052,1116};
    static final String[] SHOTS={"inicio","carrera","cerca","carga","atraccion","nucleo","base","radio16","radio20",
        "radio24","radio28","radio32","colapso","tempestad","explosion","avisos","rayo1","rayo2","rayo3","campos","residuo","limpio"};
    private static volatile MinecraftServer server;
    private static long start;
    private static int floor, ignition=-1,blast=-1,hits;
    private static Creeper mob;
    private static float power;
    private static Vec3 origin;
    private static final List<String> log=new ArrayList<>();

    static void begin(MinecraftServer s) {server=s;}
    private static void check(boolean value,String msg) {
        if(!value) throw new AssertionError("SINGLAB "+msg);
    }
    private static void command(String cmd) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),cmd);
    }
    private static Creeper spawn(String variant,double z) {
        var l=server.overworld();
        var c=new Creeper(EntityType.CREEPER,l);
        c.moveTo(.5,floor,z+.5,180,0);
        l.addFreshEntity(c);
        server.getCommands().performPrefixedCommand(c.createCommandSourceStack().withPermission(2).withSuppressedOutput(),
            "function hc4:variant/"+variant);
        return c;
    }
    private static void preflight(ServerLevel l,ServerPlayer p) {
        var state=WorldEvents.get(server);
        var c=spawn("singularidad",5.01);
        double speed=c.getAttributeValue(Attributes.MOVEMENT_SPEED);
        TempestLab.episode(l);
        c.setTarget(p);
        Singularity.tick(c,l,0,100);
        check(!c.isIgnited() && c.getSwellDir()<=0,"trigger beyond 5");
        double boosted=c.getAttributeValue(Attributes.MOVEMENT_SPEED);
        check(Math.abs(boosted/speed-1.06)<.00001,"speed "+speed+" "+boosted);
        state.natural.cancel();
        c.setTarget(null);
        Singularity.tick(c,l,0,100);
        check(Math.abs(c.getAttributeValue(Attributes.MOVEMENT_SPEED)-speed)<1e-6,"speed persisted");
        c.setTarget(p);
        Singularity.tick(c,l,0,100);
        check(c.isIgnited() || c.getSwellDir()>0,"ordinary trigger");
        c.discard();
        TempestLab.episode(l);
        c=spawn("singularidad",5);
        c.setTarget(p);
        Singularity.tick(c,l,0,100);
        check(c.isIgnited() || c.getSwellDir()>0,"trigger at 5");
        c.discard();
        for(int elapsed:new int[]{0,49,99}) {
            var probe=spawn("singularidad",8);
            probe.ignite();
            Singularity.tick(probe,l,elapsed,100);
            int radius=elapsed==0?16:elapsed==49?24:32;
            Singularity.absorb(l,probe.position().add(radius+.01,0,0));
            check(!Singularity.charged(probe),"outside "+radius);
            Singularity.absorb(l,probe.position().add(radius,0,0));
            check(Singularity.charged(probe),"inside "+radius);
            probe.discard();
        }
        state.natural.cancel();
        System.out.println("SINGLAB threshold=5 speed="+speed+" boosted="+boosted+" restored, absorption 16/24/32 OK");
    }

    @SubscribeEvent public static void detonate(ExplosionEvent.Detonate e) {
        if(server==null || mob==null || e.getExplosion().getDirectSourceEntity()!=mob) return;
        int tick=(int)(server.overworld().getGameTime()-start);
        if(mob.getTags().contains("hc4_tempestad")) {
            blast=tick;
            power=e.getExplosion().radius();
            origin=mob.position();
        } else hits++;
        log.add("explosion,"+tick+","+e.getExplosion().radius());
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        if(server==null || event.getServer()!=server || IslandLab.age>=960) return;
        var l=server.overworld();
        var p=l.players().getFirst();
        var state=WorldEvents.get(server);
        p.resetLastActionTime();
        if(start==0) {
            command("time set 1453000");
            command("gamerule doDaylightCycle true");
            command("gamerule mobGriefing false");
            command("effect give @a minecraft:resistance infinite 4 true");
            command("attribute @p minecraft:generic.explosion_knockback_resistance base set 1");
            p.setGameMode(GameType.SURVIVAL);
            floor=l.getMinBuildHeight()+12;
            start=l.getGameTime()+105;
        }
        int now=(int)(l.getGameTime()-start);
        if(now==-85) preflight(l,p);
        if(now<0) return;
        if(now==0) {
            TempestLab.episode(l);
            mob=spawn("singularidad",18);
            mob.setTarget(p);
        }
        if(now<260 && ignition<0 && mob.isIgnited()) {
            ignition=now;
            log.add("ignition,"+now+","+mob.distanceTo(p));
            System.out.println("SINGLAB ignition tick="+now+" distance="+mob.distanceTo(p));
            check(mob.distanceTo(p)<=5.01,"early ignition");
        }
        if(ignition>0 && now==ignition+8) {
            // Back the camera out before gravity pulls it inside the mob.
            p.setGameMode(GameType.SPECTATOR);
            p.connection.teleport(.5,floor+1,-6.5,0,8);
        }
        if(now==260) {
            check(ignition>0 && hits==1,"pursuit did not detonate");
            p.setGameMode(GameType.SPECTATOR);
            p.connection.teleport(.5,floor+30,.5,0,90);
            TempestLab.episode(l);
        }
        if(now==280) {
            mob=spawn("singularidad",0);
            mob.ignite();
        }
        if(now==480) {
            check(hits==2,"second explosion");
            TempestLab.episode(l);
            mob=spawn("tempestad",0);
            mob.setNoAi(true);
            mob.ignite();
        }
        if(now==blast && blast>0) {
            check(state.lightning.pending().size()==3,"site count");
            for(var site:state.lightning.pending()) {
                double d=Math.sqrt(origin.subtract(site.center()).horizontalDistanceSqr());
                check(d-StormRules.ZONE_RADIUS>=2*power+2,"overlap "+d);
                System.out.println("SINGLAB bolt center="+d+" clear gap="+(d-StormRules.ZONE_RADIUS-2*power));
                log.add("bolt,"+(site.due()-start)+","+d);
            }
        }
        if(blast>0 && now<=blast+161) {
            int age=now-blast-1;
            int count=age<40?3:age<60?2:age<80?1:0;
            check(state.lightning.pending().size()==count,"pending "+age);
            int fields=age<140?1:0;
            for(int due:new int[]{40,60,80}) if(age>=due && age<due+StormRules.FIELD_TICKS) fields++;
            check(state.lightning.fieldCount()==fields,"fields "+age);
        }
        if(now==750) {
            check(blast>0 && state.lightning.fieldCount()==0,"expiration");
            state.natural.cancel();
        }
        IslandLab.age=now;
    }
    static void verify(Path dir) throws IOException {
        check(IslandLab.age>=959 && log.size()==7,"incomplete "+log);
        Files.write(dir.resolve("singularity.csv"),log);
        server=null;
    }
    static void camera(LocalPlayer p,float t) {
        float yaw=0,pitch=90;
        if(t<13) {
            var c=p.level().getNearestEntity(Creeper.class,net.minecraft.world.entity.ai.targeting.TargetingConditions.forNonCombat().ignoreInvisibilityTesting(),
                p,p.getX(),p.getY(),p.getZ(),p.getBoundingBox().inflate(36));
            pitch=6;
            if(c!=null) {
                double x=c.getX()-p.getX(),z=c.getZ()-p.getZ();
                yaw=(float)Math.toDegrees(Math.atan2(-x,z));
                pitch=(float)Math.toDegrees(Math.atan2(p.getEyeY()-c.getY(.54),Math.max(1,Math.hypot(x,z))));
            }
        }
        p.yRotO=yaw; p.setYRot(yaw);
        p.xRotO=pitch; p.setXRot(pitch);
    }
}
