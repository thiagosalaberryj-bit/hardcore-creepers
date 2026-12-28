package ar.hardcorecreepers.core;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;
import static ar.hardcorecreepers.core.WorldEvent.*;
import static ar.hardcorecreepers.core.SandLab.command;

/** One client for all encounters. Never loaded in a distribution build. */
final class EventLab {
    private static final boolean smoke = Boolean.getBoolean("hc5core.forestSmoke");
    private static final boolean mistSmoke = Boolean.getBoolean("hc5core.mistSmoke");
    static final boolean visitorsSmoke = Boolean.getBoolean("hc5core.visitorsSmoke");
    private static final KeyMapping OPTIONS = new KeyMapping("Imagen y sonido de eventos",GLFW.GLFW_KEY_O,"Hardcore Creepers");
    private static final KeyMapping GO = new KeyMapping("Iniciar encuentro",GLFW.GLFW_KEY_K,"Hardcore Creepers");
    private static final KeyMapping MENU = new KeyMapping("Elegir evento",GLFW.GLFW_KEY_J,"Hardcore Creepers");
    private static final EnumSet<WorldEvent> ready = EnumSet.of(FOREST,SAND,MIST,VISITORS,DEPTHS,STORM,HORIZON,COLLAPSE);
    static final boolean depthsSmoke = Boolean.getBoolean("hc5core.depthsSmoke");
    private static final boolean depthsGoals = Boolean.getBoolean("hc5core.depthsGoals");
    private static final boolean stormGoals = Boolean.getBoolean("hc5core.stormGoals");
    private static boolean cavern;
    private static boolean built;
    private static volatile WorldEvent selected = Boolean.getBoolean("hc5core.horizonFirst") || HorizonLab.check ? HORIZON
        : stormGoals || Boolean.getBoolean("hc5core.stormFirst") ? STORM
        : depthsSmoke || depthsGoals || Boolean.getBoolean("hc5core.depthsFirst") ? DEPTHS
        : visitorsSmoke || Boolean.getBoolean("hc5core.visitorsFirst") ? VISITORS
        : mistSmoke || Boolean.getBoolean("hc5core.mistFirst") || Boolean.getBoolean("hc5core.gasCheck") ? MIST
        : !smoke && Boolean.getBoolean("hc5core.sandFirst") ? SAND : FOREST;
    private static boolean planted;
    private static volatile boolean active, prepared;
    private static int age;
    private static Creeper jumper, runner;
    private static BlockPos screen;
    private static int launch, flank;
    private static int startTick;

    static boolean isolateHorizon() { return selected == HORIZON; }

    static void keys(RegisterKeyMappingsEvent e) { e.register(GO); e.register(MENU); e.register(OPTIONS); }

    static void tick(Minecraft mc, MinecraftServer s, int ticks) {
        if (ticks==31) s.execute(() -> {
            var p = s.getPlayerList().getPlayers().getFirst();
            command(s,"gamerule doMobSpawning false");
            new ForestGrove(s.overworld()).plant();
            p.getInventory().add(new ItemStack(Items.IRON_LEGGINGS));
            p.getInventory().add(new ItemStack(Items.DIAMOND_AXE));
            enter(s,selected);
            prepared=true;
        });
        if (!prepared || ticks<75) return;
        if (startTick==0) {
            startTick=ticks;
            mc.getWindow().setTitle("Hardcore Creepers · K iniciar · J eventos · O ajustes");
            mc.player.displayClientMessage(Component.literal("§6K §f· Iniciar    §6J §f· Elegir evento    §6O §f· Ajustes    §6Clic derecho §f· Bestiario"),false);
            System.out.println("FORESTLAB ready "+selected);
        }
        int t=ticks-startTick;
        if (Boolean.getBoolean("hc5core.gasCheck")) {
            GasCheck.tick(mc,s,t);
            return;
        }
        if (HorizonLab.check) {
            if (t == 73) SandLab.capture(mc,"horizon-rift");
            if (t == 478) SandLab.press(mc, "hc5core.book.events");
            if (t == 482) SandLab.capture(mc, "event-goals-link");
            if (t == 484) SandLab.press(mc, "hc5core.book.event.goals");
            if (t == 490) {
                for (var goal : EventGoal.values()) {
                    var name = Component.translatable("hc5core.book.goal." + goal.id + ".name").getString();
                    boolean listed = mc.screen != null && mc.screen.children().stream()
                        .anyMatch(child -> child instanceof Button b && b.getMessage().getString().startsWith(name));
                    if (listed == goal.secret()) throw new AssertionError("Unexpected event goal visibility " + goal);
                }
                SandLab.capture(mc, "event-goals");
            }
            if (t == 495) SandLab.press(mc, "hc5core.book.goal.50.name");
            if (t == 503) SandLab.capture(mc, "horizon-goal");
            if (t == 507) SandLab.press(mc, "hc5core.book.claimReward");
            if (t == 521) SandLab.capture(mc, "horizon-paid");
            if (t == 522) SandLab.press(mc, "hc5core.book.category.4");
            if (t == 524) {
                if (mc.screen == null || mc.screen.children().stream()
                    .filter(child -> child instanceof Button b && b.getMessage().getString().startsWith("?????")).count()
                        != 3 + java.util.Arrays.stream(EventGoal.values()).filter(EventGoal::secret).count())
                    throw new AssertionError("Expected all base and event secrets to be locked");
                SandLab.capture(mc, "event-goals-secrets");
            }
            if (t == 525 && mc.screen instanceof ar.hardcorecreepers.core.client.BestiaryScreen book) book.onClose();
            if (t == 146) SandLab.capture(mc,"horizon-pulse");
            if (t == 202) SandLab.capture(mc,"horizon-check");
            if (t == 204) mc.player.setYRot(180);
            if (t == 216) SandLab.capture(mc,"horizon-north");
            if (t == 218) mc.player.setYRot(0);
            s.execute(() -> {
                if (t == 15) begin(s);
                if (active) advance(s);
                HorizonLab.verify(s,t);
                if (t == 545) { enter(s,STORM); begin(s); }
                if (t == 660) WorldEvents.get(s).natural.cancel();
            });
            if (t > 730) mc.stop();
            return;
        }
        if(Boolean.getBoolean("hc5core.stormCheck")){
            StormLab.test(mc,s,t);
            return;
        }
        if (stormGoals) {
            if (t>=35) StormGoalsLab.tick(mc,s,t-35);
            return;
        }
        if (depthsGoals) {
            DepthsGoalsLab.tick(mc,s,t);
            return;
        }
        if (depthsSmoke) {
            Cavern.test(mc,s,t);
            return;
        }
        if (Boolean.getBoolean("hc5core.gearSmoke")) {
            GearSmoke.tick(mc,s,t);
            return;
        }
        if (EventFilm.enabled()) {
            EventFilm.frame(mc,s,t);
            return;
        }
        if (visitorsSmoke) {
            if (t==325) mc.stop();
            else s.execute(()->Refuge.check(s,t));
            return;
        }
        if ((OPTIONS.consumeClick() || t==5 && Boolean.getBoolean("hc5core.eventOptions")) && mc.screen==null)
            EventOptionsLab.open(mc);
        if ((MENU.consumeClick() || smoke && t==664) && mc.screen==null) mc.setScreen(new Menu());
        boolean start=GO.consumeClick() || smoke && (t==20 || t==686) || mistSmoke && t==20;
        s.execute(() -> {
            if (start && !active) begin(s);
            if (active) advance(s);
        });
        if (smoke) ForestSmoke.test(mc,s,t);
        if (mistSmoke) MistSmoke.test(mc,s,t);
    }

    static void enter(MinecraftServer s, WorldEvent next) {
        var level=s.overworld();
        if(next==STORM) StormLab.build(level);
        if(next==HORIZON) HorizonLab.build(level);
        if (next==DEPTHS && !cavern) {
            Cavern.build(level);
            cavern=true;
        }
        if (next==VISITORS && !built) {
            Refuge.build(level);
            built=true;
        }
        if (next==MIST && !planted) {
            MistMarsh.plant(level);
            planted=true;
        }
        var p=s.getPlayerList().getPlayers().getFirst();
        var clock=WorldEvents.get(s);
        if (clock.natural.current()!=null) clock.natural.cancel();
        clock.stopLocal(s);
        clock.setDirty();
        active=false;
        cleanup(s);
        command(s,"effect clear @a minecraft:resistance");
        command(s,"effect give @a minecraft:resistance infinite "+(smoke || next.global() ? 4 : next==MIST ? 3 : 2)+" true");
        if (mistSmoke) {
            command(s,"attribute @p minecraft:generic.max_health base set 200");
            p.setHealth(200);
        }
        if (!smoke) {
            if (p.experienceLevel < 40) p.giveExperienceLevels(40-p.experienceLevel);
            int missing = 128-p.getInventory().countItem(Items.LAPIS_LAZULI);
            if (missing > 0) p.getInventory().add(new ItemStack(Items.LAPIS_LAZULI,missing));
        }
        command(s,"gamerule doDaylightCycle "+next.global());
        command(s,"time set "+(next.global() ? next==STORM ? 1441000 : next==HORIZON ? 1454200 : 1453000 : next==DEPTHS ? 409000 : next==VISITORS ? 421600 : next==MIST ? 337000 : next==FOREST ? 265800 : 265000));
        var history=clock.natural.player(p.getUUID());
        history.remove("bed");
        history.remove("home");
        if (next==VISITORS) EventActivity.bind(history,level,Refuge.bed(level));
        selected=next;
        p.connection.teleport(origin()+.5,level.getMinBuildHeight()+4,.5,0,next==FOREST ? -16 : next==HORIZON ? -22 : 0);
        cleanup(s);
        p.sendSystemMessage(Component.literal("§6K §f· ").append(Component.translatable("hc5core.events."+next.id()))
            .append(next==COLLAPSE ? " §7· Prueba de combate sin premio" : " §7· 60 s"));
    }

    static void cleanup(MinecraftServer s) {
        var level=s.overworld();
        if (screen!=null) {
            for (int h=0;h<3;h++) level.removeBlock(screen.above(h),false);
            screen=null;
        }
        command(s,"gamerule doMobSpawning false");
        var p=s.getPlayerList().getPlayers().getFirst();
        for (var mob : level.getEntitiesOfClass(Monster.class,p.getBoundingBox().inflate(90))) mob.discard();
        for (var cloud : level.getEntitiesOfClass(net.minecraft.world.entity.AreaEffectCloud.class,p.getBoundingBox().inflate(90),
            c->c.getTags().contains("hc4_cloud"))) cloud.discard();
        if (selected==MIST) {
            p.removeEffect(CorruptorGas.SCENT);
            p.removeEffect(net.minecraft.world.effect.MobEffects.WITHER);
            p.removeEffect(net.minecraft.world.effect.MobEffects.WEAKNESS);
            p.removeEffect(net.minecraft.world.effect.MobEffects.CONFUSION);
            p.removeEffect(net.minecraft.world.effect.MobEffects.HUNGER);
        }
    }

    static void begin(MinecraftServer s) {
        var level=s.overworld();
        var state=WorldEvents.get(s);
        var p=s.getPlayerList().getPlayers().getFirst();
        enter(s,selected);
        p.resetLastActionTime();
        if (selected == HORIZON) {
            var host = new EventCalendar.Visitor(p.getUUID(), p.getBlockX(), p.getBlockY(), p.getBlockZ(), selected);
            int duration = HorizonLab.check ? 16 : 60;
            var rules = new EventSettings.Timing(5, duration, 0, 100, 128, 50, true);
            var schedule = new EventSettings.Schedule(5,10,10,15,java.util.Map.of(selected, rules));
            var night = new EventCalendar.Window(61, level.getDayTime(), true, EnumSet.of(selected), schedule);
            state.natural.begin(selected,host,night,List.of(host));
        } else if (selected.global()) {
            var ep=new net.minecraft.nbt.CompoundTag();
            ep.putString("type",selected.id());
            ep.putLong("clock",level.getDayTime());
            ep.putBoolean("globalCombat",true);
            ep.putBoolean("manualEncounter",true);
            state.data.putLong("serial",state.data.getLong("serial")+1);
            state.data.put("episode",ep);
        } else {
            var history=state.natural.player(p.getUUID());
            history.putString("family",selected.id());
            history.putInt("stay",120);
            history.putInt("travel",1800);
            history.putBoolean("moved",true);
            if (selected==DEPTHS) history.putInt("cave",300);
            var host=new EventCalendar.Visitor(p.getUUID(),p.getBlockX(),p.getBlockY(),p.getBlockZ(),selected);
            if (selected==VISITORS) {
                history.putInt("home",600);
                var bed=Refuge.bed(level);
                host=new EventCalendar.Visitor(p.getUUID(),p.getBlockX(),p.getBlockY(),p.getBlockZ(),selected,bed.getX(),bed.getY(),bed.getZ());
            }
            int day=Progression.day(s.getScoreboard());
            state.data.putInt("due",day);
            for (String k : List.of("checked","reservedSlot","last_"+selected.id())) state.data.remove(k);
            var notice=state.natural.step(new EventCalendar.Window(day,level.getDayTime(),false,EnumSet.of(selected)),List.of(host));
            if (notice==null) {
                p.sendSystemMessage(Component.literal("No se pudo iniciar el evento. Volvé a elegirlo con J."));
                return;
            }
        }
        var ep=state.data.getCompound("episode");
        if(selected==COLLAPSE) {
            ep.putBoolean("collapseLive",true);
            ep.putBoolean("blockSleep",true);
            ep.putInt("warning",5);
        }
        ep.putInt("elapsed",-5);
        ep.putInt("duration",smoke || mistSmoke || HorizonLab.check ?16:60);
        state.setDirty();
        age=flank=launch=0;
        jumper=runner=null;
        active=true;
        p.sendSystemMessage(Component.literal("§6En cinco segundos · ").append(Component.translatable("hc5core.events."+selected.id())));
    }

    private static int origin() {
        return switch(selected) {
            case HORIZON -> HorizonLab.X;
            case STORM -> StormLab.X;
            case DEPTHS -> Cavern.X;
            case VISITORS -> Refuge.X;
            case FOREST -> ForestGrove.X;
            case MIST -> MistMarsh.X;
            default -> 0;
        };
    }

    static Creeper example(MinecraftServer s,String id,int x,int h,int z) {
        var level=s.overworld();
        var p=s.getPlayerList().getPlayers().getFirst();
        var c=new Creeper(EntityType.CREEPER,level);
        c.moveTo(origin()+x+.5,level.getMinBuildHeight()+4+h,z+.5,180,0);
        if (!level.noCollision(c) || !level.addFreshEntity(c)) return null;
        s.getCommands().performPrefixedCommand(c.createCommandSourceStack().withPermission(2).withSuppressedOutput(),"function hc4:variant/"+id);
        c.setTarget(p);
        return c;
    }

    private static void advance(MinecraftServer s) {
        var state=WorldEvents.get(s);
        var p=s.getPlayerList().getPlayers().getFirst();
        if(state.natural.current()!=selected) {
            cleanup(s);
            active=false;
            p.sendSystemMessage(Component.literal("§6J §f· Elegir otro evento     §6K §f· Repetir"));
            if(smoke) System.out.println("FORESTLAB launch="+launch+" flank="+flank+" learned="+state.natural.player(p.getUUID()).getInt("learned_forest"));
            return;
        }
        int elapsed=state.data.getCompound("episode").getInt("elapsed");
        if (elapsed==(selected==SAND ? 0 : -1) && !s.overworld().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING))
            command(s,"gamerule doMobSpawning true");
        if (elapsed<0) return;
        age++;
        if (selected==SAND) {
            if (age==45 || age==320) SandLab.example(s,age==45);
        } else if (selected==DEPTHS) {
            if (age==30 || age==540) example(s,"fantasma",-2,0,12);
            if (age==43 || age==557) example(s,"flashbang",2,0,9);
        } else if (selected==VISITORS) {
            if (age==118) example(s,"fantasma",0,0,9);
            if (age==492) example(s,"fantasma",11,0,0);
        } else if (selected==MIST) {
            if (age==25) example(s,"corruptor",0,0,10);
            if (age==85) example(s,"cazador",2,0,19);
        } else if (selected==FOREST) {
            var l=s.overworld();
            if (age==20) jumper=example(s,"emboscador",0,5,7);
            if (age==25 && smoke) System.out.println("FORESTLAB reinforcements="+l.getEntitiesOfClass(Creeper.class,
                p.getBoundingBox().inflate(48),c->c.getPersistentData().contains("hc5core:forest")).size());
            if (jumper!=null && jumper.isAlive() && jumper.getDeltaMovement().horizontalDistance()>.45 && !jumper.onGround()) launch++;
            if (age==(smoke?115:230)) runner=example(s,"acechador",0,0,17);
            if (age==(smoke?125:240)) {
                var site=new BlockPos(ForestGrove.X,l.getMinBuildHeight()+4,9);
                if (l.isEmptyBlock(site) && l.isEmptyBlock(site.above()) && l.isEmptyBlock(site.above(2))
                    && l.getEntities(null,new net.minecraft.world.phys.AABB(site).expandTowards(0,2,0)).isEmpty()) {
                    screen=site;
                    for(int i=0;i<3;i++) l.setBlock(screen.above(i),Blocks.OAK_LOG.defaultBlockState(),2);
                }
            }
            if (runner!=null && runner.isAlive() && runner.getNavigation().isInProgress() &&
                runner.goalSelector.getAvailableGoals().stream().anyMatch(goal->goal.isRunning() && goal.getGoal() instanceof ForestTactics)) flank++;
        } else if (selected==HORIZON) {
            if (!HorizonLab.check && (age==280 || age==800) && s.overworld().getEntitiesOfClass(Creeper.class,
                    p.getBoundingBox().inflate(96), c -> c.isAlive() && c.getTags().contains("hc4_singularidad")).isEmpty())
                example(s,"singularidad",0,0,16);
        } else if (age==45 || age==500) {
            example(s,"tempestad",-5,0,15);
            if (selected!=STORM) example(s,"singularidad",5,0,13);
        }
    }

    private static final class Menu extends Screen {
        Menu() { super(Component.literal("Fenómenos · Pruebas de la 2.2.0")); }
        @Override protected void init() {
            int mid=width/2, y=height/2-78;
            for (var e : WorldEvent.values()) {
                boolean available=ready.contains(e);
                var name=Component.translatable("hc5core.events."+e.id());
                var b=Button.builder(name,button -> {
                    var server=minecraft.getSingleplayerServer();
                    minecraft.setScreen(null);
                    if(server!=null) server.execute(()->enter(server,e));
                }).bounds(mid-104,y,208,17).build();
                b.active=available;
                addRenderableWidget(b);
                y+=18;
            }
        }
        @Override public void render(GuiGraphics g,int x,int y,float delta) {
            super.render(g,x,y,delta);
            int cx=width/2, top=height/2-78;
            g.drawCenteredString(font,title,cx,top-28,0xfff1bc6a);
            g.drawCenteredString(font,active ? "Cambiar cancela la prueba actual" : "Elegí un escenario y pulsá K para iniciar",cx,top-14,0xffffffff);
            for (var e : WorldEvent.values()) {
                if (e==selected) g.drawString(font,"▶",cx-119,top+5,0xffffca67);
                g.drawString(font,!ready.contains(e) ? "Pendiente" : e==COLLAPSE ? "Combate" : "Completo",cx+110,top+5,
                    !ready.contains(e) ? 0xff999999 : e.global() ? 0xff80caff : 0xff96ee99);
                top+=18;
            }
            g.drawCenteredString(font,"Esc · Volver",cx,top+7,0xffdfd3b6);
        }
    }
}
