package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.client.ProfileScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

/** Only touches the new flat world created by this launch. */
@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class DebutLab {
    private static final String NAME = "Fase 1 - " + System.currentTimeMillis();
    private static final KeyMapping NEXT = new KeyMapping("Siguiente estreno", GLFW.GLFW_KEY_J, "Hardcore Creepers");
    private static final int[] DAYS = {3,4,6,8,10,12,15,18,21,24,25};
    private static boolean launched;
    private static int ticks, index;

    @SubscribeEvent public static void keys(RegisterKeyMappingsEvent event) { event.register(NEXT); }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (!launched && mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
            launched = true;
            var settings = new LevelSettings(NAME, GameType.CREATIVE, false, Difficulty.NORMAL,
                true, new GameRules(), WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel(NAME, settings, new WorldOptions(1234L, false, false),
                r -> r.registryOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).createWorldDimensions(), mc.screen);
            return;
        }
        var server = mc.getSingleplayerServer();
        if (server == null || !NAME.equals(server.getWorldData().getLevelName()) || mc.player == null || mc.level == null) return;
        if (mc.screen instanceof ProfileScreen && ticks < 60) mc.setScreen(null);
        if (++ticks == 30) server.execute(() -> prepare(server));
        if (ticks == 90 || NEXT.consumeClick()) server.execute(() -> advance(server));
        if (ticks == 155) {
            int shown = 0, hidden = 0;
            for (var e : mc.level.entitiesForRendering()) if (e instanceof Creeper && e.getZ() > 5) {
                if (mc.shouldEntityAppearGlowing(e)) shown++;
                else hidden++;
            }
            var goal = mc.player.connection.getAdvancements().get(ResourceLocation.parse("hc5core:bestiary/goal_1"));
            int goals = 0;
            for (int id = 1; id <= 43; id++) {
                var entry = mc.player.connection.getAdvancements().get(ResourceLocation.parse("hc5core:bestiary/goal_" + id));
                if (entry != null) goals++;
            }
            System.out.println("DEBUTLAB bestiary objectives after crafting: " + goals + " (expected 40)");
            System.out.println("DEBUTLAB visible=" + shown + " hidden=" + hidden + " goal=" +
                (goal == null ? "missing" : goal.value().display().orElseThrow().getDescription().getString()));
        }
    }

    private static void command(MinecraftServer server, String cmd) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), cmd);
    }

    private static void prepare(MinecraftServer server) {
        command(server, "gamerule doMobSpawning false");
        command(server, "gamerule doDaylightCycle false");
        command(server, "hc5_profile advanced");
        command(server, "time set 1000");
        command(server, "tp @a 0.5 5 0.5 0 0");
        command(server, "fill -16 4 -8 16 4 23 minecraft:smooth_stone");
        command(server, "fill -2 5 6 2 8 6 minecraft:stone_bricks");
        command(server, "give @a hc5core:bestiary");
        command(server, "advancement grant @a only hc5core:bestiary/goal_1");
        for (int x : new int[]{-5,-1,1,5}) {
            command(server, "summon minecraft:creeper " + (x + .5) + " 5 10.5 {NoAI:1b,PersistenceRequired:1b,Tags:[\"debut_sample\"]}");
            command(server, "execute as @e[tag=debut_sample,tag=!hc4_managed] at @s run function hc4:variant/"
                + (x < 0 ? "cazador" : "kamikaze"));
        }
    }

    private static void advance(MinecraftServer server) {
        int day = DAYS[index++ % DAYS.length];
        var board = server.getScoreboard();
        Core.write(board, "#progress_ticks", (day - 1) * WorldDays.LENGTH);
        Core.write(board, "#calendar_day", day - 1);
        for (var p : server.getPlayerList().getPlayers())
            p.sendSystemMessage(Component.literal("Día " + day + " · J: siguiente estreno · L: logros · Clic derecho: bestiario"));
    }
}
