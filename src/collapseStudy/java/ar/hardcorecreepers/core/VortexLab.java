package ar.hardcorecreepers.core;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

import net.minecraft.world.level.Explosion;
import static ar.hardcorecreepers.core.WorldEvent.*;

@EventBusSubscriber(modid="hc5core")
public final class VortexLab {
    static final int[] FRAMES={90,160,205,230,378,448,493,518,655,717,761,831,955,1017,1061,1131,1257,1336,1381,1406};
    static final String[] SHOTS={"h-giro","h-pulso","h-nucleo","h-final","c-giro","c-pulso","c-nucleo","c-final",
        "t-mecha","t-final","t-zonas","t-rayos","ct-mecha","ct-final","ct-zonas","ct-rayos",
        "duo-carga","duo-rayo","duo-nucleo","duo-final"};
    private static final int[] START={0,192,384,584,784};
    private static final WorldEvent[] EVENTS={HORIZON,COLLAPSE,STORM,COLLAPSE,COLLAPSE};
    private static int scene,checked,shocks;
    private static float lastBolt;
    private static double angle,previous;
    private static boolean charged;
    public static boolean recording() { return server!=null && IslandLab.age>=0; }
    public static double height() { return floor+30; }
    private static volatile MinecraftServer server;
    private static long start;
    private static int floor,hits;
    private static Creeper mob;
    private static final List<String> log=new ArrayList<>();

    static void begin(MinecraftServer s) {server=s;}
    private static void check(boolean value,String msg) {
        if(!value) throw new AssertionError("VORTEX "+msg);
    }
    private static void command(String cmd) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),cmd);
    }
    private static Creeper spawn(String variant,double x) {
        var l=server.overworld();
        var c=new Creeper(EntityType.CREEPER,l);
        c.moveTo(.5+x,floor,.5,180,0);
        l.addFreshEntity(c);
        server.getCommands().performPrefixedCommand(c.createCommandSourceStack().withPermission(2).withSuppressedOutput(),
            "function hc4:variant/"+variant);
        if(variant.equals("tempestad")) c.setNoAi(true);
        return c;
    }

    private static float expected(Creeper c) {
        return c==mob ? scene==0?7:scene==1?10.5f:24 : scene==2?11:12.5f;
    }

    @SubscribeEvent public static void damage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) {
        if(server==null || !(e.getEntity() instanceof ServerPlayer p)) return;
        if(e.getSource().is(net.minecraft.world.damagesource.DamageTypes.LIGHTNING_BOLT)) {
            lastBolt=e.getAmount();
            shocks++;
        }
        if(!e.getSource().is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION)
            || !(e.getSource().getEntity() instanceof Creeper c)) return;
        double impact=(1-p.distanceTo(c)/(2*expected(c)))*Explosion.getSeenPercent(c.position(),p);
        double ordinary=c==mob?7:10;
        double base=EVENTS[scene]==COLLAPSE?ordinary:expected(c);
        double want=(1+7*base*(impact*impact+impact))*(EVENTS[scene]==COLLAPSE?3:1);
        System.out.println("VORTEX scene="+scene+" raw="+e.getAmount()+" expected="+want);
        check(Math.abs(e.getAmount()-want)<.02,"damage");
        checked++;
    }

    private static void probes(ServerLevel l,ServerPlayer p) {
        TempestLab.episode(l);
        var c=spawn("tempestad",4);
        command("effect clear @p minecraft:resistance");
        command("effect give @p minecraft:resistance 4 0 true");
        float hp=p.getHealth();
        Bestiary.stormHit(p,c,false);
        check(lastBolt==18,"direct "+lastBolt);
        float loss=hp-p.getHealth();
        check(Math.abs(loss-14.4)<.01,"resistance "+loss);
        command("effect give @p minecraft:resistance infinite 4 true");
        p.setHealth(hp);
        p.invulnerableTime=0;
        c.discard();
        var state=WorldEvents.get(server);
        state.storm.skyHit(p,4,true);
        check(lastBolt==48,"delayed "+lastBolt);
        int before=shocks;
        var hit=new HashSet<ServerPlayer>();
        for(double dx:new double[]{3,0,.5}) {
            var a=new EternalStorm.Aftershock(p.position().add(dx,0,0),2.5,l.getGameTime()+76,80,true);
            EternalStorm.fade(l,a,hit);
            check(shocks==before+(dx==3?0:1),"overlap");
        }
        check(lastBolt==6,"ground "+lastBolt);
        EternalStorm.fade(l,new EternalStorm.Aftershock(p.position(),2.5,l.getGameTime()+76,80,false),null);
        check(lastBolt==2,"ordinary ground "+lastBolt);
        var probe=spawn("singularidad",12);
        probe.setSwellDir(1);
        Singularity.tick(probe,l,0,100);
        Singularity.absorb(l,probe.position().add(16.01,0,0));
        check(!Singularity.charged(probe),"outside");
        Singularity.absorb(l,probe.position().add(16,0,0));
        check(Singularity.charged(probe),"edge");
        probe.setSwellDir(-1);
        Singularity.tick(probe,l,1,100);
        check(!Singularity.charged(probe),"cancel");
        probe.setSwellDir(1);
        Singularity.tick(probe,l,49,100);
        Singularity.absorb(l,probe.position().add(24,0,0));
        check(Singularity.charged(probe),"charge after restart");
        state.natural.cancel();
        TempestLab.episode(l);
        check(!Singularity.charged(probe),"charge leaked to next episode");
        probe.discard();
        state.natural.cancel();
        System.out.println("VORTEX electric 18/48/6, resisted="+loss+", ordinary=2, overlap, boundary, cancellation OK");
    }

    @SubscribeEvent public static void blast(ExplosionEvent.Detonate e) {
        if(server==null || !(e.getExplosion().getDirectSourceEntity() instanceof Creeper c)) return;
        float power=e.getExplosion().radius();
        System.out.println("VORTEX blast scene="+scene+" power="+power+" charged="+Singularity.charged(c));
        check(Math.abs(power-expected(c))<.001 && Singularity.charged(c)==(scene==4 && c==mob),"blast");
        log.add("blast,"+scene+","+(server.overworld().getGameTime()-start)+","+power);
        hits++;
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
        if(now==-85) probes(l,p);
        if(now<0) return;
        if(scene<4 && now==START[scene+1]) scene++;
        int t=now-START[scene];
        if(t==0) {
            TempestLab.episode(l);
            var ep=state.data.getCompound("episode");
            ep.putString("type",EVENTS[scene].id());
            ep.putInt("peak",18);
            ep.putInt("lastWave",24);
            p.connection.teleport(.5,floor,8.5,180,0);
            p.setDeltaMovement(Vec3.ZERO);
            p.hurtMarked=true;
            angle=0;
            previous=Math.PI/2;
            mob=null;
        }
        if(t==8) {
            check(state.natural.combat()==EVENTS[scene],"wrong event");
            if(scene==2 || scene==3) spawn("tempestad",0).ignite();
            else {
                mob=spawn("singularidad",0);
                mob.ignite();
            }
        }
        if(scene==4 && t==38) spawn("tempestad",16).ignite();
        if(mob!=null && t>=10 && t<=108) {
            double x=p.getX()-.5,z=p.getZ()-.5,r=Math.hypot(x,z);
            double a=Math.atan2(z,x);
            if(r>1) angle+=Math.IEEEremainder(a-previous,Math.TAU);
            previous=a;
            log.add("path,"+scene+","+t+","+x+","+z);
            if(scene==4 && !charged && Singularity.charged(mob)) {
                charged=true;
                log.add("charged,4,"+t);
            }
            if(t==108) {
                System.out.println("VORTEX scene="+scene+" degrees="+Math.toDegrees(angle)+" radius="+r);
                check(angle>Math.PI/2 && r<7,"spiral");
            }
        }
        IslandLab.age=now;
    }

    static void verify(Path dir) throws IOException {
        Files.write(dir.resolve("vortex.csv"),log);
        check(hits==6 && checked==6 && charged,"hits "+hits+"/"+checked+" charged "+charged);
        server=null;
    }
}
