package ar.hardcorecreepers.core;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import static ar.hardcorecreepers.core.WorldEvent.HORIZON;

/** Full survival night. Only the starting kit, hour and choice of encounter are scripted. */
final class HorizonSurvival {
    private static final long DUSK = 26L * WorldDays.LENGTH + 12000;
    private static volatile boolean ready;

    static void tick(Minecraft mc, MinecraftServer server, int ticks) {
        if (ticks == 30) server.execute(() -> prepare(server));
        if (!ready) return;
        if (HorizonFilm.enabled()) {
            HorizonFilm.tick(mc,server,ticks);
            return;
        }
        if (ticks == 80) {
            mc.getWindow().setTitle("Hardcore Creepers · Supervivencia · J eventos · K iniciar · O ajustes");
            server.execute(() -> {
                var p = server.getPlayerList().getPlayers().getFirst();
                SurvivalMenu.help(p);
                p.sendSystemMessage(Component.literal("§7Duración completa · Apariciones naturales · 32 perlas de Ender"));
                System.out.println("HORIZON SURVIVAL ready day=" + Progression.day(server.getScoreboard())
                    + " time=" + server.overworld().getDayTime() + " mode=" + p.gameMode.getGameModeForPlayer()
                    + " natural=" + server.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
                    + " health=" + p.getHealth() + " pearls=" + p.getInventory().countItem(Items.ENDER_PEARL)
                    + " armor=" + p.getInventory().armor + " pos=" + p.blockPosition()
                    + " biome=" + p.serverLevel().getBiome(p.blockPosition()).unwrapKey()
                    + " sky=" + p.serverLevel().canSeeSky(p.blockPosition()));
            });
        }
        if (Boolean.getBoolean("hc5core.horizonSpawnCheck")) {
            if (ticks==250) SandLab.capture(mc,"horizon-tear");
            if (ticks==310) SandLab.capture(mc,"horizon-branches");
            if (ticks==347) SandLab.capture(mc,"horizon-break");
            if (ticks==352) SandLab.capture(mc,"horizon-spread");
            if (ticks==365) SandLab.capture(mc,"horizon-edge");
            if (ticks==490) SandLab.capture(mc,"horizon-first");
            if (ticks==510) mc.player.setYRot(90);
            if (ticks==550) SandLab.capture(mc,"horizon-west");
            if (ticks==620) mc.player.setYRot(180);
            if (ticks==660) SandLab.capture(mc,"horizon-streams");
            if (ticks==720) mc.player.setYRot(0);
            if (ticks==1015) SandLab.capture(mc,"horizon-lift");
            if (ticks==1160) mc.player.setXRot(12);
            if (ticks==1260) SandLab.capture(mc,"horizon-wells");
            if (ticks==1300) mc.player.setXRot(-26);
            if (ticks==1515) SandLab.capture(mc,"horizon-collapse");
            if (ticks==1580) SandLab.capture(mc,"horizon-release");
            if (ticks==1700) SandLab.capture(mc,"horizon-dawn");
            if (ticks == 400) SandLab.capture(mc,"horizon-opening");
            if (ticks == 850) SandLab.capture(mc,"horizon-night");
            if (ticks == 90 || ticks >= 900 && ticks % 100 == 0)
                server.execute(() -> checkSpawns(server,ticks));
            if (ticks > 1740) mc.stop();
            return;
        }
        SurvivalMenu.tick(mc,server,ticks);
    }

    private static void checkSpawns(MinecraftServer server,int ticks) {
        var level = server.overworld();
        var p = level.players().getFirst();
        var state = WorldEvents.get(server);
        if (ticks == 90) {
            start(server);
            return;
        }
        if (ticks == 900 || ticks==1100 || ticks==1300) {
            // Visit the first attack, wells and final shocks without changing production phase lengths.
            int second=ticks==900 ? 117 : ticks==1100 ? 337 : 582;
            var ep = state.data.getCompound("episode");
            level.setDayTime(DUSK + second*20L);
            ep.putLong("clock",level.getDayTime());
            ep.putInt("elapsed",second-120);
            SandLab.command(server,"effect give @a resistance 30 4 true");
            return;
        }
        int regular = 0, natural = 0, extra = 0, deep = 0;
        for (var mob : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(128))) {
            if (mob.getType().getCategory() != net.minecraft.world.entity.MobCategory.MONSTER || !mob.isAlive()) continue;
            if (!mob.getTags().contains("hc4_singularidad")) { regular++; continue; }
            if (mob.getPersistentData().contains("hc5core:horizon")) extra++; else natural++;
            if (!EventReinforcements.nearSurface(level,mob.blockPosition(),20)) {
                deep++;
                System.out.println("HORIZON DEPTH pos="+mob.blockPosition()+" ticks="+mob.tickCount);
            }
        }
        System.out.println("HORIZON POPULATION tick="+ticks+" phase="+state.natural.horizonPhase()
            +" ordinary="+regular+" natural="+natural+" extra="+extra+" deep="+deep);
    }

    private static void prepare(MinecraftServer server) {
        var p = server.getPlayerList().getPlayers().getFirst();
        SandLab.command(server,"gamerule doDaylightCycle false");
        SandLab.command(server,"gamerule doMobSpawning true");
        Core.write(server.getScoreboard(),"#calendar_day",27);
        server.overworld().setDayTime(DUSK - 1000);
        StormSurvival.chooseStart(p,true);
        StormSurvival.equip(p);
        ready = true;
    }

    static void start(MinecraftServer server) {
        var p = server.getPlayerList().getPlayers().getFirst();
        var level = server.overworld();
        var state = WorldEvents.get(server);
        if (state.natural.current() != null || p.serverLevel() != level || !p.isAlive()) return;
        long days = Math.max(0, Math.ceilDiv(level.getDayTime() - DUSK, WorldDays.LENGTH));
        long dusk = DUSK + days * WorldDays.LENGTH;
        level.setDayTime(dusk);
        SandLab.command(server,"gamerule doDaylightCycle true");
        p.resetLastActionTime();
        var host = new EventCalendar.Visitor(p.getUUID(),p.getBlockX(),p.getBlockY(),p.getBlockZ(),null);
        // Use the production defaults, including the full warning, without rewriting the user's TOML.
        var night = new EventCalendar.Window(Progression.day(server.getScoreboard()),dusk,true,
            level.getMoonPhase()==0,EnumSet.of(HORIZON));
        WorldEvents.send(server,state.natural.begin(HORIZON,host,night,List.of(host)),false);
        SurvivalMenu.started();
        state.setDirty();
        System.out.println("HORIZON SURVIVAL started seconds=" + state.natural.remaining());
    }
}
