package ar.hardcorecreepers.core;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import org.lwjgl.glfw.GLFW;

/** Only the starting inventory and first calendar roll differ from ordinary survival. */
final class StormSurvival {
    static final KeyMapping START = new KeyMapping("La tormenta eterna · Amanecer", GLFW.GLFW_KEY_K, "Hardcore Creepers");
    private static final long DAWN = 23L * WorldDays.LENGTH;
    private static volatile boolean ready;
    private static final boolean check=Boolean.getBoolean("hc5core.stormCheck");
    private static final boolean phases=Boolean.getBoolean("hc5core.stormPhases");
    private static final boolean resume=System.getProperty("hc5core.resumeStorm")!=null;

    static void tick(Minecraft mc,MinecraftServer server,int ticks) {
        if (resume && !ready) {
            if(mc.screen!=null || mc.getOverlay()!=null || ticks<8) return;
            mc.pauseGame(false);
            ready=true;
            server.execute(()->{
                var clock=WorldEvents.get(server).natural;
                System.out.println("Resumed "+clock.current()+" phase="+clock.stormPhase()+" remaining="+clock.remaining());
            });
            return;
        }
        if (!resume && ticks==30) server.execute(()->prepare(server));
        if (!ready) return;
        if(phases) {
            if(ticks==90) server.execute(()->{
                // Keep the viewpoint fixed for comparisons. The separate stormCheck run tests spawns.
                SandLab.command(server,"gamerule doMobSpawning false");
                start(server);
                SandLab.command(server,"effect give @a minecraft:resistance 75 4 true");
                var ep=WorldEvents.get(server).data.getCompound("episode");
                ep.putInt("elapsed",-2);
                ep.putInt("duration",40);
            });
            mc.options.hideGui=true;
            mc.player.setXRot(ticks>=165 && ticks<=206 ? 17 : -12);
            if(ticks==183 || ticks==250 || ticks==410 || ticks==570 || ticks==730 || ticks==890)
                SandLab.capture(mc,"intensity"+ticks);
            if(ticks==914) mc.stop();
            return;
        }
        if(check) {
            if(ticks==90) server.execute(()->{
                start(server);
                SandLab.command(server,"effect give @a minecraft:resistance 36 4 true");
                var ep=WorldEvents.get(server).data.getCompound("episode");
                ep.putInt("elapsed",-2);
                ep.putInt("duration",30);
            });
            mc.options.hideGui=true;
            mc.options.keyLeft.setDown(ticks>=133 && ticks<210);
            mc.options.keyRight.setDown(ticks>=210 && ticks<294);
            mc.options.keyJump.setDown(ticks>=130 && ticks<300);
            if(ticks==395) server.execute(()->SandLab.command(server,
                "execute at @p run fill ~-10 ~5 ~-10 ~10 ~5 ~10 minecraft:stone"));
            if(ticks>110 && ticks%40==0) server.execute(()->{
                var player=server.getPlayerList().getPlayers().getFirst();
                var mobs=server.overworld().getEntitiesOfClass(net.minecraft.world.entity.monster.Creeper.class,
                    player.getBoundingBox().inflate(64), c->c.getTags().contains("hc4_tempestad") && c.getPersistentData().contains("hc5core:storm"));
                System.out.println("STORMTEST tick="+ticks+" reinforcements="+mobs.size()+" HP="+player.getHealth()
                    +" positions="+mobs.stream().map(c->c.blockPosition().toShortString()).toList());
            });
            if(ticks>=90) {
                mc.player.setXRot(ticks<240?-14:ticks<325?-31:ticks<385?-73:-8);
                if(ticks>=240 && ticks<325) mc.player.setYRot(mc.player.getYRot()+1.6f);
                if(ticks>=385) mc.player.setYRot(-80);
            }
            if(ticks==175||ticks==196||ticks==210||ticks==223||ticks==253||ticks==294||ticks==319||ticks==355||ticks==379||ticks==440||ticks==510)
                SandLab.capture(mc,"weather"+ticks);
            if(ticks==555) mc.stop();
            return;
        }
        if (ticks==80) mc.getWindow().setTitle("Hardcore Creepers · Supervivencia · K para iniciar La tormenta eterna");
        if (START.consumeClick() && mc.screen==null) server.execute(()->start(server));
    }

    private static void prepare(MinecraftServer server) {
        var p=server.getPlayerList().getPlayers().getFirst();
        SandLab.command(server,"hc5_profile hardcore");
        p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(60);
        p.setHealth(p.getMaxHealth());
        SandLab.command(server,"gamerule doDaylightCycle false");
        // This new world starts on day 24. Do not announce every earlier unlock at login.
        Core.write(server.getScoreboard(),"#calendar_day",24);
        server.overworld().setDayTime(DAWN);
        chooseShore(p);
        var inv=p.getInventory();
        var ench=p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var gear=List.of(Items.NETHERITE_BOOTS,Items.NETHERITE_LEGGINGS,Items.NETHERITE_CHESTPLATE,Items.NETHERITE_HELMET);
        for(int i=0;i<gear.size();i++) {
            var piece=new ItemStack(gear.get(i));
            piece.enchant(ench.getOrThrow(Enchantments.PROTECTION),4);
            if(i==0) piece.enchant(ench.getOrThrow(Enchantments.FEATHER_FALLING),4);
            inv.setItem(36+i,piece);
        }
        inv.setItem(40,new ItemStack(Items.SHIELD));
        var sword=new ItemStack(Items.NETHERITE_SWORD);
        sword.enchant(ench.getOrThrow(Enchantments.SHARPNESS),5);
        inv.setItem(0,sword);
        inv.setItem(1,new ItemStack(Items.ENDER_PEARL,16));
        inv.setItem(2,new ItemStack(Items.BOW));
        inv.setItem(3,new ItemStack(Items.NETHERITE_PICKAXE));
        inv.setItem(4,new ItemStack(Items.COBBLESTONE,64));
        inv.setItem(5,new ItemStack(Items.WATER_BUCKET));
        inv.setItem(6,new ItemStack(Items.GOLDEN_APPLE,4));
        inv.setItem(7,new ItemStack(Items.COOKED_BEEF,32));
        inv.setItem(8,new ItemStack(Bestiary.BOOK.get()));
        for(int i=9;i<=11;i++) inv.setItem(i,new ItemStack(Items.ARROW,64));
        for(int i=12;i<=13;i++) inv.setItem(i,new ItemStack(Items.LAPIS_LAZULI,64));
        inv.setItem(14,new ItemStack(Items.CROSSBOW));
        inv.setItem(15,new ItemStack(Items.ENDER_PEARL,16));
        inv.selected=0;
        p.giveExperienceLevels(30);
        p.inventoryMenu.broadcastChanges();
        p.sendSystemMessage(Component.literal("§bLa tormenta eterna §7· §fPresioná §eK §fpara empezar al amanecer. Duración completa · Daño real"));
        ready=true;
        System.out.println("Storm kit "+Balance.load(server)+" HP="+p.getHealth()+"/"+p.getMaxHealth()
            +" sword="+inv.getItem(0)+" pearls="+inv.countItem(Items.ENDER_PEARL)+" armor="+inv.armor);
        System.out.println("StormSurvival ready "+p.blockPosition()+" biome="+p.level().getBiome(p.blockPosition())+" yaw="+p.getYRot());
    }

    private static void chooseShore(net.minecraft.server.level.ServerPlayer p) {
        var world=p.serverLevel();
        var map=Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
        var center=world.getSharedSpawnPos();
        BlockPos best=null;
        int score=0;
        float yaw=0;
        for(int x=-96;x<=96;x+=6) for(int z=-96;z<=96;z+=6) {
            var ground=world.getHeightmapPos(map,center.offset(x,0,z));
            if (!world.canSeeSky(ground) || !world.getBlockState(ground.below()).isSolid()
                || !world.isEmptyBlock(ground.above()) || !world.getBlockState(ground).getCollisionShape(world,ground).isEmpty()) continue;
            int open=0;
            for(int a=-5;a<=5;a+=2) for(int b=-5;b<=5;b+=2) {
                var near=world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING,ground.offset(a,0,b));
                if(near.getY()>ground.getY()+2) open-=5;
                else if(!world.getBlockState(near.below()).is(Blocks.WATER)) open++;
            }
            for(int dir=0;dir<8;dir++) {
                double dx=-Math.sin(dir*Math.PI/4), dz=Math.cos(dir*Math.PI/4);
                int quality=open;
                for(int d=6;d<=48;d+=6) for(int s=-1;s<=1;s++) {
                    var pos=ground.offset((int)(d*dx+s*d*.48*dz),0,(int)(d*dz-s*d*.48*dx));
                    if(!world.hasChunkAt(pos)) continue;
                    var top=world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING,pos);
                    if(top.getY()>ground.getY()+d*.13) quality-=4;
                    else quality+=world.getBlockState(top.below()).is(Blocks.WATER)?4:2;
                }
                if(quality>score) { score=quality; yaw=dir*45; best=ground; }
            }
        }
        if(best!=null) {
            p.connection.teleport(best.getX()+.5,best.getY(),best.getZ()+.5,yaw,-10);
            p.setRespawnPosition(Level.OVERWORLD,best,yaw,true,false);
        }
    }

    private static void start(MinecraftServer server) {
        var p=server.getPlayerList().getPlayers().getFirst();
        var clock=WorldEvents.get(server);
        if (clock.natural.current()!=null || p.level().dimension()!=Level.OVERWORLD || !p.isAlive()) return;
        long dawn=Math.max(DAWN,Math.ceilDiv(server.overworld().getDayTime(),WorldDays.LENGTH)*WorldDays.LENGTH);
        server.overworld().setDayTime(dawn);
        if (Progression.day(server.getScoreboard())<24) {
            Core.write(server.getScoreboard(),"#progress_ticks",(int)DAWN);
            Core.write(server.getScoreboard(),"#calendar_day",24);
        }
        SandLab.command(server,"gamerule doDaylightCycle true");
        p.resetLastActionTime();
        var host=new EventCalendar.Visitor(p.getUUID(),p.getBlockX(),p.getBlockY(),p.getBlockZ(),null);
        var window=new EventCalendar.Window(Progression.day(server.getScoreboard()),dawn,true,false,EnumSet.of(WorldEvent.STORM));
        WorldEvents.send(server,clock.natural.begin(WorldEvent.STORM,host,window,List.of(host)),false);
        clock.setDirty();
        System.out.println("StormSurvival started day="+window.day()+" seconds="+clock.natural.remaining());
    }
}
