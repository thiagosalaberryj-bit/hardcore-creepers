package ar.hardcorecreepers.core;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

record EventLab(WorldEvent event, EventLabSite.Terrain terrain, int day) {
    static int hearts(Balance profile) {
        return switch (profile) {
            case VANILLA -> 10;
            case ADVANCED -> 20;
            case HARDCORE, CUSTOM -> 30;
        };
    }

    static void chooseProfile(ServerPlayer player, Balance profile) {
        if (!player.isAlive()) return;
        // Use the same world save, configuration sync and owner check as the normal profile screen.
        player.server.getCommands().performPrefixedCommand(player.createCommandSourceStack(),
            "hc5 perfil " + profile.id());
        if (BestiaryGoals.settings().balance == profile) restoreHealth(player);
    }

    static void restoreHealth(ServerPlayer player) {
        if (!player.isAlive()) return;
        var health = player.getAttribute(Attributes.MAX_HEALTH);
        if (health == null) return;
        // Replace the base just like the explosion lab, preserving modifiers from other mods.
        health.setBaseValue(2 * hearts(BestiaryGoals.settings().balance));
        player.setHealth(player.getMaxHealth());
    }

    static void stop(ServerPlayer player) {
        WorldEvents.stop(player.server);
        EventLabDay.restore(player.server);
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

        if (day < 1 || day > EventLabDay.MAX) return fail(player, "Día de prueba inválido.");
        var available = profiles.events.available(day, profiles);
        if (!available.contains(event)) {
            int first = EventLabDay.firstDay(d -> profiles.events.available(d, profiles).contains(event));
            return fail(player, first == 0 ? "Revisá los eventos y variantes habilitados en el TOML."
                : "Este evento se habilita el día " + first + ".");
        }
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
        EventLabDay.begin(server, day, time);
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(true, server);

        var state = WorldEvents.get(server);
        var host = new EventCalendar.Visitor(player.getUUID(), pos.getX(), pos.getY(), pos.getZ(),
            event, anchor.getX(), anchor.getY(), anchor.getZ());
        var window = new EventCalendar.Window(day, time, true, available, profiles.events.schedule());
        var notice = state.natural.begin(event, host, window, List.of(host));
        state.data.getCompound("episode").putBoolean("manualEncounter", true);
        state.setDirty();
        WorldEvents.send(server, notice);
        int cap = Math.min(profiles.balance.cap, profiles.difficultyCap.get());
        int points = Growth.points(day, profiles.balance.rate, cap);
        player.sendSystemMessage(Component.literal("Día " + day + " · Dificultad " + points + "/" + cap
            + " · " + kit.label + (Core.read(board, "#growth_damage", 1) == 0 ? " · Daño progresivo desactivado" : "")));
        return true;
    }

    private static boolean fail(ServerPlayer player, String reason) {
        player.sendSystemMessage(Component.literal(reason));
        return false;
    }
}
