package ar.hardcorecreepers.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class BookMigration {
    private static final boolean READ = Boolean.getBoolean("hc5core.readBookCopy");
    private static final Path DATA = Path.of("expected.dat");
    private static boolean launched;
    private static int ticks;

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (!launched && mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
            launched = true;
            if (READ) mc.createWorldOpenFlows().openWorld("Upgrade", mc::stop);
            else {
                var settings = new LevelSettings("Reference", GameType.SURVIVAL, false, Difficulty.PEACEFUL,
                    true, new GameRules(), WorldDataConfiguration.DEFAULT);
                mc.createWorldOpenFlows().createFreshLevel("Reference", settings, new WorldOptions(1234L, false, false),
                    r -> r.registryOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).createWorldDimensions(), mc.screen);
            }
            return;
        }
        var server = mc.getSingleplayerServer();
        if (server == null || mc.player == null || !server.getWorldData().getLevelName().equals("Reference")) return;
        if (mc.screen instanceof ar.hardcorecreepers.core.client.ProfileScreen) mc.setScreen(null);
        if (++ticks == 40) server.execute(() -> {
            try {
                test(server.getPlayerList().getPlayers().getFirst());
                Files.writeString(Path.of("migration.result"), READ ? "verified" : "seed");
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                mc.execute(mc::stop);
            }
        });
    }

    private static void test(ServerPlayer p) throws IOException {
        var inv = p.getInventory();
        var state = BestiaryGoals.ledger(p);
        if (!READ) {
            p.server.getCommands().performPrefixedCommand(p.server.createCommandSourceStack(), "hc5_profile advanced");
            inv.selected = 0;
            inv.setItem(0, Bestiary.BOOK.toStack());
            var boots = new ItemStack(Items.DIAMOND_BOOTS);
            boots.setDamageValue(87);
            boots.enchant(p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FEATHER_FALLING), 4);
            inv.setItem(36, boots);
            var entry = new CompoundTag();
            entry.putLong("first", 1);
            entry.putInt("deaths", 2);
            entry.putInt("kills", 58);
            Bestiary.journal(p).put("normal", entry);
            state.putInt("normal", 58);
            state.putBoolean("crafted", true);
            BestiaryGoals.update(p, state);
            if (!BestiaryGoals.claim(p, 1, false) || !BestiaryGoals.claim(p, 28, false)) throw new IOException("seed payments");
        }
        var snapshot = Bestiary.snapshot(p);
        var data = new CompoundTag();
        data.putString("profile", snapshot.getString("profile"));
        data.put("ledger", state.copy());
        data.put("journal", Bestiary.journal(p).copy());
        data.putInt("levels", p.experienceLevel);
        data.put("items", inv.save(new net.minecraft.nbt.ListTag()));
        for (int id : new int[]{1, 8, 9, 28}) {
            var adv = p.server.getAdvancements().get(ResourceLocation.parse("hc5core:bestiary/goal_" + id));
            if (adv == null || !p.getAdvancements().getOrStartProgress(adv).isDone()) throw new IOException("advancement " + id);
        }
        System.out.println("ECON migration " + data);
        if (!READ) NbtIo.write(data, DATA);
        else {
            if (!data.equals(NbtIo.read(DATA))) throw new IOException("player changed on migration");
            if (!snapshot.contains("events") || BestiaryGoals.claim(p, 1, false) || BestiaryGoals.claim(p, 28, false)
                || !BestiaryGoals.claim(p, 9, false) || BestiaryGoals.claim(p, 9, false)
                || p.experienceLevel != data.getInt("levels") + 5 || inv.countItem(Items.GUNPOWDER) != 16)
                throw new IOException("payment history changed");
            System.out.println("ECON PASS migrated player, old advancement progress and one pending payment");
        }
    }
}
