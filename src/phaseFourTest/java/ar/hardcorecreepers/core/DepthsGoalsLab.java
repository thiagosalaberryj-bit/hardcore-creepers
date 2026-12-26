package ar.hardcorecreepers.core;

import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import static ar.hardcorecreepers.core.EventGoal.*;
import static ar.hardcorecreepers.core.WorldEvent.DEPTHS;

/** Isolated survival world. Use real detonations, fatal player damage, movement keys and disk reloads. */
final class DepthsGoalsLab {
    private static int errors;
    private static volatile boolean done;
    private static volatile int ghostId;
    private static Creeper ghost;
    private static net.minecraft.world.item.ItemStack helmet;
    private static int y;

    static void tick(Minecraft mc, MinecraftServer server, int t) {
        if (done || t>1450) {
            mc.options.keyUp.setDown(false);
            mc.options.keyDown.setDown(false);
            mc.stop();
            return;
        }
        switch (t) {
            case 263,408 -> {
                var mob=mc.level.getEntity(ghostId);
                check(mob!=null && mc.shouldEntityAppearGlowing(mob),"visible outline t="+t);
            }
            case 560 -> mc.options.keyUp.setDown(true);
            case 895 -> mc.options.keyUp.setDown(false);
            case 975 -> mc.options.keyDown.setDown(true);
            case 1310 -> mc.options.keyDown.setDown(false);
            case 915,1350 -> {
                var world=server.getWorldPath(LevelResource.ROOT).normalize().getFileName().toString();
                mc.level.disconnect();
                mc.disconnect();
                mc.setScreen(new net.minecraft.client.gui.screens.TitleScreen());
                mc.createWorldOpenFlows().openWorld(world,mc::stop);
                return;
            }
        }
        server.execute(()->{
            if (done) return;
            try {
                run(server.getPlayerList().getPlayers().getFirst(),t);
            } catch (Exception ex) {
                System.out.println("CAVE FAILED tick="+t+" "+ex);
                ex.printStackTrace();
                done=true;
            }
        });
    }

    private static synchronized void check(boolean ok,String label) {
        if (!ok) errors++;
        System.out.println("CAVE "+(ok?"OK ":"FAILED ")+label);
    }

    private static void start(ServerPlayer p,int seconds) {
        EventLab.begin(p.server);
        var ep=WorldEvents.get(p.server).data.getCompound("episode");
        ep.putInt("elapsed",-1);
        ep.putInt("duration",seconds);
        ep.putBoolean("manualEncounter",true);
        SandLab.command(p.server,"effect give @a minecraft:resistance infinite 4 true");
    }

    private static void mob(ServerPlayer p,String kind,int z) {
        var c=EventLab.example(p.server,kind,0,0,z);
        c.setNoAi(true);
        if (kind.equals("flashbang")) c.ignite();
        else {
            ghost=c;
            ghostId=c.getId();
        }
    }

    private static void kill(ServerPlayer p,boolean flashed,boolean expected,String label) {
        var world=WorldEvents.get(p.server);
        boolean sight=p.hasLineOfSight(ghost);
        double distance=p.distanceTo(ghost);
        check(p.hasEffect(Flashbang.FLASHED)==flashed && ghost.hurt(p.damageSources().playerAttack(p),1000)
            && !ghost.isAlive(),"kill "+label+" sight="+sight+" distance="+distance+" flash="+p.hasEffect(Flashbang.FLASHED));
        boolean marked=world.data.getCompound("episode").getCompound("secret").getBoolean(p.getStringUUID());
        check(marked==expected && LIGHT.day(world.natural.player(p.getUUID()))==0,label+" pending="+marked);
    }

    private static SoulThread.Path route(CompoundTag history) {
        return new SoulThread.Path("minecraft:overworld",history.getCompound("routes")
            .getList("minecraft:overworld",Tag.TAG_LONG));
    }

    private static void wall(ServerPlayer p,boolean solid) {
        for(int i=0;i<3;i++) p.serverLevel().setBlock(new BlockPos(Cavern.X,y+i,4),
            (solid?Blocks.STONE:Blocks.AIR).defaultBlockState(),2);
    }

    private static void run(ServerPlayer p,int t) throws Exception {
        var s=p.server;
        var w=WorldEvents.get(s);
        var h=w.natural.player(p.getUUID());
        var level=p.serverLevel();
        var inv=p.getInventory();
        p.resetLastActionTime();
        switch(t) {
            case 0 -> {
                y=level.getMinBuildHeight()+4;
                SandLab.command(s,"gamerule doImmediateRespawn true");
                SandLab.command(s,"spawnpoint @a "+Cavern.X+" "+y+" 0");
                start(p,10);
            }
            case 30 -> {
                check(WorldEvents.localAt(level,p.blockPosition())==DEPTHS,"cavern active");
                p.addEffect(new MobEffectInstance(Flashbang.FLASHED,30));
                mob(p,"fantasma",7);
            }
            case 38 -> kill(p,true,false,"effect without a Flashbang");
            case 50 -> {
                p.removeEffect(Flashbang.FLASHED);
                start(p,12);
            }
            case 97 -> mob(p,"flashbang",-3);
            case 108 -> {
                p.connection.teleport(Cavern.X+.5,y,.5,0,0);
                mob(p,"fantasma",17);
            }
            case 116 -> kill(p,true,false,"beyond 16");
            case 120 -> {
                wall(p,true);
                mob(p,"fantasma",8);
            }
            case 128 -> kill(p,true,false,"behind wall");
            case 130 -> {
                wall(p,false);
                mob(p,"normal",6);
            }
            case 138 -> kill(p,true,false,"ordinary creeper");
            case 145 -> start(p,8);
            case 167 -> mob(p,"fantasma",7);
            case 171 -> kill(p,true,false,"flash from previous episode");
            case 218 -> mob(p,"fantasma",8);
            case 226 -> kill(p,false,false,"expired");
            case 235 -> {
                mob(p,"flashbang",-3);
                // The viewer is in the event. The visible ghost stands below a thin arch.
                for(int i=4;i<18;i++) level.setBlock(new BlockPos(Cavern.X,y+i,11),
                    (i==12 || i==13 ? Blocks.STONE : Blocks.AIR).defaultBlockState(),2);
                mob(p,"fantasma",11);
            }
            case 258,400 -> p.connection.teleport(Cavern.X+.5,y,.5,0,0);
            case 266 -> {
                check(!EventActivity.cave(level,ghost.blockPosition()),"thin arch");
                kill(p,true,true,"visible under thin arch");
                check(!BestiaryGoals.snapshot(p).contains("59"),"hidden before victory");
            }
            case 273 -> SandLab.command(s,"kill @a");
            case 332 -> check(w.natural.current()==null && LIGHT.day(h)==0 && h.getCompound("deaths").getInt("depths")==1,
                "death and respawn invalidate attempt");
            case 340 -> start(p,6);
            case 375 -> {
                mob(p,"flashbang",-3);
                mob(p,"fantasma",16);
            }
            case 411 -> kill(p,true,true,"16 from viewer, 19 from blast");
            case 495 -> {
                check(w.natural.current()==null && LIGHT.day(h)==18 && !LIGHT.paid(h),"59 requires victory");
                int xp=p.experienceLevel;
                check(BestiaryGoals.claim(p,59,false) && !BestiaryGoals.claim(p,59,false) && p.experienceLevel==xp+6
                    && inv.items.stream().filter(stack->stack.is(Items.POTION)
                    && stack.get(DataComponents.POTION_CONTENTS).is(Potions.LONG_NIGHT_VISION)).count()==2,"59 paid once");
                int revision=Bestiary.snapshot(p).getCompound("events").getInt("revision");
                check(EventBook.submit(p,BestiaryGoals.settings(),DEPTHS.ordinal(),39,revision,0)
                    && SoulThread.rank(p)==1,"thread I via book");
                EventLab.cleanup(s);
                // Stops at z=0 and z=256. Only speed is increased to shorten the walk.
                for(int z=-1;z<=257;z++) {
                    level.setBlock(new BlockPos(Cavern.X,y+23,z),Blocks.STONE.defaultBlockState(),2);
                    if (z==-1 || z==257) for(int i=24;i<27;i++)
                        level.setBlock(new BlockPos(Cavern.X,y+i,z),Blocks.STONE.defaultBlockState(),2);
                }
                p.connection.teleport(Cavern.X+.5,y+24,.5,0,0);
                p.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.4);
            }
            case 510 -> SoulThread.control(p,SoulThread.NEW);
            case 515 -> SandLab.command(s,"tp @a "+(Cavern.X+.5)+" "+(y+24)+" 3.5");
            case 525 -> {
                check(route(h).length==0,"short teleport adds no route distance");
                SoulThread.control(p,SoulThread.ERASE);
                check(route(h).points.isEmpty(),"erase route");
                p.connection.teleport(Cavern.X+.5,y+24,.5,0,0);
            }
            case 530 -> SoulThread.control(p,SoulThread.NEW);
            case 533 -> {
                check(route(h).points.size()==1,"marked on solid ground");
                helmet=inv.removeItemNoUpdate(39);
            }
            case 536 -> {
                inv.setItem(39,helmet);
                p.connection.teleport(Cavern.X+.5,y+24,2.5,0,0);
            }
            case 539 -> SoulThread.control(p,SoulThread.RESUME);
            case 541 -> {
                check(route(h).points.size()==1 && route(h).end().getZ()==0,"helmet removal pauses and off-route resume is rejected");
                p.connection.teleport(Cavern.X+.5,y+24,.5,0,0);
            }
            case 550 -> SoulThread.control(p,SoulThread.NEW);
            case 905 -> {
                var path=route(h);
                check(path.length==256 && path.points.size()==257 && RETURN.day(h)==0,"walked length="+path.length+" points="+path.points.size());
                SoulThread.control(p,SoulThread.TOGGLE);
                SandLab.command(s,"tp @a "+(Cavern.X+.5)+" "+(y+24)+" 254.5");
            }
            case 910 -> {
                check(route(h).length==256 && RETURN.day(h)==0,"teleport pauses guided return");
                p.connection.teleport(Cavern.X+.5,y+24,256.5,0,0);
                SoulThread.control(p,SoulThread.PAUSE);
            }
            case 955 -> {
                check(route(h).length==256 && SoulThread.rank(p)==1,"route and helmet after reconnect");
                p.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.39);
                SoulThread.control(p,SoulThread.RESUME);
            }
            case 965 -> SoulThread.control(p,SoulThread.TOGGLE);
            case 1330 -> {
                check(route(h).points.size()==1 && RETURN.day(h)==18,"guided return on foot z="+p.getZ());
                int xp=p.experienceLevel, lapis=inv.countItem(Items.LAPIS_LAZULI);
                check(BestiaryGoals.claim(p,54,false) && !BestiaryGoals.claim(p,54,false)
                    && p.experienceLevel==xp+4 && inv.countItem(Items.LAPIS_LAZULI)==lapis+16,"54 paid once");
            }
            case 1390 -> {
                var book=BestiaryGoals.snapshot(p);
                for (var goal:new EventGoal[]{LIGHT,RETURN}) {
                    var entry=book.getCompound(Integer.toString(goal.id));
                    var advancement=s.getAdvancements().get(ResourceLocation.parse("hc5core:events/"+goal.path));
                    check(entry.getBoolean("paid") && entry.getInt("day")==18 && !BestiaryGoals.claim(p,goal.id,false),
                        "book and single payment after reload "+goal.id);
                    check(advancement!=null && p.getAdvancements().getOrStartProgress(advancement).isDone(),"advancement "+goal.id);
                }
                int xp=p.experienceLevel, lapis=inv.countItem(Items.LAPIS_LAZULI);
                int quote=Bestiary.snapshot(p).getCompound("events").getInt("revision");
                check(!EventBook.submit(p,BestiaryGoals.settings(),DEPTHS.ordinal(),39,quote,2)
                    && SoulThread.rank(p)==1,"cannot skip rank II");
                for (int rank=1;rank<=2;rank++) {
                    quote=Bestiary.snapshot(p).getCompound("events").getInt("revision");
                    check(EventBook.submit(p,BestiaryGoals.settings(),DEPTHS.ordinal(),39,quote,rank)
                        && SoulThread.rank(p)==rank+1 && p.experienceLevel==xp-(rank==1?8:20)
                        && inv.countItem(Items.LAPIS_LAZULI)==lapis-(rank==1?32:80),"upgrade to rank "+(rank+1));
                }
                System.out.println("CAVE FINISHED errors="+errors);
                Files.writeString(Path.of("depths-goals.result"), Integer.toString(errors));
                done=true;
            }
        }
    }
}
