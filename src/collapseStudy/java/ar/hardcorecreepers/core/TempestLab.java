package ar.hardcorecreepers.core;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

@EventBusSubscriber(modid="hc5core")
final class TempestLab {
    static final int PULSE=430;
    static final int[] FRAMES={188,201,220,263,320,350,367,405,428,458,488,523,598,624,680,748,849,901,1023,1150,1367,1410};
    static final String[] SHOTS={"inicio","salto","frente","flanco","avance","mecha","explosion","zonas","rayo1",
        "rayo2","rayo3","campo","final","suelo","subida","isla","salto-isla","arriba","panorama","espera","caida","vuelta"};
    private static volatile MinecraftServer server;
    private static volatile int blast=-1;
    private static boolean advanced;
    private static long start;
    private static Creeper c;
    private static int floor;
    private static List<PulseIsland> islands=List.of();
    private static final List<String> log=new ArrayList<>();
    private static boolean jumped;
    private static double high,low,leap;
    private static int grounded;
    private static int shocks;

    @SubscribeEvent public static void hurt(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) {
        if(server!=null && e.getEntity() instanceof ServerPlayer && e.getSource().is(net.minecraft.world.damagesource.DamageTypes.LIGHTNING_BOLT))
            shocks++;
    }

    private static void checkFields(ServerLevel l,ServerPlayer p) {
        var hit=new HashSet<ServerPlayer>();
        long end=l.getGameTime()+StormRules.FIELD_TICKS-StormRules.PULSE;
        int before=shocks;
        for(double x:new double[]{3.0,0,.5}) {
            var patch=new EternalStorm.Aftershock(p.position().add(x,0,0),StormRules.ZONE_RADIUS,end,StormRules.FIELD_TICKS,true);
            EternalStorm.fade(l,patch,hit);
            check(shocks-before==(x==3.0?0:1),"field overlap at "+x+" shocks="+(shocks-before));
        }
        System.out.println("TEMPEST residual outside and overlap OK");
    }

    static void begin(MinecraftServer s) { server=s; }
    private static void check(boolean pass,String why) {
        if(!pass) throw new AssertionError("TEMPEST "+why);
    }

    static void episode(ServerLevel l) {
        var data=WorldEvents.get(l.getServer()).data;
        var ep=new CompoundTag();
        ep.putLong("clock",l.getDayTime());
        ep.putString("type","collapse");
        ep.putInt("duration",28);
        ep.putBoolean("globalCombat",true);
        ep.putBoolean("manualEncounter",true);
        data.putLong("serial",data.getLong("serial")+1);
        data.put("episode",ep);
    }
    private static void command(String line) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),line);
    }
    private static void shift(ServerLevel l,ServerPlayer player,int number,double expected) {
        c.setTarget(player);
        c.setOnGround(true);
        c.removeEffect(MobEffects.INVISIBILITY);
        var old=c.position();
        var forward=player.position().subtract(old).multiply(1,0,1).normalize();
        StormBlink.tryShift(l,c,number,1);
        var change=c.position().subtract(old);
        System.out.println("TEMPEST attempt="+number+" delta="+change+" forward="+change.dot(forward)+" active="+GlobalCombat.collapse(c));
        check(Math.abs(change.length()-expected)<.001,"distance "+change.length());
        if(expected==5) check(Math.abs(change.dot(forward))<.001,"lateral");
        else check(Math.abs(change.dot(forward)-expected)<.001,"forward");
        c.setTarget(null);

    }

    @SubscribeEvent public static void detonate(ExplosionEvent.Detonate e) {
        if(server!=null && c!=null && e.getExplosion().getDirectSourceEntity()==c) {
            blast=(int)(server.overworld().getGameTime()-start);
            System.out.println("TEMPEST explosion tick="+blast+" power="+e.getExplosion().radius());
        }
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
            command("attribute @p minecraft:generic.explosion_knockback_resistance base set 1");
            command("effect give @a minecraft:resistance infinite 4 true");
            p.setGameMode(GameType.SURVIVAL);
            floor=l.getMinBuildHeight()+12;
            start=l.getGameTime()+50;
            c=new Creeper(EntityType.CREEPER,l);
            c.moveTo(.5,floor,21.5,180,0);
            l.addFreshEntity(c);
            server.getCommands().performPrefixedCommand(c.createCommandSourceStack().withPermission(2).withSuppressedOutput(),
                "function hc4:variant/tempestad");
            c.setNoAi(true);
            shift(l,p,1,5);
            c.teleportTo(.5,floor,21.5);
            episode(l);
            var test=new BlockPos(0,floor-1,18);
            var old=l.getBlockState(test);
            l.setBlockAndUpdate(test,Blocks.MAGMA_BLOCK.defaultBlockState());
            shift(l,p,1,2);
            l.setBlockAndUpdate(test,old);
            c.teleportTo(.5,floor,21.5);
            c.removeEffect(MobEffects.INVISIBILITY);
            shift(l,p,1,3);
            shift(l,p,2,5);
            shift(l,p,3,3);
            c.teleportTo(.5,floor,25.5);
            c.removeEffect(MobEffects.INVISIBILITY);
            CollapseLightning.afterBlast(l,c.position(),4);
            check(state.lightning.pending().size()==3,"preflight zones");
            var roof=BlockPos.containing(state.lightning.pending().getFirst().center()).above(3);
            l.setBlockAndUpdate(roof,Blocks.STONE.defaultBlockState());
            state.lightning.tick(l,state.natural);
            check(state.lightning.pending().size()==2,"roof "+state.lightning.pending());
            l.setBlockAndUpdate(roof,Blocks.AIR.defaultBlockState());
            state.natural.cancel();
            state.lightning.tick(l,state.natural);
            check(state.lightning.pending().isEmpty() && state.lightning.fieldCount()==0,"cancel");
            System.out.println("TEMPEST preflight OK");
        }
        int now=(int)(l.getGameTime()-start);
        if(now<0) return;
        if(now==0) episode(l);
        if(now==20) checkFields(l,p);
        if(now==126) {
            c.setNoAi(false);
            c.setTarget(p);
        }
        if(now>126 && now<160 && c.isInvisible()) advanced=true;
        if(now==160) {
            System.out.println("TEMPEST live pursuit "+c.position()+" blink="+advanced);
            check(advanced && c.getZ()<22.5,"natural pursuit");
            c.ignite();
        }
        if(now==266) check(blast>0,"no explosion");
        if(blast>0 && now<=blast+161) {
            // Core processes the previous world time in ServerTickEvent.Pre.
            int age=now-blast-1;
            int count=age<40?3:age<60?2:age<80?1:0;
            check(state.lightning.pending().size()==count,"sites at "+age+" expected "+count);
            int fields=age<140 ? 1 : 0;
            for(int due:new int[]{40,60,80}) if(age>=due && age<due+StormRules.FIELD_TICKS) fields++;
            check(state.lightning.fieldCount()==fields,"fields at "+age+" expected "+fields);
            if(age==-1) {
                log.add("blast,"+blast);
                for(var site:state.lightning.pending()) log.add("bolt,"+(site.due()-start)+","+site.center().x);
            }
            if(age==160) System.out.println("TEMPEST 3 sites and 4 fields expired OK");
        }
        if(now==406) {
            state.natural.cancel();
            p.connection.teleport(8.5,floor+1,12.5,28,16);
        }
        if(now==PULSE) {
            islands=PulseIsland.launch(l,IslandLab.centres(l),RandomSource.create(5172),()->true);
            check(islands.size()==6,"islands="+islands.size());
            low=p.getY();
            high=low;
            log.add("lift,"+now);
        }
        if(now>PULSE && now<960) {
            for(var island:islands) if(now==PULSE+island.duration()) {
                check(island.landed,"touchdown");
                log.add("impact,"+now+","+island.pitch);
            }
            double dy=p.getY()-low;
            high=Math.max(high,p.getY());
            if(now>PULSE+50 && now<PULSE+370) {
                if(Math.abs(dy-islands.getFirst().offset(now-PULSE))<.35) grounded++;
                leap=Math.max(leap,dy-islands.getFirst().offset(now-PULSE));
            }
            if(now%60==0) System.out.println("TEMPEST rider "+now+" y="+dy+" expected="+islands.getFirst().offset(now-PULSE));
            if(now==959) {
                System.out.println("TEMPEST high="+(high-low)+" grounded="+grounded+" leap="+leap+" final="+dy);
                check(islands.stream().allMatch(PulseIsland::isRemoved),"carrier survived landing");
                check(grounded>285 && leap>.7 && Math.abs(dy)<.1,"ride");
            }
        }
        IslandLab.age=now;
    }

    static void verify(Path dir) throws IOException {
        check(IslandLab.age>=959 && log.size()==11,"incomplete "+log);
        Files.write(dir.resolve("tempest.csv"),log);
        server=null;
    }

    static void camera(LocalPlayer p,float t) {
        if(t>28 && !jumped && p.onGround()) {
            jumped=true;
            p.jumpFromGround();
        }
        float yaw=0;
        float pitch=12+11*CollapseSky.ramp(t,6,9)+10*CollapseSky.ramp(t,10,13);
        if(t>=20.3f) {
            yaw=28+35*CollapseSky.ramp(t,25,30)-58*CollapseSky.ramp(t,31,36);
            pitch=29+27*CollapseSky.ramp(t,21,24)-52*CollapseSky.ramp(t,24,27)
                +28*CollapseSky.ramp(t,27,29)-45*CollapseSky.ramp(t,29,34)+61*CollapseSky.ramp(t,38,43);
        }
        p.yRotO=yaw; p.setYRot(yaw);
        p.xRotO=pitch; p.setXRot(pitch);
    }
}
