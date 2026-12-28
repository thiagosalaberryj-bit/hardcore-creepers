package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.client.BestiaryScreen;
import ar.hardcorecreepers.core.client.ProfileScreen;
import ar.hardcorecreepers.core.client.WindVisuals;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class SandLab {
    private static final boolean range = Boolean.getBoolean("hc5core.blastLab");
    private static final boolean horizon = Boolean.getBoolean("hc5core.horizonSurvival");
    private static final boolean survival = horizon || Boolean.getBoolean("hc5core.stormSurvival");
    private static final String NAME = System.getProperty("hc5core.resumeStorm",
        (range ? "Orbital - " : Boolean.getBoolean("hc5core.eventSurvival") ? "Fenómenos - " : horizon ? "Horizonte - " : survival ? "Tormenta eterna - " : "Fase 4 - ") + System.currentTimeMillis());
    private static final boolean smoke = Boolean.getBoolean("hc5core.sandSmoke");
    private static final boolean events = Boolean.getBoolean("hc5core.eventLab");
    private static final KeyMapping START = new KeyMapping("Tormenta de arena", GLFW.GLFW_KEY_K, "Hardcore Creepers");
    private static boolean launched;
    private static int ticks, stormTicks;
    private static volatile int revision;
    private static double startZ, baseY, maxY;

    @SubscribeEvent public static void respawn(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event) {
        if (survival && !event.isEndConquered() && event.getEntity() instanceof net.minecraft.server.level.ServerPlayer p
                && NAME.equals(p.server.getWorldData().getLevelName())) StormSurvival.restoreHearts(p);
    }

    @SubscribeEvent public static void countBolts(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (Boolean.getBoolean("hc5core.selectorCheck") && event.getLevel() instanceof net.minecraft.server.level.ServerLevel level
                && event.getEntity() instanceof net.minecraft.world.entity.monster.Creeper mob && !level.players().isEmpty()) {
            var clock=WorldEvents.get(level.getServer()).natural;
            var type=clock.current();
            if (type!=null && !type.global() && mob.getPersistentData().contains("hc5core:"+type.id()))
                System.out.println("REGIONAL JOIN "+type+" at "+mob.blockPosition()+" dy="+(mob.getBlockY()-level.players().getFirst().getBlockY()));
        }
        if(events && Boolean.getBoolean("hc5core.stormCheck") && !event.getLevel().isClientSide()
            && event.getEntity().getTags().contains("hc5_cosmetic_bolt"))
            System.out.println("BOLT VISUAL "+event.getEntity().getId());
    }

    @SubscribeEvent public static void pulse(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if(events && Boolean.getBoolean("hc5core.stormCheck") && event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player
            && event.getSource().is(net.minecraft.world.damagesource.DamageTypes.LIGHTNING_BOLT) && event.getAmount()==2f)
            System.out.println("FIELD pulse="+player.level().getGameTime());
    }

    @SubscribeEvent public static void score(net.neoforged.neoforge.client.event.sound.PlayStreamingSourceEvent event) {
        var id = event.getSound().getLocation();
        if (id.getNamespace().equals("hc5core") && id.getPath().startsWith("music."))
            System.out.println("EVENT SCORE streaming " + id + " source=" + event.getSound().getSource());
    }

    @SubscribeEvent public static void source(net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent event) {
        if (!events || !Boolean.getBoolean("hc5core.stormCheck")) return;
        var sound=event.getSound();
        String id=sound.getLocation().toString();
        if (id.startsWith("hc5core:storm.") || id.contains("trident.thunder") || id.contains("lightning_bolt.thunder"))
            System.out.println("BOLT SOURCE "+id+" "+sound.getSound().getLocation()+" pitch="+sound.getPitch()
                +" gain="+sound.getVolume()+" loop="+sound.isLooping()+" tick="+ticks);
    }

    private record Warning(int start,net.minecraft.client.resources.sounds.TickableSoundInstance sound) {}
    private static final java.util.Map<net.minecraft.core.BlockPos,Warning> warnings=new java.util.HashMap<>();
    @SubscribeEvent public static void sound(net.neoforged.neoforge.client.event.sound.PlaySoundEvent event) {
        if (events && Boolean.getBoolean("hc5core.stormCheck") && event.getSound()!=null) {
            var sound=event.getSound();
            var pos=net.minecraft.core.BlockPos.containing(sound.getX(),sound.getY(),sound.getZ());
            if(sound.getLocation().equals(EternalStorm.STATIC.getLocation())
                    && sound instanceof net.minecraft.client.resources.sounds.TickableSoundInstance loop)
                warnings.put(pos,new Warning(ticks,loop));
            if(sound.getLocation().equals(EternalStorm.GROUND.getLocation())) {
                var warning=warnings.remove(pos);
                if(warning!=null) System.out.println("STORM IMPACT duration="+(ticks-warning.start)
                    +" stopped="+warning.sound.isStopped()+" volume="+warning.sound.getVolume()+" tick="+ticks);
            }
        }
        if (survival && (Boolean.getBoolean("hc5core.stormCheck") || Boolean.getBoolean("hc5core.stormPhases")) && event.getSound()!=null) {
            var id=event.getSound().getLocation();
            var mc=Minecraft.getInstance();
            if (mc.player!=null && (id.getPath().startsWith("storm.") || id.getPath().contains("rain.above")
                || id.getPath().contains("trident.thunder")))
                System.out.println("STORMSOUND "+id+" roof="+!mc.level.canSeeSky(mc.player.blockPosition())
                    +" speed="+mc.player.getDeltaMovement().horizontalDistance()+" tick="+ticks);
        }
        if (smoke && event.getSound()!=null && event.getSound().getLocation().getPath().equals("entity.breeze.whirl"))
            System.out.println("SANDLAB whirl="+event.getSound().getSource()+" tick="+ticks);
    }

    @SubscribeEvent public static void keys(RegisterKeyMappingsEvent event) {
        if (range) BlastLab.keys(event);
        else if (survival) SurvivalMenu.keys(event);
        else if (events) EventLab.keys(event);
        else event.register(START);
    }

    // Keep the mob cap available when checking the event-only, light-independent spawn path.
    @SubscribeEvent public static void isolateEncounters(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck e) {
        if (e.getSpawnType()!=net.minecraft.world.entity.MobSpawnType.NATURAL) return;
        // A paused sunset can otherwise fill the entire monster budget in caves before K.
        boolean staging = survival && SurvivalMenu.staging()
            && e.getEntity().getType().getCategory()==net.minecraft.world.entity.MobCategory.MONSTER
            && e.getLevel().getServer()!=null && NAME.equals(e.getLevel().getServer().getWorldData().getLevelName());
        boolean isolate=Boolean.getBoolean("hc5core.stageThree") && e.getLevel().getServer()!=null
            && NAME.equals(e.getLevel().getServer().getWorldData().getLevelName());
        if (staging || isolate || !survival && events && (EventLab.visitorsSmoke || EventLab.isolateHorizon()))
            e.setResult(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck.Result.FAIL);
    }

    @SubscribeEvent public static void noSlimes(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        var s = event.getLevel().getServer();
        if (!survival && s != null && NAME.equals(s.getWorldData().getLevelName()) && event.getEntity() instanceof net.minecraft.world.entity.monster.Slime)
            event.setCanceled(true);
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (!launched && mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
            launched = true;
            if (survival && System.getProperty("hc5core.resumeStorm")!=null) {
                var title=mc.screen;
                mc.createWorldOpenFlows().openWorld(NAME,()->mc.setScreen(title));
                return;
            }
            var settings = new LevelSettings(NAME, GameType.SURVIVAL, false, survival || range ? Difficulty.HARD : Difficulty.NORMAL,
                true, new GameRules(), WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel(NAME, settings, new WorldOptions(1234L, survival, false),
                r -> r.registryOrThrow(Registries.WORLD_PRESET).getOrThrow(survival ? WorldPresets.NORMAL : WorldPresets.FLAT).createWorldDimensions(), mc.screen);
            return;
        }
        var server = mc.getSingleplayerServer();
        if (server == null || !NAME.equals(server.getWorldData().getLevelName()) || mc.player == null || mc.level == null) return;
        if (mc.screen instanceof ProfileScreen && ticks < 60) mc.setScreen(null);
        if (Boolean.getBoolean("hc5core.cloudStudy")) {
            CloudStudy.tick(mc,server,++ticks);
            return;
        }
        if (range) {
            BlastLab.client(mc,server,++ticks);
            return;
        }
        if (survival) {
            if (horizon) HorizonSurvival.tick(mc,server,++ticks);
            else StormSurvival.tick(mc,server,++ticks);
            return;
        }
        if (++ticks == 30) server.execute(() -> prepare(server));
        if (Boolean.getBoolean("hc5core.stageThree")) {
            if (ticks>=85) StageThree.client(mc,server);
            return;
        }
        if (Boolean.getBoolean("hc5core.sandGoals")) {
            if (ticks>=85) SandGoalsLab.tick(mc,server,ticks-85);
            return;
        }
        if (events) {
            EventLab.tick(mc,server,ticks);
            return;
        }
        if (Boolean.getBoolean("hc5core.globalSmoke")) {
            if (ticks == 70) server.execute(() -> GlobalLab.start(server));
            if (GlobalLab.done || ticks > 1300) mc.stop();
            return;
        }
        if (ticks == 75) {
            mc.getWindow().setTitle("Hardcore Creepers · Fase 4 · K para levantar la tormenta");
            mc.player.displayClientMessage(Component.literal("§6K §f· Levantar tormenta (60 s)    §6Clic derecho §f· Bestiario"), false);
            System.out.println("SANDLAB ready");
        }
        if (ticks >= 75 && (START.consumeClick() || smoke && ticks == 90)) server.execute(() -> start(server));
        if (!smoke) {
            stormTicks = WindVisuals.intensity() > 0 ? stormTicks+1 : 0;
            if (stormTicks == 45 || stormTicks == 320) {
                boolean jumper = stormTicks == 45;
                server.execute(() -> example(server, jumper));
            }
        }
        if (smoke) test(mc, server);
    }

    static void command(MinecraftServer s, String cmd) {
        s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), cmd);
    }

    private static void prepare(MinecraftServer server) {
        var level = server.overworld();
        int y = level.getMinBuildHeight()+4;
        for (String cmd : new String[]{"hc5_profile advanced","gamerule keepInventory true","gamerule mobGriefing false",
                "gamerule doDaylightCycle false","gamerule doWeatherCycle false","time set 265000",
                "setworldspawn -80 " + y + " 0","tp @a 0.5 "+y+" 0.5 0 -7","gamerule doMobSpawning true",
                "effect give @a minecraft:resistance infinite 2 true","effect give @a minecraft:regeneration infinite 1 true"}) command(server,cmd);
        for (int x=-64;x<64;x+=32) for(int z=-64;z<64;z+=32)
            command(server, "fillbiome "+x+" "+(y-4)+" "+z+" "+(x+31)+" "+(y+11)+" "+(z+31)+" minecraft:desert");
        var p = server.getPlayerList().getPlayers().getFirst();
        for (int x=-54;x<=54;x++) for (int z=-54;z<=54;z++) {
            var pos = new BlockPos(x,y-1,z);
            level.setBlock(pos,Blocks.SAND.defaultBlockState(),2);
            int dist = x*x+z*z;
            if (dist > 1500) {
                int h = (int)(Math.sin(x*.21)*3+Math.cos(z*.23)*3+Math.sin(z*.1+x*.1)*3+2);
                for (int j=1; j<=h; j++) level.setBlock(pos.above(j), (j==h?Blocks.SAND:Blocks.SANDSTONE).defaultBlockState(),2);
            } else if (dist>240 && level.random.nextInt(175)==0) {
                int h = 1+level.random.nextInt(3);
                for (int j=1;j<=h;j++) level.setBlock(pos.above(j),Blocks.CACTUS.defaultBlockState(),2);
            }
        }
        var inv = p.getInventory();
        inv.setItem(0, new ItemStack(Bestiary.BOOK.get()));
        inv.selected = 0;
        var boots = new ItemStack(Items.DIAMOND_BOOTS);
        if (!smoke) boots.enchant(p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FEATHER_FALLING),4);
        boots.setDamageValue(14);
        inv.setItem(36,boots);
        inv.setItem(37,new ItemStack(Items.DIAMOND_LEGGINGS));
        inv.setItem(38,new ItemStack(Items.DIAMOND_CHESTPLATE));
        inv.setItem(39,new ItemStack(Items.DIAMOND_HELMET));
        inv.add(new ItemStack(Items.NETHERITE_SWORD));
        inv.add(new ItemStack(Items.BOW));
        inv.add(new ItemStack(Items.COOKED_BEEF,32));
        inv.add(new ItemStack(Items.SHIELD));
        inv.add(new ItemStack(Items.IRON_BOOTS));
        inv.add(new ItemStack(Items.ARROW,64));
        inv.add(new ItemStack(Items.LAPIS_LAZULI,64));
        inv.add(new ItemStack(Items.LAPIS_LAZULI,64));
        p.giveExperienceLevels(40);
        p.inventoryMenu.broadcastChanges();
        if (smoke) command(server,"effect give @a minecraft:resistance infinite 4 true");
    }

    static void start(MinecraftServer s) {
        var state = WorldEvents.get(s);
        if (state.natural.current() != null) return;
        var level = s.overworld();
        var p = s.getPlayerList().getPlayers().getFirst();
        p.resetLastActionTime();
        var history = state.natural.player(p.getUUID());
        history.putString("family","sand");
        history.putInt("stay",120);
        history.putInt("travel",1800);
        history.putBoolean("moved",true);
        var host = new EventCalendar.Visitor(p.getUUID(),p.getBlockX(),p.getBlockY(),p.getBlockZ(),WorldEvent.SAND);
        int day = Progression.day(s.getScoreboard());
        state.data.putInt("due",day);
        state.data.remove("checked");
        state.data.remove("last_sand");
        var notice = state.natural.step(new EventCalendar.Window(day,level.getDayTime(),false,EnumSet.of(WorldEvent.SAND)), List.of(host));
        if (notice == null) throw new IllegalStateException("Sandstorm could not start: "+day+" "+level.getDayTime());
        var ep = state.data.getCompound("episode");
        ep.putInt("elapsed",-5);
        ep.putInt("duration", smoke ? 15 : 60);
        state.setDirty();
        p.sendSystemMessage(Component.literal("§6Se levanta el viento. §fLa tormenta empieza en 5 segundos."));
        System.out.println("SANDLAB staging day=" + day + " biome=" + level.getBiome(p.blockPosition()).unwrapKey());
    }

    // Guarantee a view of each ability even on a short run with unlucky rolls.
    static void example(MinecraftServer server, boolean jumper) {
        var p = server.getPlayerList().getPlayers().getFirst();
        var level = server.overworld();
        if (!Sandstorm.active(level,p.blockPosition()) || p.isSpectator() || !p.isAlive()) return;
        var facing = p.getLookAngle().multiply(1,0,1).normalize();
        var dest = p.position().add(facing.scale(jumper ? 16 : 21));
        var pos = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            BlockPos.containing(dest));
        var c = new Creeper(EntityType.CREEPER,level);
        c.moveTo(pos.getX()+.5, pos.getY(), pos.getZ()+.5, p.getYRot()+180, 0);
        if (p.distanceToSqr(c)<169 || !level.noCollision(c) || !level.addFreshEntity(c)) return;
        server.getCommands().performPrefixedCommand(c.createCommandSourceStack().withPermission(2).withSuppressedOutput(),
            "function hc4:variant/"+(jumper?"kamikaze":"demoledor"));
        c.setTarget(p);
    }

    static void capture(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, name+".png",mc.getMainRenderTarget(), msg -> {});
    }

    static void press(Minecraft mc, String key, Object... args) {
        var name = Component.translatable(key,args).getString();
        if (mc.screen instanceof BestiaryScreen book) for (var child : book.children())
            if (child instanceof Button b && b.getMessage().getString().startsWith(name)) { b.onPress(); return; }
        System.out.println("SANDLAB missing " + name);
    }

    private static void test(Minecraft mc, MinecraftServer s) {
        var player = mc.player;
        switch (ticks) {
            case 236 -> {
                capture(mc,"storm");
                System.out.println("SANDLAB intensity=" + WindVisuals.intensity());
                if (WindVisuals.intensity() == 0) {
                    System.out.println("SANDLAB FAILED: no storm");
                    mc.stop();
                    return;
                }
                s.execute(() -> {
                    var p = s.getPlayerList().getPlayers().getFirst();
                    var mobs = s.overworld().getEntitiesOfClass(Creeper.class,p.getBoundingBox().inflate(48));
                    System.out.println("SANDLAB reinforcements=" + mobs.stream().filter(c->c.getPersistentData().contains("hc5core:sand"))
                        .map(c->CreeperBlast.Variant.of(c.getTags())).toList());
                    for (var m : mobs) m.discard();
                    for (int side : new int[]{-1,1}) {
                        var c = new Creeper(EntityType.CREEPER,s.overworld());
                        c.moveTo(p.getX()+side*3,p.getY(),p.getZ()+8,180,0);
                        s.overworld().addFreshEntity(c);
                        s.getCommands().performPrefixedCommand(c.createCommandSourceStack().withPermission(2).withSuppressedOutput(),
                            "function hc4:variant/"+(side<0?"demoledor":"kamikaze"));
                        c.setTarget(p);
                        if(side<0) c.ignite();
                    }
                });
            }
            case 258 -> capture(mc,"tornado");
            case 270 -> capture(mc,"funnel");
            case 281 -> capture(mc,"funnel2");
            case 336 -> capture(mc,"smoke");
            case 525 -> s.execute(() -> {
                var p = s.getPlayerList().getPlayers().getFirst();
                // Surviving reinforcements could still hit the player and invalidate a gear quote mid-test.
                command(s,"gamerule doMobSpawning false");
                for (var c : s.overworld().getEntitiesOfClass(Creeper.class,p.getBoundingBox().inflate(80))) c.discard();
                var snapshot = Bestiary.snapshot(p).getCompound("events");
                revision = snapshot.getInt("revision");
                System.out.println("SANDLAB result=" + snapshot.getCompound("sand"));
                Bestiary.BOOK.get().use(p.serverLevel(),p,InteractionHand.MAIN_HAND);
            });
            case 538 -> press(mc,"hc5core.book.events");
            case 545 -> { if (mc.screen != null) mc.screen.keyPressed(GLFW.GLFW_KEY_RIGHT,0,0); }
            case 550 -> {
                capture(mc,"win");
                Bestiary.eventAction(WorldEvent.SAND,36,revision,2);
            }
            case 554 -> s.execute(() -> {
                var p = s.getPlayerList().getPlayers().getFirst();
                System.out.println("SANDLAB skip rejected=" + (Wind.rank(p)==0 && p.experienceLevel==40
                    && p.getInventory().countItem(Items.LAPIS_LAZULI)==128));
            });
            case 555 -> press(mc,"hc5core.book.event.gear");
            case 561 -> capture(mc,"free");
            case 566 -> press(mc,"hc5core.book.event.gratis");
            case 572,593,614 -> press(mc,"hc5core.book.event.confirm");
            case 580 -> capture(mc,"rank1");
            case 586 -> press(mc,"hc5core.book.event.upgrade",Component.translatable("enchantment.level.2"));
            case 601 -> capture(mc,"rank2");
            case 607 -> press(mc,"hc5core.book.event.upgrade",Component.translatable("enchantment.level.3"));
            case 624 -> capture(mc,"rank3");
            case 628 -> {
                mc.setScreen(null);
                s.execute(() -> {
                    var p=s.getPlayerList().getPlayers().getFirst();
                    System.out.println("SANDLAB upgrade rank="+Wind.rank(p)+" xp="+p.experienceLevel+" lapis="+p.getInventory().countItem(Items.LAPIS_LAZULI));
                    p.connection.teleport(.5,s.overworld().getMinBuildHeight()+4,.5,0,0);
                });
            }
            case 634 -> s.execute(() -> {
                command(s,"effect clear @a minecraft:resistance");
                command(s,"effect clear @a minecraft:regeneration");
                command(s,"gamerule naturalRegeneration false");
                var p=s.getPlayerList().getPlayers().getFirst();
                p.setHealth(20);
            });
            case 638,778,826 -> {
                mc.options.keyUp.setDown(true);
                mc.options.keySprint.setDown(ticks==638);
                mc.options.keyShift.setDown(ticks==826);
            }
            case 648,690,734,788,836,898 -> {
                baseY = maxY = player.getY(); startZ=player.getZ();
                mc.options.keyJump.setDown(true);
            }
            case 650,692,706,736,743,790,838,900,914 -> mc.options.keyJump.setDown(false);
            case 655,795,843 -> {
                mc.options.keyUp.setDown(false);
                mc.options.keySprint.setDown(false);
                mc.options.keyShift.setDown(false);
                mc.options.keyJump.setDown(false);
            }
            case 654,696,740,794,842,904 -> {
                System.out.println("SANDLAB takeoff="+ticks+" speed="+player.getDeltaMovement().horizontalDistance()+" sprint="+player.isSprinting()+" crouch="+player.isShiftKeyDown());
                startZ=player.getZ();
                mc.options.keyJump.setDown(true);
            }
            case 686 -> {
                mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
                player.setXRot(52);
            }
            case 700 -> capture(mc,"galeEarly");
            case 702 -> capture(mc,"galeUp");
            case 680,728,772,820,868,950 -> System.out.println("SANDLAB jump " + ticks + " height=" + (maxY-baseY)+" forward="+(player.getZ()-startZ)+" hp="+player.getHealth());
            case 872 -> s.execute(()->{
                var l=s.overworld();
                int y=l.getMinBuildHeight()+12;
                l.setBlock(new BlockPos(0,y-1,0),Blocks.STONE.defaultBlockState(),2);
                s.getPlayerList().getPlayers().getFirst().connection.teleport(.5,y,.5,0,0);
            });
            case 902 -> s.execute(()->s.overworld().removeBlock(new BlockPos(0,s.overworld().getMinBuildHeight()+11,0),false));
            case 953 -> {
                mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
                mc.stop();
            }
        }
        if (ticks>=696 && ticks<=708) System.out.println("SANDLAB rise t="+ticks+" height="+(player.getY()-baseY)+" dz="+(player.getZ()-startZ));
        maxY=Math.max(maxY,player.getY());
    }
}
