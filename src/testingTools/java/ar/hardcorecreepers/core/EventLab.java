package ar.hardcorecreepers.core;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

record EventLab(WorldEvent event, EventLabSite.Terrain terrain) {
    static void stop(ServerPlayer player) {
        var state = WorldEvents.get(player.server);
        WorldEvents.send(player.server, state.natural.cancel());
        state.stopLocal(player.server);
        state.setDirty();
    }

    boolean start(ServerPlayer player, EventLabKit kit) {
        var server = player.server;
        var level = server.overworld();
        if (player.serverLevel() != level || !player.isAlive() || player.isSleeping()
            || player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL)
            return fail(player, "Entrá en supervivencia en el mundo normal.");
        var profiles = BestiaryGoals.settings();
        var board = server.getScoreboard();
        if (board.getObjective(Core.SYSTEM) == null || !profiles.events.enabled.get() || Core.read(board, "#enabled", 1) != 1
            || Core.read(board, "#lab", 0) == 1 || Core.read(board, "#override", -1) >= 0)
            return fail(player, "Activá el calendario automático y salí del laboratorio de explosiones.");

        int day = Math.max(50, Progression.day(board));
        for (var type : WorldEvent.values()) for (var id : type.variants())
            day = Math.max(day, profiles.unlock(id) + (type.legendary() ? 3 : 0));
        var available = profiles.events.available(day, profiles);
        if (!available.contains(event)) return fail(player, "Revisá los eventos y variantes habilitados en el TOML.");
        player.sendSystemMessage(Component.literal("Buscando terreno para ").append(
            Component.translatable("hc5core.events." + event.id())).append("…"));
        var site = EventLabSite.locate(level, event, terrain);
        if (site == null) return fail(player, "Sin destino seguro. Probá otro bioma o mundo.");
        if (!kit.equip(player)) return fail(player, "Falta espacio para el kit. Conservás el inventario y el evento.");

        stop(player);
        var pos = site.feet();
        var anchor = site.anchor();
        player.stopRiding();
        player.connection.teleport(pos.getX() + .5, pos.getY(), pos.getZ() + .5, 0, event.global() ? -18 : 0);
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0;
        player.resetLastActionTime();
        long time = level.getDayTime() / WorldDays.LENGTH * WorldDays.LENGTH + (event.nightOnly() ? 12000 : 0);
        level.setDayTime(time);
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(true, server);
        Core.write(board, "#calendar_day", day);
        Core.write(board, "#progress_ticks", Math.max(Core.read(board, "#progress_ticks", 0), (day-1)*WorldDays.LENGTH));

        var state = WorldEvents.get(server);
        var host = new EventCalendar.Visitor(player.getUUID(), pos.getX(), pos.getY(), pos.getZ(),
            event, anchor.getX(), anchor.getY(), anchor.getZ());
        var window = new EventCalendar.Window(day, time, true, available, profiles.events.schedule());
        var notice = state.natural.begin(event, host, window, List.of(host));
        state.data.getCompound("episode").putBoolean("manualEncounter", true);
        state.setDirty();
        WorldEvents.send(server, notice);
        player.sendSystemMessage(Component.literal("Kit · " + kit.label + "   |   J Elegir   K Repetir"));
        return true;
    }

    private static boolean fail(ServerPlayer player, String reason) {
        player.sendSystemMessage(Component.literal(reason));
        return false;
    }
}
