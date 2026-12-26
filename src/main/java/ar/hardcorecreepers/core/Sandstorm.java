package ar.hardcorecreepers.core;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;

/** Only a live local episode changes the world. The operator's calendar simulator stays harmless. */
final class Sandstorm {
    private record Vortex(UUID source, Vec3 pos, long expires, Set<UUID> crossed, Set<UUID> hit) {}
    private final List<Vortex> vortices = new java.util.ArrayList<>();

    static boolean active(ServerLevel level, BlockPos pos) {
        return WorldEvents.localAt(level, pos) == WorldEvent.SAND;
    }

    static void tornado(ServerLevel level, Creeper c) { effect(level, c, Wind.TWISTER); }
    static void cloud(ServerLevel level, Creeper c) { effect(level, c, Wind.SMOKE); }

    private static void effect(ServerLevel level, Creeper c, int kind) {
        if (!c.getTags().contains("hc5_ready") || c.getTags().contains("hc4_blast")
            || c.getTags().contains("hc5_ai_demo") || !active(level, c.blockPosition())) return;
        Wind.effect(level, c.position(), kind);
        if (kind == Wind.TWISTER) {
            level.playSound(null,c.blockPosition(),EventSounds.BREEZE_WHIRL,SoundSource.HOSTILE,1.1f,.85f);
            var wind = WorldEvents.get(level.getServer()).sand;
            wind.vortices.add(new Vortex(c.getUUID(), c.position(), level.getGameTime()+45, new HashSet<>(), new HashSet<>()));
        }
    }

    void gusts(ServerLevel level, EventCalendar clock) {
        if (vortices.isEmpty()) return;
        vortices.removeIf(v -> v.expires <= level.getGameTime() || clock.current() != WorldEvent.SAND);
        for (var v : vortices) if (v.expires-level.getGameTime()==23)
            level.playSound(null,BlockPos.containing(v.pos),EventSounds.BREEZE_WHIRL,SoundSource.HOSTILE,.62f,1.05f);
        for (var v : vortices) for (var p : level.players()) {
            if (!p.isAlive() || p.isSpectator() || p.isCreative() || p.isPassenger() || !active(level, p.blockPosition())) continue;
            var d = p.position().subtract(v.pos);
            if (d.y < -.5 || d.y > 2.5 || d.horizontalDistanceSqr() > 1.45*1.45 || v.crossed.contains(p.getUUID())) continue;
            if (level.clip(new net.minecraft.world.level.ClipContext(v.pos.add(0,1,0), p.getEyePosition(),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p))
                .getType() != net.minecraft.world.phys.HitResult.Type.MISS) continue;
            v.crossed.add(p.getUUID());
            var tangent = new Vec3(-d.z,0,d.x).normalize().scale(.18);
            p.push(tangent.x,0,tangent.z);
            p.hurtMarked = true;
        }
    }

    void struck(Creeper c, UUID player) {
        for (var v : vortices) if (v.source.equals(c.getUUID())) v.hit.add(player);
    }

    static void landed(ServerLevel level, Creeper c) {
        var world = WorldEvents.get(level.getServer());
        for (var v : world.sand.vortices) {
            if (!v.source.equals(c.getUUID()) || v.expires <= level.getGameTime()) continue;
            for (var p : level.players()) {
                if (v.crossed.contains(p.getUUID()) && !v.hit.contains(p.getUUID()) && p.isAlive()
                    && p.distanceToSqr(c) >= 4 && BestiaryGoals.eligible(p) && active(level, p.blockPosition()))
                    world.natural.markSecret(p.getUUID(), EventGoal.VORTEX);
            }
        }
    }

    void stop() { vortices.clear(); }
}
