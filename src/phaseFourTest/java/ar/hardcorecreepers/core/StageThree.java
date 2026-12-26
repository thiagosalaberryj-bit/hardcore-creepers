package ar.hardcorecreepers.core;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import static ar.hardcorecreepers.core.WorldEvent.*;

/** Disposable integrated server. Sprint runs every game tick, including AI, saves and scheduled blocks. */
@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class StageThree {
    private static final List<WorldEvent> events = List.of(SAND,FOREST,MIST,VISITORS,DEPTHS,STORM,HORIZON);
    private static volatile MinecraftServer running;
    private static volatile boolean reopen, done;
    private static int index, age, errors, phases, pulses, waves, lastWave, joined, high;
    private static BlockPos anchor;
    private static boolean hunted;

    static void client(Minecraft mc, MinecraftServer s) {
        if (done) { mc.stop(); return; }
        if (reopen) {
            reopen=false;
            String world=s.getWorldPath(LevelResource.ROOT).normalize().getFileName().toString();
            mc.level.disconnect();
            mc.disconnect();
            mc.setScreen(new net.minecraft.client.gui.screens.TitleScreen());
            mc.createWorldOpenFlows().openWorld(world,mc::stop);
            return;
        }
        if (running==null) s.execute(()-> {
            if (running!=null || done || reopen) return;
            running=s;
            if (index==0) new ForestGrove(s.overworld()).plant();
            s.tickRateManager().requestGameToSprint(52000);
        });
    }

    @SubscribeEvent public static void spawn(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) {
        if (running!=null && e.getLevel()==running.overworld() && index<events.size()
                && e.getEntity() instanceof Creeper c && c.getPersistentData().contains("hc5core:"+events.get(index).id())) joined++;
    }

    private static void check(boolean pass,String what) {
        if (!pass) { errors++; System.out.println("STAGE3 FAILED "+what); }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void tick(ServerTickEvent.Pre e) {
        var s=e.getServer();
        if (running!=s || s.overworld().players().isEmpty()) return;
        var p=s.overworld().players().getFirst();
        if (age==0 && s.getTickCount()%20!=0) return;
        p.resetLastActionTime();
        if (index<events.size()) encounter(s,p,events.get(index));
        else if (!hunted) hunt(s,p);
        else if (!fieldChecked) field(s,p);
        else recovery(s,p);
    }

    private static void begin(MinecraftServer s,ServerPlayer p,WorldEvent type) {
        EventLab.enter(s,type);
        SandLab.command(s,"effect give @a minecraft:resistance infinite 4 true");
        var level=s.overworld();
        if (type.global()) level.setDayTime(60L*24000+(type==HORIZON ? 12000 : 0));
        var state=WorldEvents.get(s);
        anchor=p.blockPosition();
        var center=type==VISITORS ? Refuge.bed(level) : anchor;
        var host=new EventCalendar.Visitor(p.getUUID(),anchor.getX(),anchor.getY(),anchor.getZ(),type,
            center.getX(),center.getY(),center.getZ());
        var history=state.natural.player(p.getUUID());
        if (type==VISITORS) history.putInt("home",600);
        if (type==DEPTHS) history.putInt("cave",300);
        var window=new EventCalendar.Window(Progression.day(s.getScoreboard()),level.getDayTime(),type.global(),false,EnumSet.of(type));
        WorldEvents.send(s,state.natural.begin(type,host,window,List.of(host)),false);
        state.setDirty();
        check(state.natural.blocksSleep(p.getBlockX(),p.getBlockY(),p.getBlockZ())==type.legendary(),type+" warning sleep");
    }

    private static void encounter(MinecraftServer s,ServerPlayer p,WorldEvent type) {
        var state=WorldEvents.get(s);
        var clock=state.natural;
        if (age==0) {
            phases=pulses=waves=lastWave=joined=high=0;
            begin(s,p,type);
            SandLab.command(s,"gamerule doMobSpawning true");
        }
        if (age%20==0) {
            var ep=state.data.getCompound("episode");
            if (clock.current()!=type || age>12100) {
                int wins=clock.player(p.getUUID()).getCompound("wins").getInt(type.id());
                System.out.println("STAGE3 "+type+" seconds="+age/20+" wins="+wins+" phases="+phases
                    +" pulses="+pulses+" waves="+waves+" tagged="+joined+" peakNearby="+high);
                check(age/20==(type==HORIZON ? 600 : type==STORM ? 599 : 195),type+" duration");
                check(clock.current()==null && wins==1 && !clock.blocksSleep(p.getBlockX(),p.getBlockY(),p.getBlockZ()),type+" finish");
                if (type==STORM) check(phases==31,"storm phases");
                if (type==HORIZON) {
                    check(phases==15 && pulses==12 && waves==3,"horizon timeline");
                    check(peakWells>=2 && state.horizon.activeWells().isEmpty(),"overlap and cleanup");
                    // Let the chunk worker and the client catch up before changing arenas.
                    s.tickRateManager().stopSprinting();
                }
                if (!type.global()) check(joined>0,type+" reinforcements");
                index++;
                age=0;
                return;
            }
            if (type==HORIZON) {
                int phase=clock.horizonPhase(), length=clock.horizonPhaseLength();
                peakWells=Math.max(peakWells,state.horizon.activeWells().size());
                phases|=1<<(phase-1);
                if (HorizonTimeline.pulse(phase,length,length-clock.horizonPhaseRemaining())!=0) pulses++;
                if (ep.getInt("wave")!=lastWave) { lastWave=ep.getInt("wave"); waves++; }
            } else if (clock.stormPhase()>0) phases|=1<<(clock.stormPhase()-1);
            high=Math.max(high,s.overworld().getEntitiesOfClass(Creeper.class,p.getBoundingBox().inflate(64),Entity::isAlive).size());
            if (!p.blockPosition().closerThan(anchor,6)) p.connection.teleport(anchor.getX()+.5,anchor.getY(),anchor.getZ()+.5,0,0);
        }
        age++;
    }

    // Three paired runs on the same straight path. Do not preassign the Hunter's target.
    private static Creeper hunter;
    private static int contact;
    private static double peakRange;

    private static void hunt(MinecraftServer s,ServerPlayer p) {
        var level=s.overworld();
        var state=WorldEvents.get(s);
        if (age==0) {
            begin(s,p,MIST);
            state.data.getCompound("episode").putInt("elapsed",0);
            SandLab.command(s,"attribute @p minecraft:generic.max_health base set 200");
            for (int z=-1;z<=20;z++) level.setBlockAndUpdate(anchor.offset(0,-1,z),Blocks.STONE.defaultBlockState());
        }
        if (++age<=60) return;
        if (age==61) {
            level.getChunkAt(anchor.offset(0,0,110));
            SandLab.command(s,"fillbiome -176 -64 108 -173 -56 111 minecraft:mangrove_swamp");
            s.tickRateManager().requestGameToSprint(960);
        }
        int run=(age-61)/160, t=(age-61)%160;
        boolean scent=run%2==1;
        if (t==0) {
            p.connection.teleport(anchor.getX()+.5,anchor.getY(),.5,0,0);
            p.setHealth(p.getMaxHealth());
            p.removeEffect(net.minecraft.world.effect.MobEffects.WITHER);
            contact=-1;
            peakRange=0;
        }
        if (t==15) {
            hunter=EventLab.example(s,"cazador",0,0,18);
            if (hunter==null) throw new AssertionError("Hunter spawn");
            hunter.setTarget(null);
            check(!p.hasEffect(CorruptorGas.SCENT),"clean trail");
            if (scent) {
                p.removeEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE);
                var cloud=new net.minecraft.world.entity.AreaEffectCloud(level,p.getX(),p.getY(),p.getZ());
                cloud.addTag("hc4_cloud");
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(CorruptorGas.SCENT,200),cloud);
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WITHER,45),cloud);
                p.hurt(level.damageSources().wither(),1);
                SandLab.command(s,"effect give @p minecraft:resistance infinite 4 true");
            }
            check(CorruptorGas.prey(hunter,p)==scent,"contamination "+run);
            // Outside the ordinary 100-block scent radius but inside the enhanced 128.
            check(tracksAtDistance(s)==scent,"long-range scent "+run);
        }
        if (t>=15 && t<125 && contact<0) {
            peakRange=Math.max(peakRange,hunter.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE));
            if (hunter.distanceToSqr(p)<=64) {
                contact=t-15;
                hunter.discard();
            }
        }
        if (t==125) {
            System.out.println("STAGE3 pursuit="+run+" scent="+scent+" ticksTo8m="+contact+" range="+peakRange);
            check(contact>=0,"hunter reach "+run);
            hunter.discard();
            if (scent) p.connection.teleport(anchor.getX()+5.5,anchor.getY()-.6,.5,0,0);
        }
        if (t==145 && scent) {
            check(p.isInWater() && !p.hasEffect(CorruptorGas.SCENT) && !CorruptorGas.prey(hunter,p),"water "+run);
            check(!tracksAtDistance(s),"long-range scent after water "+run);
        }
        if (age==1020) {
            SandLab.command(s,"attribute @p minecraft:generic.max_health base set 20");
            WorldEvents.send(s,state.natural.cancel(),false);
            state.stopLocal(s);
            age=0;
            hunted=true;
        }
    }

    private static boolean tracksAtDistance(MinecraftServer s) {
        var probe=EventLab.example(s,"cazador",0,0,110);
        if (probe==null) throw new AssertionError("Missing long-range Hunter");
        try {
            probe.setTarget(null);
            var goal=probe.targetSelector.getAvailableGoals().stream().map(g->g.getGoal())
                .filter(ScentTargetGoal.class::isInstance).findFirst().orElseThrow();
            return goal.canUse();
        } finally { probe.discard(); }
    }

    // Audio is checked in normal-time clients. Sprinting can exhaust the sound pool.
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void sound(net.neoforged.neoforge.client.event.sound.PlaySoundEvent e) {
        if (running!=null) e.setSound(null);
    }

    private static boolean fieldChecked;
    private static Creeper caster;
    private static float shieldHit;
    private static ItemEntity covered, outside;
    private static int peakWells;

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void hit(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) {
        if (e.getEntity()==caster) shieldHit=e.getAmount();
    }

    private static ItemEntity probe(ServerPlayer p,int dz) {
        var item=new ItemEntity(p.serverLevel(),p.getX(),p.getY(),p.getZ()+dz,
            new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD));
        item.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        item.setNeverPickUp();
        p.serverLevel().addFreshEntity(item);
        return item;
    }

    private static void field(MinecraftServer s,ServerPlayer p) {
        var level=s.overworld();
        var state=WorldEvents.get(s);
        if (age==0) {
            begin(s,p,HORIZON);
            state.data.getCompound("episode").putInt("elapsed",75);
            // A flank well is placed at a random bearing. Use the open plain beyond
            // the gallery so the walls cannot legitimately interrupt the cast.
            p.connection.teleport(anchor.getX()+.5,anchor.getY(),-49.5,0,0);
        }
        if (age==60) {
            caster=EventLab.example(s,"singularidad",0,0,-32);
            if (caster==null) throw new AssertionError("No caster");
            caster.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0);
        }
        if (age==80) {
            state.horizon.step(level,state.natural,2,90,180);
            state.horizon.wells.open(level,2);
            check(state.horizon.wells.channeling(caster),"void step start");
            caster.hurt(level.damageSources().playerAttack(p),2f);
            check(!state.horizon.wells.channeling(caster),"void step interrupted");
            check(Math.abs(shieldHit-1.1f)<.001f,"orbital shield "+shieldHit);
            caster.discard();
            state.horizon.wells.clear();
            p.connection.teleport(anchor.getX()+.5,anchor.getY(),.5,0,0);
        }
        if (age==100) {
            covered=probe(p,-9);
            outside=probe(p,5);
            state.horizon.step(level,state.natural,1,60,120);
        }
        if (age==120) {
            double diff=outside.getY()-covered.getY();
            System.out.println("STAGE3 shield="+shieldHit+" roofDelta="+diff+" peakWells="+peakWells);
            check(covered.isAlive() && outside.isAlive() && diff>1 && Math.abs(covered.getY()-anchor.getY())<.1,"roof");
            covered.discard();
            outside.discard();
        }
        if (++age==200) {
            WorldEvents.send(s,state.natural.cancel(),false);
            state.stopLocal(s);
            age=0;
            fieldChecked=true;
            s.tickRateManager().requestGameToSprint(600);
        }
    }

    private static final List<String> cases=List.of("cancel","discard","unload","restart");
    private static final List<net.minecraft.world.level.block.Block> materials=List.of(Blocks.STONE,Blocks.GRAVEL,Blocks.ANDESITE);
    private static BlockPos site(int i) { return anchor.offset(11+i*3,-1,1); }
    private static boolean unloaded;

    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.ChunkEvent.Unload e) {
        if (running!=null && e.getLevel()==running.overworld() && index==events.size()+2
                && e.getChunk().getPos().equals(new net.minecraft.world.level.ChunkPos(site(0)))) unloaded=true;
    }

    private static void recovery(MinecraftServer s,ServerPlayer p) {
        var level=s.overworld();
        var state=WorldEvents.get(s);
        var clock=state.natural;
        String scenario=cases.get(index-events.size());
        if (age==0) {
            begin(s,p,HORIZON);
            // Reproduce the hold at 4:15 without waiting another night per interruption.
            state.data.getCompound("episode").putInt("elapsed",135);
            int hold=HorizonTimeline.hold(2,clock.horizonPhaseLength(),135);
            check(hold==160,"hold");
            for (int i=0;i<materials.size();i++) {
                var pos=site(i);
                level.setBlockAndUpdate(pos,materials.get(i).defaultBlockState());
                check(RisingBlock.raise(level,pos,2,clock.serial(),hold),"raise "+pos);
            }
        }
        if (++age==35) {
            for (int i=0;i<materials.size();i++) {
                var area=new AABB(site(i)).expandTowards(0,10,0);
                var rocks=level.getEntitiesOfClass(RisingBlock.class,area);
                check(rocks.size()==1 && rocks.getFirst().getY()>site(i).getY()+2,"in air "+site(i));
                if (scenario.equals("discard")) rocks.forEach(Entity::discard);
            }
            switch (scenario) {
                case "cancel" -> {
                    WorldEvents.send(s,clock.cancel(),false);
                    state.stopLocal(s);
                    check(!clock.blocksSleep(p.getBlockX(),p.getBlockY(),p.getBlockZ()),"sleep after cancel");
                }
                case "unload" -> p.connection.teleport(anchor.getX()+768.5,anchor.getY(),.5,0,0);
                case "restart" -> {
                    state.setDirty();
                    s.tickRateManager().stopSprinting();
                    reopen=true;
                    running=null;
                }
            }
        }
        if (age==480 && scenario.equals("unload")) {
            check(unloaded,"no chunk unload");
            p.connection.teleport(anchor.getX()+.5,anchor.getY(),.5,0,0);
        }
        if (age<(scenario.equals("unload") ? 800 : 300)) return;
        for (int i=0;i<materials.size();i++) {
            var pos=site(i);
            var area=new AABB(pos).expandTowards(0,10,0);
            check(level.getBlockState(pos)==materials.get(i).defaultBlockState()
                && level.getEntitiesOfClass(RisingBlock.class,area).isEmpty()
                && level.getEntitiesOfClass(ItemEntity.class,area.inflate(.5)).isEmpty()
                && BlockPos.betweenClosedStream(pos.above(),pos.above(10)).allMatch(level::isEmptyBlock),scenario+" "+pos);
            System.out.println("STAGE3 "+scenario+" "+pos+" "+level.getBlockState(pos));
        }
        if (clock.current()!=null) WorldEvents.send(s,clock.cancel(),false);
        state.stopLocal(s);
        age=0;
        if (++index==events.size()+cases.size()) {
            s.tickRateManager().stopSprinting();
            System.out.println("STAGE3 errors="+errors);
            try { java.nio.file.Files.writeString(java.nio.file.Path.of("stageThree-goals.result"),Integer.toString(errors)); }
            catch (java.io.IOException ex) { throw new java.io.UncheckedIOException(ex); }
            done=true;
            running=null;
        }
    }
}
