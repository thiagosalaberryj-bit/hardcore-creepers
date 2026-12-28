package ar.hardcorecreepers.core;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Test-only world. The real calendar chooses the encounter and drives the renderer. */
@EventBusSubscriber(modid="hc5core")
public final class DuskLab {
    static final int[] NIGHT_FRAMES={87,119,127,159,215,305,378,391,454,680,1800,4500,9000,13500,17730,17840,17970,18090};
    static final String[] NIGHT_SHOTS={"tormenta","antes","fisura","rama","grieta","desgarro","ruptura","espacio","nucleo","disco","minuto1","segundo","mitad","ultimo","cierre","colapso","amanecer","fin"};
    static final int[] FRAMES={85,160,263,355,462,513,590,636,726,850,882,1000,1098,1150,1183,1270,1350,1424};
    static final String[] SHOTS={"tormenta","fisura","espacio","nucleo","surgimiento","rayo","trayecto","llegada","pulso",
        "azul","estallido","carga","electrico","disco","descarga","cierre","calma","fin"};
    private static volatile MinecraftServer server;
    private static int floor,waiting,hits;
    private static long start;
    private static boolean wells,bolt,channel,travel,charged,finished;
    private static Creeper mob;
    private static volatile Vec3 center;
    private static net.minecraft.world.entity.item.ItemEntity near,far;
    private static Vec3 well;
    private static net.minecraft.world.entity.animal.Cow passenger;
    private static double baseY;
    private static net.minecraft.world.entity.item.ItemEntity probe(net.minecraft.server.level.ServerLevel level,double distance) {
        var e=new net.minecraft.world.entity.item.ItemEntity(level,well.x+distance,well.y+.85,well.z,
            new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.FLINT));
        e.setNoGravity(true);
        e.setDeltaMovement(Vec3.ZERO);
        e.setNeverPickUp();
        level.addFreshEntity(e);
        return e;
    }
    static void begin(MinecraftServer s) { server=s; }
    public static boolean recording() { return server!=null && IslandLab.age>=0; }
    private static void check(boolean ok,String why) {
        if(!ok) throw new AssertionError("DUSK "+why);
    }
    private static void command(String cmd) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),cmd);
    }
    public static Vec3 camera() {
        int t=IslandLab.age;
        if(CollapseStudy.PULSES) return new Vec3(.5,floor+3+9*overview(t),-12-15*overview(t));
        if(CollapseStudy.NIGHT || t<315 || t>=827) return new Vec3(.5,floor+3,-12);
        if(t<435) return new Vec3(11.5,floor+13,-17);
        return center.add(0,5,-20);
    }
    private static float overview(int t) {
        return CollapseSky.ramp(t,510,675)-CollapseSky.ramp(t,1050,1160)
            +CollapseSky.ramp(t,1180,1300)-CollapseSky.ramp(t,1440,1570);
    }
    public static float pitch() {
        if(CollapseStudy.PULSES) return -24+28*overview(IslandLab.age);
        int t=IslandLab.age;
        return CollapseStudy.NIGHT || t<315 || t>=827 ? -24 : t<435 ? 32 : 8;
    }
    private static Creeper witness;
    private static Creeper spawn(String variant,Vec3 pos) {
        var level=server.overworld();
        var c=new Creeper(EntityType.CREEPER,level);
        c.moveTo(pos.x,pos.y,pos.z,180,0);
        level.addFreshEntity(c);
        server.getCommands().performPrefixedCommand(c.createCommandSourceStack().withPermission(2).withSuppressedOutput(),
            "function hc4:variant/"+variant);
        c.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
        return c;
    }
    @SubscribeEvent public static void blast(ExplosionEvent.Detonate e) {
        if(server==null || mob==null || e.getExplosion().getDirectSourceEntity()!=mob) return;
        var power=e.getExplosion().radius();
        System.out.println("DUSK explosion t="+IslandLab.age+" power="+power+" charged="+Singularity.charged(mob));
        check(power==(hits==0?10.5f:24f) && Singularity.charged(mob)==(hits==1),"blast");
        hits++;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e) {
        if(server==null || e.getServer()!=server || IslandLab.age>=(CollapseStudy.PULSES?1880:CollapseStudy.NIGHT?12080:960)) return;
        var l=server.overworld();
        var p=l.players().getFirst();
        p.resetLastActionTime();
        var state=WorldEvents.get(server);
        var clock=state.natural;
        var history=clock.player(p.getUUID());
        if(waiting++==0) {
            floor=l.getMinBuildHeight()+12;
            if(CollapseStudy.PULSES) {
                // Dense plants must not suppress an entire pulse.
                for(int x=-24;x<=24;x++) for(int z=-24;z<=24;z++) {
                    var pos=new net.minecraft.core.BlockPos(x,floor,z);
                    if((x*17+z*13)%3==0 && l.isEmptyBlock(pos) && l.getBlockState(pos.below()).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK))
                        l.setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.SHORT_GRASS.defaultBlockState());
                }
            }
            command("effect give @a minecraft:resistance infinite 4 true");
            command("attribute @p minecraft:generic.explosion_knockback_resistance base set 1");
            command("gamerule mobGriefing false");
            command("time set 1188000");
            command("gamerule doDaylightCycle true");
            Core.write(server.getScoreboard(),"#progress_ticks",49*24000+12000);
            Core.write(server.getScoreboard(),"#calendar_day",50);
            var wins=EventCalendar.section(history,"wins");
            wins.putInt("storm",1);
            wins.putInt("horizon",1);
            state.data.putInt("due",50);
            p.setGameMode(GameType.SURVIVAL);
            p.connection.teleport(.5,floor,.5,0,0);
        }
        if(start==0) {
            check(waiting<90,"calendar "+state.data+" day "+Core.read(server.getScoreboard(),"#calendar_day",0));
            if(!clock.collapseLive()) return;
            start=l.getGameTime();
            check(clock.records() && clock.blocksSleep(0,0,0) && clock.elapsed()==(CollapseStudy.NIGHT || CollapseStudy.PULSES?-30:-15) && (CollapseStudy.PULSES ? clock.remaining()==90 : CollapseStudy.NIGHT ? clock.remaining()>=599 && clock.remaining()<=600 : clock.remaining()==46),"warning");
            System.out.println("DUSK natural selection with personal wins OK");
        }
        int t=(int)(l.getGameTime()-start);
        if(CollapseStudy.PULSES) {
            IslandLab.age=t;
            if(t==585) {
                passenger=EntityType.COW.create(l);
                passenger.setNoAi(true);
                passenger.setInvulnerable(true);
                passenger.setPos(p.getX()+2,p.getY(),p.getZ());
                check(l.addFreshEntity(passenger),"spawn passenger");
            }
            if(t==599) {
                baseY=p.getY();
                System.out.println("DUSK passenger alive="+passenger.isAlive()+" eligible="+HorizonField.eligible(passenger)
                    +" sky="+l.canSeeSky(passenger.blockPosition())+" at="+passenger.position()+" player="+p.position());
            }
            if(t==635 || t==663) {
                System.out.println("DUSK lift t="+t+" player="+(p.getY()-baseY)+" mob="+(passenger.getY()-baseY));
                check(p.getY()-baseY>3.35 && passenger.getY()-baseY>3.35,"suspension");
                if(t==663) passenger.discard();
            }
            if(t==725) {
                well=state.horizon.activeWells().getFirst();
                near=probe(l,4.75);
                far=probe(l,-5.1);
            }
            if(t==731) {
                double pulled=well.x+4.75-near.getX();
                System.out.println("DUSK well at 4.75 moved="+pulled+" outside="+(far.getX()-well.x));
                check(pulled>.1 && Math.abs(far.getX()-well.x+5.1)<.01,"maximum well range");
                near.discard(); far.discard();
            }
            if(t==560 || t==690 || t==1130 || t==1280 || t==1780 || t==1850) {
                var group=l.getEntitiesOfClass(PulseIsland.class,p.getBoundingBox().inflate(100));
                System.out.println("DUSK pulse t="+t+" count="+group.size()+" real="+group.stream().filter(i->i.owns(i.originals().keySet().iterator().next())).count()+" clock="+clock.remaining());
                check(t==690 || t==1280 ? group.size()>10 : group.isEmpty(),"pulse at "+t);
                if(t==1850) finished=clock.current()==null && !clock.blocksSleep(0,0,0) && state.horizon.activeWells().isEmpty() && state.lightning.fieldCount()==0;
            }
            return;
        }
        if(CollapseStudy.NIGHT) {
            if(t%20==0) {
                check(p.isAlive(),"player died at "+t);
                if(t<11980) check(clock.collapseLive() && clock.elapsed()+clock.warning()==t/20 &&
                    clock.blocksSleep(0,0,0),"clock at "+t+" elapsed "+clock.elapsed());
                if(t%600==0)System.out.println("DUSK time="+t/20+" remaining="+clock.remaining()+" day="+l.getDayTime());
                if(t==12060) {
                    finished=clock.current()==null && !clock.blocksSleep(0,0,0)
                        && history.getCompound("wins").getInt("collapse")==1 && EventGoal.COLLAPSE_WIN.day(history)>0
                        && state.horizon.activeWells().isEmpty() && state.lightning.fieldCount()==0;
                    System.out.println("DUSK dawn="+finished+" wins="+history.getCompound("wins").getInt("collapse")+
                        " wells="+state.horizon.activeWells().size()+" fields="+state.lightning.fieldCount());
                }
            }
            IslandLab.age=t;
            return;
        }
        if(t==360) mob=spawn("singularidad",new Vec3(48.5,floor,.5));
        if(t<430) {
            wells|=!state.horizon.activeWells().isEmpty();
            bolt|=state.lightning.fieldCount()>0;
            if(mob!=null) {
                channel|=state.horizon.wells.channeling(mob);
                travel|=mob.getX()<16;
            }
        }
        if(t==430) {
            center=mob.position();
            // Keep the first live well under the mob. Place the observer away from
            // the lens so the second, independent well is outside this comparison.
            p.connection.teleport(-15.5,floor,.5,0,0);
        }
        if(t==443) {
            witness=spawn("tempestad",center.add(15.75,0,0));
            witness.setNoAi(true);
            p.connection.teleport(center.x-4,floor,center.z,0,0);
            mob.setTarget(p);
        }
        if(t==446) {
            check(mob.isIgnited(),"proximity");
            witness.discard();
            p.connection.teleport(center.x-36,floor,center.z,0,0);
        }
        if(t==450) {
            check(state.data.getCompound("episode").getCompound("secret").getBoolean(p.getStringUUID())
                && EventGoal.OFFBEAT.day(history)==0,"escape pending victory");
            p.connection.teleport(-15.5,floor,.5,0,0);
        }
        if(t==638) {
            mob=spawn("singularidad",center);
            mob.ignite();
        }
        if(t==668) {
            var storm=spawn("tempestad",center.add(-16,0,0));
            storm.setNoAi(true);
            storm.ignite();
        }
        if(t>668 && t<740) charged|=Singularity.charged(mob);
        if(t==950) {
            check(EventGoal.COLLAPSE_WIN.day(history)>0 && EventGoal.OFFBEAT.day(history)>0,"52 and 60");
            finished=clock.current()==null && !clock.blocksSleep(0,0,0)
                && history.getInt("learned_collapse")==1 && history.getCompound("wins").getInt("collapse")==1
                && state.horizon.activeWells().isEmpty() && state.lightning.fieldCount()==0;
            System.out.println("DUSK wells="+wells+" channel="+channel+" blink="+travel+" ambient="+bolt+" hits="+hits+" end="+finished);
        }
        IslandLab.age=t;
    }

    static void verify() {
        if(CollapseStudy.NIGHT || CollapseStudy.PULSES) {
            check(finished && !CollapseAtmosphere.active(),"full night incomplete");
            server=null;
            return;
        }
        check(wells && channel && travel && bolt && hits==2 && charged && finished && !CollapseAtmosphere.active(),"incomplete");
        server=null;
    }
}
