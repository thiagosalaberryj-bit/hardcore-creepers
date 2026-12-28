package ar.hardcorecreepers.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.minecraft.world.level.block.BedBlock;
import ar.hardcorecreepers.core.EventCalendar.Visitor;
import ar.hardcorecreepers.core.EventCalendar.Window;

/** Overworld-owned state. No test instance, cached movement or references to players are serialized. */
final class WorldEvents extends SavedData {
    private static final Factory<WorldEvents> FACTORY = new Factory<>(
        () -> new WorldEvents(new CompoundTag()), (tag, registries) -> new WorldEvents(tag.getCompound("calendar")));
    final CompoundTag data;
    final HorizonField horizon = new HorizonField();
    final EternalStorm storm = new EternalStorm();
    final CollapseLightning lightning = new CollapseLightning();
    private final EventReinforcements reinforcements = new EventReinforcements();
    private final Map<ServerPlayer, Vec3> pulls = new HashMap<>();

    void pull(ServerPlayer player, Vec3 velocity) {
        pulls.merge(player, velocity, (a,b) -> a.lengthSqr() >= b.lengthSqr() ? a : b);
    }

    private void applyPulls() {
        pulls.forEach((player, velocity) -> {
            if (player.isAlive() && player.level().dimension() == Level.OVERWORLD && !player.isRemoved()) {
                player.push(velocity.x, velocity.y, velocity.z);
                player.hurtMarked = true;
            }
        });
        pulls.clear();
    }
    final EventCalendar natural;
    final Sandstorm sand = new Sandstorm();
    private final Map<UUID, EventActivity> samples = new HashMap<>();
    private EventCalendar lab;

    private WorldEvents(CompoundTag data) {
        this.data = data;
        if (EventCalendar.migrate(data)) setDirty();
        natural = new EventCalendar(data, new Random(), false);
    }

    static WorldEvents get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, "hc5core_events");
    }

    // The integrated server restarts its 20-tick sample interval at login. A save made
    // between samples must not turn that partial second into an apparent time skip.
    static void resume(MinecraftServer server) {
        var state=get(server);
        var event = state.natural.current();
        if (event == null) return;
        var ep=state.data.getCompound("episode");
        if (event == WorldEvent.COLLAPSE && state.natural.records() && !state.natural.collapseLive()) {
            state.natural.cancel();
            state.setDirty();
            return;
        }
        long now=server.overworld().getDayTime(), delta=now-ep.getLong("clock");
        if (delta>0 && delta<=20) {
            ep.putLong("clock",now);
            state.setDirty();
        }
    }

    static WorldEvent localAt(ServerLevel level, BlockPos pos) {
        return localAt(level,pos,false);
    }

    private static WorldEvent localAt(ServerLevel level, BlockPos pos, boolean includeWarning) {
        var local = level.dimension() == Level.OVERWORLD ? get(level.getServer()).natural
            .localAt(pos.getX(), pos.getY(), pos.getZ(),includeWarning) : null;
        if (local!=null && local.followsBiome() && !EventActivity.continues(local,level,pos)) return null;
        return local == WorldEvent.DEPTHS && !EventActivity.cave(level, pos) ? null : local;
    }

    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("calendar", data.copy());
        return tag;
    }

    static void register(IEventBus bus, VariantProfiles profiles) {
        StormChain.register(bus);
        bus.addListener(HorizonField::hit);
        bus.addListener(EventImpact::limitMitigation);
        GravityMastery.register(bus);
        bus.addListener((net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent event) -> {
            var p = event.getEntity();
            var clock=get(p.server).natural;
            var eventType=clock.current();
            if (p.serverLevel()==p.server.overworld() && eventType!=null
                && (!eventType.followsBiome() || EventActivity.continues(eventType,p.serverLevel(),p.blockPosition()))
                && clock.blocksSleep(p.getBlockX(), p.getBlockY(), p.getBlockZ()))
                event.setProblem(net.minecraft.world.entity.player.Player.BedSleepingProblem.NOT_POSSIBLE_NOW);
        });
        bus.addListener((ServerTickEvent.Post e) -> get(e.getServer()).applyPulls());
        bus.addListener((RegisterCommandsEvent event) -> commands(event, profiles));
        bus.addListener((MobSpawnEvent.PositionCheck event) -> {
            var mob = event.getEntity();
            if (event.getSpawnType() != MobSpawnType.NATURAL || !(mob.level() instanceof ServerLevel level)
                || level.dimension() != Level.OVERWORLD || mob.getType().getCategory() != net.minecraft.world.entity.MobCategory.MONSTER) return;
            var clock = get(level.getServer()).natural;
            if (clock.current() == WorldEvent.HORIZON) {
                if (!EventReinforcements.allowHorizonSpawn(level, mob, clock.combat() == WorldEvent.HORIZON,
                        profiles.events.forEvent(WorldEvent.HORIZON)))
                    event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
                return;
            }
            var local=localAt(level,mob.blockPosition());
            if (local==null) return;
            if (!EventReinforcements.allowRegionalSpawn(level,mob,local)) {
                event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
                return;
            }
            if (!(mob instanceof Creeper c) || local!=WorldEvent.SAND) return;
            // Do not leave a vanilla creeper behind where neither storm variant is allowed or fits.
            var source=c.createCommandSourceStack();
            var odds=profiles.localChances(source,Progression.day(level.getScoreboard()),SpawnWeights.Context.at(source),false);
            if (odds[3]+odds[5]==0) event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        });
        bus.addListener(EventPriority.LOWEST, WorldEvents::death);
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer p) get(p.server).samples.remove(p.getUUID());
        });
        bus.addListener(EventPriority.LOWEST, (BlockEvent.EntityPlaceEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer p && p.level().dimension() == Level.OVERWORLD
                && event.getPlacedBlock().getBlock() instanceof BedBlock && profiles.events.enabled.get()) {
                var events = get(p.server);
                EventActivity.bind(events.natural.player(p.getUUID()), p.serverLevel(), event.getPos());
                events.setDirty();
            }
        });
    }

    private static void death(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        var state = get(p.server);
        if (state.lab != null) state.lab.died(p.getUUID());
        if (state.natural.current() != null) {
            state.natural.died(p.getUUID());
            state.setDirty();
        }
    }

    private static Window window(MinecraftServer server, VariantProfiles profiles) {
        var level = server.overworld();
        int day = Core.read(server.getScoreboard(), "#calendar_day", 1);
        return new Window(day, level.getDayTime(), level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT),
            profiles.events.available(day, profiles), profiles.events.schedule());
    }

    private static boolean enabled(MinecraftServer server, VariantProfiles profiles) {
        var board = server.getScoreboard();
        return profiles.events.enabled.get() && Core.read(board, "#enabled", 1) == 1
            && Core.read(board, "#lab", 0) != 1 && Core.read(board, "#override", -1) < 0;
    }

    static void tick(MinecraftServer server, VariantProfiles profiles) {
        var state = get(server);
        state.sand.gusts(server.overworld(), state.natural);
        state.storm.tick(server.overworld(), state.natural);
        state.lightning.tick(server.overworld(), state.natural);
        state.horizon.tick(server.overworld(), state.natural);
        if (server.getTickCount() % 20 != 0) return;
        if (state.lab != null) {
            var result = state.lab.step(window(server, profiles), testPlayers(server));
            send(server, result, true);
            if (state.lab.current() == null) state.lab = null;
            return;
        }
        if (!enabled(server, profiles)) {
            state.samples.clear();
            if (state.natural.current() != null) {
                send(server, state.natural.cancel(), false);
                state.collapseSky(server);
                state.stopLocal(server);
                state.setDirty();
            }
            return;
        }
        // Keep sampling an active episode until its empty-area grace expires.
        // Otherwise the next login looks like a time skip, even after two seconds.
        if (server.getPlayerList().getPlayers().isEmpty() && state.natural.current() == null) return;
        var activity = profiles.events.activity();
        List<Visitor> visitors = new ArrayList<>();
        for (var p : server.getPlayerList().getPlayers()) {
            if (p.serverLevel() != server.overworld() || !p.isAlive() || p.isSleeping() || p instanceof FakePlayer
                || p.gameMode.getGameModeForPlayer() != GameType.SURVIVAL) {
                state.samples.remove(p.getUUID());
                continue;
            }
            var sample = state.samples.computeIfAbsent(p.getUUID(), ignored -> new EventActivity());
            var visitor = sample.sample(p, state.natural.player(p.getUUID()), activity);
            if (visitor != null && (state.natural.current() != WorldEvent.DEPTHS ||
                EventActivity.cave(p.serverLevel(), p.blockPosition()))) visitors.add(visitor);
        }
        var active=state.natural.current();
        if (active!=null && active.followsBiome()) {
            visitors.removeIf(v -> !EventActivity.continues(active,server.overworld(),new BlockPos(v.x(),v.y(),v.z())));
            state.natural.followBiome(visitors);
        }
        send(server, state.natural.step(window(server, profiles), visitors), false);
        state.collapseSky(server);
        state.horizonSky(server);
        state.localWeather(server);
        state.reinforcements.tick(server, state.natural, profiles, visitors);
        state.setDirty();
    }

    private boolean showingCollapse;
    private void collapseSky(MinecraftServer server) {
        boolean active=natural.collapseLive();
        if(!active && !showingCollapse) return;
        showingCollapse=active;
        var timing=active ? new Vec3(natural.elapsed(),natural.warning(),natural.remaining()) : Vec3.ZERO;
        for(var p:server.overworld().players()) Wind.signal(p,Wind.COLLAPSE_SKY,active ? 1 : 0,timing);
    }

    private boolean showingHorizon;

    private void horizonSky(MinecraftServer server) {
        int phase = natural.horizonPhase();
        if (phase == 0 && !showingHorizon) {
            if (natural.collapseLive() && natural.combat()!=null) horizon.collapse(server.overworld(),natural);
            return;
        }
        showingHorizon = phase != 0;
        int left = natural.horizonPhaseRemaining();
        int length = natural.horizonPhaseLength();
        horizon.step(server.overworld(), natural, phase, length - left, length);
        for (var p : server.overworld().players())
            Wind.signal(p, Wind.HORIZON, phase, new Vec3(left, length, natural.remaining()));
    }

    private final Map<UUID, WorldEvent> audience = new HashMap<>();

    private static void weather(ServerPlayer p, WorldEvent e, int remaining) {
        if (remaining==0) Wind.regionalScore(p,e,-1,0);
        if (e == WorldEvent.FOREST) Wind.forest(p, remaining);
        else if (e == WorldEvent.MIST) Wind.mist(p, remaining);
        else if (e == WorldEvent.DEPTHS) Wind.signal(p, Wind.DEPTHS, remaining, Vec3.ZERO);
        else if (e == WorldEvent.VISITORS) Wind.visitors(p, remaining);
        else Wind.weather(p, remaining);
    }

    void stopLocal(MinecraftServer server) {
        if (showingHorizon && natural.current() == null) horizonSky(server);
        if (showingCollapse && natural.current() == null) collapseSky(server);
        sand.stop();
        audience.forEach((id, e) -> {
            var p = server.getPlayerList().getPlayer(id);
            if (p != null) weather(p,e,0);
        });
        audience.clear();
    }

    private void localWeather(MinecraftServer server) {
        var current = natural.current();
        if (current == null || current.global()) {
            if (!audience.isEmpty()) stopLocal(server);
            return;
        }
        for (var p : server.getPlayerList().getPlayers()) {
            var local = p.isAlive() ? localAt(p.serverLevel(), p.blockPosition(),true) : null;
            if (local != null) {
                audience.put(p.getUUID(), local);
                Wind.regionalScore(p,local,natural.regionalOffset(),natural.serial());
                if (data.getCompound("episode").getInt("elapsed")>=0) weather(p,local,natural.remaining());
            } else {
                var old = audience.remove(p.getUUID());
                if (old == null) continue;
                weather(p,old,0);
                p.sendSystemMessage(text(old.id()+"Exit"));
            }
        }
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("hc5core.events." + key, args);
    }

    static void send(MinecraftServer server, EventCalendar.Notice result, boolean test) {
        if (result == null) return;
        for (var p : server.getPlayerList().getPlayers()) {
            if (!result.audience().contains(p.getUUID())) continue;
            var action = result.winners().contains(p.getUUID()) ? "won" : result.phase();
            var message = text(action, text(result.event().id()));
            p.sendSystemMessage(test ? text("test", message) : message);
            if (!test && action.equals("won")) EventGoal.sync(p, BestiaryGoals.settings());
            if (!test && get(server).natural.records() && action.equals("start")) p.sendSystemMessage(text("painting"));
            if (!test && result.event()==WorldEvent.COLLAPSE && action.equals("warning"))
                p.sendSystemMessage(text("collapseTip"));
            if (!test && result.event() == WorldEvent.HORIZON) {
                if (action.equals("warning")) p.sendSystemMessage(text("horizonTip"));
                if (action.equals("won")) {
                    p.sendSystemMessage(text("horizonWon"));
                }
            }
            if (!test && result.event()==WorldEvent.STORM && action.equals("won")) {
                p.sendSystemMessage(text("stormWon"));
            }
            if (!test && result.event() == WorldEvent.DEPTHS) {
                if (action.equals("start")) p.sendSystemMessage(text("depthsTip"));
                if (action.equals("won") && get(server).natural.player(p.getUUID()).getInt("learned_depths") > 0)
                    p.sendSystemMessage(text("threadWon"));
            }
            if (!test && result.event() == WorldEvent.SAND) {
                if (action.equals("start")) p.sendSystemMessage(text("sandTip"));
                if (action.equals("won") && get(server).natural.player(p.getUUID()).getInt("learned_sand") > 0)
                    p.sendSystemMessage(text("galeWon"));
            }
            if (!test && result.event() == WorldEvent.FOREST && get(server).data.getCompound("episode").getBoolean("shadowForest")
                && action.equals("start")) p.sendSystemMessage(text("forestTip"));
            if (!test && result.event() == WorldEvent.FOREST && action.equals("won")
                && get(server).natural.player(p.getUUID()).getInt("learned_forest") > 0) p.sendSystemMessage(text("strideWon"));
            if (!test && result.event() == WorldEvent.MIST) {
                if (action.equals("start")) p.sendSystemMessage(text("mistTip"));
                if (action.equals("won") && get(server).natural.player(p.getUUID()).getInt("learned_mist") > 0)
                    p.sendSystemMessage(text("trailWon"));
            }
            if (!test && result.event() == WorldEvent.VISITORS) {
                if (action.equals("start")) p.sendSystemMessage(text("visitorsTip"));
                if (action.equals("won") && get(server).natural.player(p.getUUID()).getInt("learned_visitors") > 0)
                    p.sendSystemMessage(text("veilWon"));
            }
        }
    }

    private static Visitor visitor(ServerPlayer p) {
        return new Visitor(p.getUUID(), p.getBlockX(), p.getBlockY(), p.getBlockZ(), null);
    }

    private static List<Visitor> testPlayers(MinecraftServer server) {
        return server.overworld().players().stream().filter(p -> p.isAlive() && !p.isSpectator())
            .map(WorldEvents::visitor).toList();
    }

    private static void commands(RegisterCommandsEvent event, VariantProfiles profiles) {
        var root = Commands.literal("hc5_events").requires(s -> s.hasPermission(2));
        root.then(Commands.literal("status").executes(ctx -> {
            var s = ctx.getSource();
            var state = get(s.getServer());
            var clock = state.lab == null ? state.natural : state.lab;
            var e = clock.current();
            var active = e == null ? text("none") : text("running", text(e.id()), clock.remaining());
            var msg = text("status", window(s.getServer(), profiles).day(), state.natural.due(),
                state.lab != null ? text("test", active) : active, enabled(s.getServer(), profiles));
            s.sendSuccess(() -> msg, false);
            if (s.getEntity() instanceof ServerPlayer p) {
                var tag = state.data.getCompound("players").getCompound(p.getUUID().toString());
                s.sendSuccess(() -> text("meters", tag.getInt("home"), tag.getInt("travel"),
                    tag.getInt("walked") / 100, tag.getInt("cave"), tag.getCompound("wins").size()), false);
            }
            return 1;
        }));
        root.then(Commands.literal("stop").executes(ctx -> {
            var server = ctx.getSource().getServer();
            var state = get(server);
            boolean test = state.lab != null;
            var notice = (test ? state.lab : state.natural).cancel();
            if (notice == null) return 0;
            send(server, notice, test);
            if (test) state.lab = null;
            else {
                state.stopLocal(server);
                state.setDirty();
            }
            return 1;
        }));
        var test = Commands.literal("test");
        for (var type : WorldEvent.values()) {
            test.then(Commands.literal(type.id()).executes(ctx -> {
                var p = ctx.getSource().getPlayerOrException();
                var state = get(p.server);
                if (p.serverLevel() != p.server.overworld() || p.isSpectator() || state.lab != null
                    || state.natural.current() != null || enabled(p.server, profiles)) {
                    ctx.getSource().sendFailure(text("busy"));
                    return 0;
                }
                state.lab = new EventCalendar(new CompoundTag(), new Random(), true);
                send(p.server, state.lab.force(type, visitor(p), window(p.server, profiles), testPlayers(p.server)), true);
                return 1;
            }));
        }
        event.getDispatcher().register(root.then(test));
    }
}
