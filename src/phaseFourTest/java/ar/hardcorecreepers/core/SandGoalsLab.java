package ar.hardcorecreepers.core;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import static ar.hardcorecreepers.core.EventGoal.*;

/** One disposable survival world. Drive the ordinary jump keys, entity ticks and reward paths. */
final class SandGoalsLab {
    private static Creeper jumper, other;
    private static Husk target;
    private static final int[] ATTEMPTS = {35,105,175,295,495};
    private static final int ARCHERY = 600;
    private static volatile boolean done;
    private static int errors;
    private static double floor;

    static void tick(Minecraft mc, MinecraftServer server, int t) {
        if (done || t>1080) {
            mc.options.keyJump.setDown(false);
            mc.stop();
            return;
        }
        if (t==ARCHERY+400) {
            String world=server.getWorldPath(LevelResource.ROOT).normalize().getFileName().toString();
            mc.level.disconnect();
            mc.disconnect();
            mc.setScreen(new net.minecraft.client.gui.screens.TitleScreen());
            mc.createWorldOpenFlows().openWorld(world,mc::stop);
            return;
        }
        switch (t-ARCHERY) {
            case 65,110,116,165,171,220,226,275,281,325,331,365,371 -> mc.options.keyJump.setDown(true);
            case 67,112,126,167,181,222,236,277,291,327,341,367,381 -> mc.options.keyJump.setDown(false);
        }
        server.execute(() -> {
            if (done) return;
            try {
                run(server.getPlayerList().getPlayers().getFirst(),t);
            } catch (RuntimeException ex) {
                System.out.println("ARENA FAILED tick="+t+" "+ex);
                ex.printStackTrace();
                done=true;
            }
        });
    }

    private static void check(boolean ok, String name) {
        if (!ok) errors++;
        System.out.println("ARENA "+(ok?"OK ":"FAILED ")+name);
    }

    private static void move(ServerPlayer p, double x, double z) {
        p.connection.teleport(x,floor,z,0,0);
    }

    private static void start(ServerPlayer p, int seconds) {
        SandLab.start(p.server);
        var ep=WorldEvents.get(p.server).data.getCompound("episode");
        ep.putInt("elapsed",-1);
        ep.putInt("duration",seconds);
        ep.putBoolean("manualEncounter",true);
    }

    private static Creeper spawn(ServerPlayer p, int side, int height) {
        var level=p.serverLevel();
        var c=new Creeper(EntityType.CREEPER,level);
        if (height>0) {
            SandLab.command(p.server,"fillbiome -4 "+((int)floor+24)+" 4 4 "+((int)floor+36)+" 12 minecraft:desert");
            for (int x=0;x<=1;x++) level.setBlock(BlockPos.containing(x,floor+height-1,8),Blocks.STONE.defaultBlockState(),2);
        }
        c.moveTo(.5,floor+height,height>0?8.1:.5+8*side,180,0);
        level.addFreshEntity(c);
        p.server.getCommands().performPrefixedCommand(c.createCommandSourceStack().withPermission(2).withSuppressedOutput(),
            "function hc4:variant/kamikaze");
        c.setOnGround(true);
        c.setTarget(p);
        return c;
    }

    private static void fire(ServerPlayer p, int distance, boolean gale, boolean trident) {
        var level=p.serverLevel();
        check(Wind.afterGale(p)==gale,"airborne boost="+gale+" y="+(p.getY()-floor));
        target = new Husk(EntityType.HUSK,level);
        target.setNoAi(true);
        target.moveTo(.5,floor,.5+distance,0,0);
        level.addFreshEntity(target);
        var arrow=trident ? new ThrownTrident(level,p,new ItemStack(Items.TRIDENT))
            : new Arrow(level,p,new ItemStack(Items.ARROW),new ItemStack(Items.BOW));
        // Fixed aim and velocity remove spread. Collision and damage still run in the game.
        arrow.setNoGravity(true);
        arrow.setDeltaMovement(target.position().add(0,1,0).subtract(arrow.position()).normalize().scale(.65));
        level.addFreshEntity(arrow);
    }

    private static void impact(ServerPlayer p, CompoundTag h, boolean won, String label) {
        check(target.getHealth()<target.getMaxHealth() && (AIR_SHOT.day(h)>0)==won,
            label+" targetHealth="+target.getHealth()+" day="+AIR_SHOT.day(h));
        target.discard();
    }

    private static boolean marked(WorldEvents state,ServerPlayer p) {
        return state.data.getCompound("episode").getCompound("secret").getBoolean(p.getStringUUID());
    }

    private static void run(ServerPlayer p,int t) {
        var s=p.server;
        var state=WorldEvents.get(s);
        var h=state.natural.player(p.getUUID());
        var inv=p.getInventory();
        if (t==0) {
            floor=s.overworld().getMinBuildHeight()+4;
            SandLab.command(s,"gamerule doMobSpawning false");
            SandLab.command(s,"gamerule naturalRegeneration false");
            SandLab.command(s,"gamerule doImmediateRespawn true");
            SandLab.command(s,"spawnpoint @a 0 "+(int)floor+" 0");
            SandLab.command(s,"fill 0 "+(int)floor+" 17 0 "+((int)floor+2)+" 17 air");
            SandLab.command(s,"effect clear @a");
            for (var c:s.overworld().getEntitiesOfClass(Creeper.class,p.getBoundingBox().inflate(80))) c.discard();
            p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);
            p.setHealth(100);
            move(p,.5,.5);
            start(p,15);
        }
        // Cross A but let B land, take a hit, dodge and cancel, dodge and die, then survive.
        for (int round=0;round<ATTEMPTS.length;round++) {
            int age=t-ATTEMPTS[round];
            int height=round==2?30:0;
            if (age<0 || age>69) continue;
            switch(age) {
                case 0 -> {
                    check(Sandstorm.active(p.serverLevel(),p.blockPosition()) && !marked(state,p),"clean attempt "+round);
                    jumper=spawn(p,1,height);
                    other=round==0?spawn(p,-1,0):null;
                }
                case 22 -> {
                    check(((Kamikaze.View)jumper).hc5$airborne(),"Kamikaze launched "+round);
                    p.connection.teleport(1.35,floor+height,8.5,0,0);
                }
                case 30 -> {
                    check(Math.abs(p.getZ()-8.5)>.05,"vortex push "+round+" dz="+(p.getZ()-8.5));
                    if(round==0) jumper.discard();
                    move(p,.5,round==1?3:17.5);
                }
                case 62 -> {
                    if(round==2) check(jumper.isAlive() && ((Kamikaze.View)jumper).hc5$airborne(),"fall beyond vortex lifetime");
                }
                case 69 -> {
                    check(!jumper.isAlive() && (other==null || !other.isAlive()),"landing "+round);
                    check(marked(state,p)==(round>=2) && VORTEX.day(h)==0,
                        "pending only on same safe landing "+round+" hp="+p.getHealth());
                    if(round==1) check(p.getHealth()<100,"landing caused damage");
                    else check(p.getHealth()==100,"clear of blast "+round);
                    p.setHealth(100);
                    move(p,.5,.5);
                }
            }
        }
        switch(t) {
            case 250 -> {
                check(!BestiaryGoals.snapshot(p).contains("58"),"secret hidden before victory");
                state.natural.cancel();
                state.stopLocal(s);
                check(VORTEX.day(h)==0 && !marked(state,p),"cancel clears partial secret");
                start(p,8);
            }
            case 365 -> SandLab.command(s,"kill @a");
            case 445 -> {
                check(p.isAlive() && state.natural.current()==null && VORTEX.day(h)==0
                    && h.getCompound("deaths").getInt("sand")==1 && h.getCompound("wins").getInt("sand")==0,
                    "death and respawn prevent victory");
                move(p,.5,.5);
                p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);
                p.setHealth(100);
            }
            case 450 -> start(p,6);
        }
        switch(t-ARCHERY) {
            case 5 -> {
                check(state.natural.current()==null && h.getCompound("wins").getInt("sand")==1
                    && VORTEX.day(h)>0 && !VORTEX.paid(h),"58 requires victory");
                int xp=p.experienceLevel, charges=inv.countItem(Items.WIND_CHARGE);
                check(BestiaryGoals.claim(p,58,false) && !BestiaryGoals.claim(p,58,false)
                    && p.experienceLevel==xp+6 && inv.countItem(Items.WIND_CHARGE)==charges+4,"58 paid once");
                var book=Bestiary.snapshot(p).getCompound("events");
                check(EventBook.submit(p,BestiaryGoals.settings(),WorldEvent.SAND.ordinal(),36,book.getInt("revision"),0)
                    && Wind.rank(p)==1,"Vendaval I via book");
            }
            case 20 -> fire(p,12,false,false);
            case 50 -> impact(p,h,false,"ground shot");
            case 70 -> fire(p,12,false,false);
            case 100 -> impact(p,h,false,"single jump");
            case 121 -> fire(p,6,true,false);
            case 125 -> {
                move(p,.5,-8.5);
                check(p.distanceTo(target)>10 && target.getHealth()==target.getMaxHealth(),"move away during short shot");
            }
            case 155 -> {
                impact(p,h,false,"short shot remains short after retreat");
                move(p,.5,.5);
            }
            case 195 -> {
                check(p.onGround(),"landed before shot");
                fire(p,12,false,false);
            }
            case 218 -> impact(p,h,false,"after landing");
            case 231 -> fire(p,12,true,true);
            case 263 -> impact(p,h,false,"thrown trident");
            case 286 -> fire(p,12,true,false);
            case 301 -> {
                check(p.onGround() && target.getHealth()==target.getMaxHealth() && AIR_SHOT.day(h)==0,
                    "arrow still travelling after landing");
                move(p,3.5,8.5);
                check(p.distanceTo(target)<10,"approach target while arrow travels");
            }
            case 320 -> {
                impact(p,h,true,"delayed arrow");
                move(p,.5,.5);
                int xp=p.experienceLevel, lapis=inv.countItem(Items.LAPIS_LAZULI);
                check(BestiaryGoals.claim(p,53,false) && !BestiaryGoals.claim(p,53,false)
                    && p.experienceLevel==xp+4 && inv.countItem(Items.LAPIS_LAZULI)==lapis+16,"53 paid once");
                var saved=state.save(new CompoundTag(),p.registryAccess()).getCompound("calendar")
                    .getCompound("players").getCompound(p.getStringUUID());
                check(AIR_SHOT.paid(saved) && VORTEX.paid(saved),"both receipts in save");
            }
            case 336 -> {
                check(Wind.afterGale(p),"boost before teleport");
                var level=p.serverLevel();
                level.setBlock(BlockPos.containing(1,floor+7,0),Blocks.STONE.defaultBlockState(),2);
                var pearl=new ThrownEnderpearl(level,p);
                pearl.setPos(.5,floor+7.5,.5);
                pearl.setDeltaMovement(1,0,0);
                level.addFreshEntity(pearl);
            }
            case 341 -> {
                check(!p.onGround() && p.getY()>floor+5,"ender pearl landed in midair y="+(p.getY()-floor));
                check(!Wind.afterGale(p),"teleport resets Gale in midair");
            }
            case 376 -> {
                check(Wind.afterGale(p),"boost before changing boots");
                inv.setItem(36,inv.getItem(36).copy());
                check(!Wind.afterGale(p),"swapping identical boots resets Gale");
            }
            case 440 -> {
                var book=BestiaryGoals.snapshot(p);
                for (var goal : new EventGoal[]{AIR_SHOT,VORTEX}) {
                    var entry=book.getCompound(Integer.toString(goal.id));
                    var advancement=s.getAdvancements().get(ResourceLocation.parse("hc5core:events/"+goal.path));
                    check(entry.getBoolean("paid") && entry.getInt("day")==12 && !BestiaryGoals.claim(p,goal.id,false),
                        "book and single payment after reconnect "+goal.id);
                    check(advancement!=null && p.getAdvancements().getOrStartProgress(advancement).isDone(),
                        "advancement after reconnect "+goal.id);
                }
                check(Wind.rank(p)==1,"boots after reconnect");
                System.out.println("ARENA FINISHED errors="+errors);
                try {
                    java.nio.file.Files.writeString(java.nio.file.Path.of("sand-goals.result"), Integer.toString(errors));
                } catch (java.io.IOException ex) {
                    ex.printStackTrace();
                }
                done=true;
            }
        }
    }
}
