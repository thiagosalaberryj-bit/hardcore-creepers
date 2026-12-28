package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.client.BestiaryScreen;
import ar.hardcorecreepers.core.client.ProfileScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.PaintingVariantTags;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class BookLab {
    private static final String NAME = "Fase 3 - " + System.currentTimeMillis();
    private static final boolean smoke = Boolean.getBoolean("hc5core.bookSmoke");
    private static final boolean gallery = Boolean.getBoolean("hc5core.gallery");
    private static boolean launched;
    private static int ticks, open;
    private static boolean held;
    private static volatile boolean verified;
    private static boolean missing;
    private static boolean readyForSecrets;
    private static int pendingTicks;

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (!launched && mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
            launched = true;
            var settings = new LevelSettings(NAME, GameType.SURVIVAL, false, Difficulty.PEACEFUL,
                true, new GameRules(), WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel(NAME, settings, new WorldOptions(1234L, false, false),
                r -> r.registryOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).createWorldDimensions(), mc.screen);
            return;
        }
        var server = mc.getSingleplayerServer();
        if (server == null || !NAME.equals(server.getWorldData().getLevelName()) || mc.player == null || mc.level == null) return;
        if (mc.screen instanceof ProfileScreen && ticks < 60) mc.setScreen(null);
        if (Boolean.getBoolean("hc5core.economyCheck")) {
            EconomyLab.tick(mc, server, ++ticks);
            return;
        }
        if (++ticks == 30) server.execute(() -> prepare(server));
        if (ticks == 65 && gallery) mc.getWindow().setTitle("Hardcore Creepers • Galería de fenómenos");
        if (ticks == 110 && smoke) {
            mc.getToasts().clear();
            mc.options.hideGui = true;
        }
        if (ticks == 120 && smoke) capture(mc, "gallery");
        if (ticks == 122 && smoke) mc.options.hideGui = false;
        if (ticks == (smoke ? 130 : 70) && (!gallery || smoke)) server.execute(() -> {
            var p = server.getPlayerList().getPlayers().getFirst();
            Bestiary.BOOK.get().use(p.serverLevel(), p, InteractionHand.MAIN_HAND);
        });
        if (!(mc.screen instanceof BestiaryScreen screen)) return;
        boolean down = com.mojang.blaze3d.platform.InputConstants.isKeyDown(mc.getWindow().getWindow(), GLFW.GLFW_KEY_J);
        if (down && !held) toggle(mc, server);
        held = down;
        if (open==289 && !readyForSecrets && pendingTicks++<120) return;
        if (++open == 6) {
            press(screen, "hc5core.book.events");
            System.out.println("BOOKLAB open " + screen.children().size() + " widgets");
        }
        if (!smoke) return;
        switch (open) {
            case 15 -> capture(mc,"index");
            case 20, 130 -> screen.keyPressed(GLFW.GLFW_KEY_RIGHT, 0, 0);
            case 28 -> capture(mc,"sand");
            case 35 -> press(screen,"hc5core.book.claim");
            case 46 -> press(screen,"hc5core.book.event.gear");
            case 54 -> capture(mc,"gear");
            case 60 -> press(screen,"hc5core.book.event.gratis");
            case 65, 86 -> press(screen,"hc5core.book.event.confirm");
            case 75 -> capture(mc,"rank1");
            case 80 -> press(screen,"hc5core.book.event.upgrade", Component.translatable("enchantment.level.2"));
            case 97 -> capture(mc,"rank2");
            case 102 -> screen.keyPressed(GLFW.GLFW_KEY_ESCAPE, 0, 0);
            case 110, 115, 120, 125, 135, 145 -> screen.keyPressed(GLFW.GLFW_KEY_RIGHT, 0, 0);
            case 113 -> capture(mc,"forest");
            case 118 -> capture(mc,"mist");
            case 123 -> capture(mc,"visitors");
            case 128 -> capture(mc,"depths");
            case 140 -> capture(mc,"horizon");
            case 160 -> capture(mc,"collapse");
            case 170 -> server.execute(() -> verify(server.getPlayerList().getPlayers().getFirst()));
            case 175 -> toggle(mc, server);
            case 185 -> capture(mc, "unknown");
            case 190 -> screen.keyPressed(GLFW.GLFW_KEY_HOME, 0, 0);
            case 200 -> capture(mc, "mixed");
            case 205 -> toggle(mc, server);
            case 215 -> capture(mc, "all");
            case 220 -> press(screen, "hc5core.book.event.goals");
            case 225 -> capture(mc, "event-goals");
            case 230 -> press(screen, "hc5core.book.goal.50.name");
            case 235 -> capture(mc, "event-title");
            case 240 -> press(screen, "hc5core.book.claimReward");
            case 255 -> capture(mc, "event-paid");
            case 260 -> press(screen, "hc5core.book.category.4");
            case 265 -> {
                capture(mc, "secrets");
                long hidden = screen.children().stream()
                    .filter(child -> child instanceof Button b && b.getMessage().getString().startsWith("?????")).count();
                System.out.println("BOOKLAB hidden=" + hidden + " language=" + mc.getLanguageManager().getSelected());
                if (hidden != 6) missing = true;
            }
            case 270 -> server.execute(() -> {
                var p = server.getPlayerList().getPlayers().getFirst();
                var book = Bestiary.snapshot(p);
                verified &= book.getCompound("goals").getCompound("50").getBoolean("paid")
                    && book.getCompound("events").getCompound("horizon").getBoolean("claimed")
                    && p.experienceLevel == 201 && p.getInventory().countItem(Items.LAPIS_LAZULI) == 1016;
                System.out.println("BOOKLAB 50 shared payment " + (verified ? "PASS" : "FAIL"));
            });
            case 280 -> server.execute(() -> {
                var p = server.getPlayerList().getPlayers().getFirst();
                var history = WorldEvents.get(server).natural.player(p.getUUID());
                EventGoal.MAKE_WAY.record(history, 76);
                EventGoal.OFFBEAT.record(history, 74);
                var snapshot = Bestiary.snapshot(p);
                mc.execute(() -> {
                    BestiaryScreen.receive(snapshot);
                    readyForSecrets = true;
                });
            });
            case 290 -> press(screen, "hc5core.book.goal.60.name");
            case 298 -> capture(mc, "goal60");
            case 305, 325 -> press(screen, "hc5core.book.category.5");
            case 310 -> press(screen, "hc5core.book.goal.52.name");
            case 318 -> capture(mc, "goal52");
            case 330 -> press(screen, "hc5core.book.goal.56.name");
            case 338 -> capture(mc, "goal56");
            case 345 -> finish(mc, verified && !missing);
        }
    }

    private static void toggle(Minecraft mc, MinecraftServer server) {
        server.execute(() -> {
            var p = server.getPlayerList().getPlayers().getFirst();
            var world = WorldEvents.get(server);
            var data = world.natural.player(p.getUUID());
            if (data.contains("labBackup")) {
                var backup = data.getCompound("labBackup");
                for (var key : backup.getAllKeys()) data.put(key, backup.get(key).copy());
                data.remove("labBackup");
            } else {
                var backup = new CompoundTag();
                data.put("labBackup", backup);
                for (var e : WorldEvent.values()) {
                    String learned = "learned_"+e.id();
                    backup.putInt(learned, data.getInt(learned));
                    data.remove(learned);
                    for (var key : new String[]{"wins", "lastWin", "firstWin", "encounters", "firstSeen", "deaths"}) {
                        if (!backup.contains(key)) backup.put(key, data.getCompound(key).copy());
                        if (e.ordinal()%2 == 0 || key.contains("Win") || key.equals("wins")) data.getCompound(key).remove(e.id());
                    }
                }
            }
            world.setDirty();
            var snapshot = Bestiary.snapshot(p);
            mc.execute(() -> BestiaryScreen.receive(snapshot));
        });
    }

    private static void press(BestiaryScreen screen, String key, Object... args) {
        String text = Component.translatable(key,args).getString();
        if (text.equals(key)) {
            missing = true;
            System.out.println("BOOKLAB untranslated " + key);
        }
        for (var child : screen.children()) if (child instanceof Button b && b.getMessage().getString().startsWith(text)
                && (!key.equals("hc5core.book.category.5") || b.getWidth()>40)) {
            b.onPress();
            return;
        }
        missing = true;
        System.out.println("BOOKLAB missing " + text);
    }

    static void finish(Minecraft mc, boolean success) {
        try {
            java.nio.file.Files.writeString(java.nio.file.Path.of("book.result"), success ? "0" : "1");
        } catch (java.io.IOException ex) {
            throw new java.io.UncheckedIOException(ex);
        }
        mc.stop();
    }

    private static void capture(Minecraft mc, String id) {
        Screenshot.grab(mc.gameDirectory, id+".png", mc.getMainRenderTarget(), msg -> {});
    }

    private static void verify(ServerPlayer p) {
        var event = Bestiary.snapshot(p).getCompound("events");
        var sand = event.getCompound("sand");
        var boots = p.getInventory().getItem(36);
        boolean ok = boots.getDamageValue() == 17 && boots.getEnchantments().size() == 2
            && sand.getBoolean("claimed") && sand.getInt("free") == 0
            && sand.getCompound("slot36").getInt("rank") == 2 && event.getInt("xp") == 195 && event.getInt("lapis") == 1000;
        verified = ok;
        System.out.println("BOOKLAB rewards " + (ok ? "PASS" : "FAIL") + " " + sand + " xp=" + event.getInt("xp") + " lapis=" + event.getInt("lapis"));
    }

    private static void gallery(ServerPlayer player) {
        var level = player.serverLevel();
        int floor = level.getMinBuildHeight() + 4;
        for (int x = -10; x <= 9; x++) {
            for (int z = -4; z <= 10; z++) {
                var block = z % 4 == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.SPRUCE_PLANKS;
                level.setBlockAndUpdate(new BlockPos(x, floor-1, z), block.defaultBlockState());
            }
            for (int y = 0; y <= 9; y++) {
                boolean pillar = x == -10 || x == 9 || x == -3 || x == 2;
                boolean border = y % 3 == 0;
                var block = pillar ? (border ? Blocks.CHISELED_COPPER : Blocks.STRIPPED_DARK_OAK_LOG)
                    : border ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS;
                level.setBlockAndUpdate(new BlockPos(x, floor+y, 9), block.defaultBlockState());
            }
        }
        var registry = level.registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT);
        int count = 0;
        for (var e : WorldEvent.values()) {
            var key = ResourceKey.create(Registries.PAINTING_VARIANT, ResourceLocation.parse("hc5core:"+e.id()));
            var variant = registry.getOrThrow(key);
            var pos = new BlockPos(5 - count%3*5, floor+7-count/3*3, 8);
            var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
            var saved = player.getItemInHand(hand);
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos.south()),
                Direction.NORTH, pos.south(), false);
            player.setItemInHand(hand, Collectibles.landscape(e));
            player.getItemInHand(hand).useOn(new net.minecraft.world.item.context.UseOnContext(player, hand, hit));
            player.setItemInHand(hand, saved);
            var art = level.getEntitiesOfClass(Painting.class, new net.minecraft.world.phys.AABB(pos),
                p -> p.getVariant().is(key) && ItemStack.matches(Collectibles.artwork(p), Collectibles.landscape(e)));
            if (variant.is(PaintingVariantTags.PLACEABLE) || art.size()!=1)
                throw new IllegalStateException("Failed to hang " + e.id());
            if (smoke) {
                var first = art.getFirst();
                first.dropItem(player);
                first.discard();
                var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    new net.minecraft.world.phys.AABB(pos).inflate(3),
                    drop -> ItemStack.matches(drop.getItem(), Collectibles.landscape(e)));
                if (drops.size()!=1) throw new IllegalStateException("Wrong painting drop " + e.id());
                player.setItemInHand(hand,drops.getFirst().getItem().copy());
                drops.getFirst().discard();
                player.getItemInHand(hand).useOn(new net.minecraft.world.item.context.UseOnContext(player,hand,hit));
                player.setItemInHand(hand,saved);
                if (level.getEntitiesOfClass(Painting.class,new net.minecraft.world.phys.AABB(pos),
                    picture -> picture.getVariant().is(key)).size()!=1)
                    throw new IllegalStateException("Failed to rehang " + e.id());
            }
            count++;
        }
        for (int x : new int[]{-9, 8}) {
            for (int y = 0; y <= 9; y++) {
                var block = y%3 == 2 ? Blocks.SHROOMLIGHT : Blocks.DARK_OAK_LOG;
                level.setBlockAndUpdate(new BlockPos(x, floor+y, 8), block.defaultBlockState());
            }
        }
        // Viewing platform and three broad steps down to the works.
        for (int x = -6; x < 6; x++) {
            for (int z = -6; z <= 1; z++) {
                int height = Math.min(3, 2-z);
                for (int y=0; y<height; y++) level.setBlockAndUpdate(new BlockPos(x, floor+y, z),
                    (Math.floorMod(x, 5) == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS).defaultBlockState());
            }
        }
        player.connection.teleport(0, floor+3, -3, 0, -2);
        System.out.println("BOOKLAB gallery " + count + " paintings");
    }

    private static void prepare(MinecraftServer server) {
        for (var cmd : new String[]{"gamerule doMobSpawning false","gamerule doDaylightCycle false",
            "hc5_profile advanced","time set 1000","gamerule keepInventory true","gamerule doWeatherCycle false"}) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), cmd);
        }
        var p = server.getPlayerList().getPlayers().getFirst();
        var inv = p.getInventory();
        inv.setItem(0, new ItemStack(Bestiary.BOOK.get()));
        inv.selected = 0;
        var boots = new ItemStack(Items.DIAMOND_BOOTS);
        boots.enchant(p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
            .getOrThrow(net.minecraft.world.item.enchantment.Enchantments.FEATHER_FALLING), 4);
        boots.setDamageValue(17);
        inv.setItem(36, boots);
        inv.setItem(37, new ItemStack(Items.DIAMOND_LEGGINGS));
        inv.setItem(38, new ItemStack(Items.DIAMOND_CHESTPLATE));
        inv.setItem(39, new ItemStack(Items.DIAMOND_HELMET));
        inv.setItem(40, new ItemStack(Items.CROSSBOW));
        for (var item : new net.minecraft.world.item.Item[]{Items.IRON_BOOTS, Items.DIAMOND_SWORD, Items.DIAMOND_AXE, Items.BOW})
            inv.add(new ItemStack(item));
        inv.setItem(10, new ItemStack(Items.DIAMOND_BOOTS));
        gallery(p);
        inv.add(new ItemStack(Items.PAINTING, 12));
        for (int i=0; i<16; i++) inv.add(new ItemStack(Items.LAPIS_LAZULI, 64));
        p.giveExperienceLevels(200);
        var world = WorldEvents.get(server);
        if (smoke) BestiaryGoals.settings().events.enabled.set(true);
        var history = world.natural.player(p.getUUID());
        for (var e : WorldEvent.values()) {
            int day = 20 + e.ordinal()*7;
            for (String id : e.variants()) {
                var entry = new CompoundTag();
                entry.putLong("first", 1L);
                Bestiary.journal(p).put(id, entry);
            }
            put(history, e, "encounters", 2);
            put(history, e, "deaths", 1);
            put(history, e, "wins", 1);
            put(history, e, "firstSeen", day);
            put(history, e, "firstWin", day+4);
            put(history, e, "lastWin", day+4);
            EventBook.award(history, e);
        }
        world.setDirty();
        p.inventoryMenu.broadcastChanges();
        System.out.println("BOOKLAB seeded " + Bestiary.snapshot(p).getCompound("events").getAllKeys());
    }

    private static void put(CompoundTag data, WorldEvent e, String key, int value) {
        if (!data.contains(key)) data.put(key, new CompoundTag());
        data.getCompound(key).putInt(e.id(), value);
    }
}
