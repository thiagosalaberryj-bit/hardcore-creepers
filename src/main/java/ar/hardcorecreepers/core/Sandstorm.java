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
    private record Vortex(UUID source, long episode, Vec3 pos, long expires, Set<UUID> crossed, Set<UUID> hit) {
        // A jump downhill can outlast the wind. Keep only unresolved crossings for that flight.
        boolean pending(ServerLevel level) {
            return !crossed.isEmpty() && level.getEntity(source) instanceof Creeper c && c.isAlive()
                && c instanceof Kamikaze.View view && view.hc5$airborne();
        }
    }
    private final List<Vortex> vortices = new java.util.ArrayList<>();

    static boolean active(ServerLevel level, BlockPos pos) {
        return WorldEvents.localAt(level, pos) == WorldEvent.SAND;
    }

    static boolean empowered(ServerLevel level, Creeper c) {
        var tags = c.getTags();
        return tags.contains("hc5_ready") && !tags.contains("hc4_blast") && !tags.contains("hc5_ai_demo")
            && active(level, c.blockPosition());
    }

    static void tornado(ServerLevel level, Creeper c) {
        if (!empowered(level, c)) return;
        Wind.effect(level, c.position(), Wind.TWISTER);
        level.playSound(null,c.blockPosition(),EventSounds.BREEZE_WHIRL,SoundSource.HOSTILE,1.1f,.85f);
        var world = WorldEvents.get(level.getServer());
        world.sand.vortices.add(new Vortex(c.getUUID(), world.natural.serial(), c.position(),
            level.getGameTime()+Wind.TWISTER_TICKS, new HashSet<>(), new HashSet<>()));
    }

    void gusts(ServerLevel level, EventCalendar clock) {
        if (vortices.isEmpty()) return;
        long now = level.getGameTime();
        vortices.removeIf(v -> clock.current() != WorldEvent.SAND || v.episode != clock.serial()
            || (v.expires <= now && !v.pending(level)));
        for (var v : vortices) {
            if (v.expires <= now) continue;
            if (v.expires-now==Wind.TWISTER_TICKS/2)
                level.playSound(null,BlockPos.containing(v.pos),EventSounds.BREEZE_WHIRL,SoundSource.HOSTILE,.62f,1.05f);
            push(level, v);
        }
    }

    private static void push(ServerLevel level, Vortex v) {
        for (var p : level.players()) {
            if (!p.isAlive() || p.isSpectator() || p.isCreative() || p.isPassenger() || !active(level, p.blockPosition())) continue;
            var d = p.position().subtract(v.pos);
            if (d.y < -.5 || d.y > 2.5 || d.horizontalDistanceSqr() > 1.45*1.45 || v.crossed.contains(p.getUUID())) continue;
            if (level.clip(new net.minecraft.world.level.ClipContext(v.pos.add(0,1,0), p.getEyePosition(),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p))
                .getType() != net.minecraft.world.phys.HitResult.Type.MISS) continue;
            v.crossed.add(p.getUUID());
            p.setDeltaMovement(launch(p.getDeltaMovement()));
            p.hurtMarked = true;
        }
    }

    // One impulse per crossing. Overlapping funnels cannot stack their launch speeds.
    static Vec3 launch(Vec3 velocity) {
        return new Vec3(velocity.x, Math.max(.86, velocity.y), velocity.z);
    }

    void struck(Creeper c, UUID player) {
        for (var v : vortices) if (v.source.equals(c.getUUID())) v.hit.add(player);
    }

    static void landed(ServerLevel level, Creeper c) {
        var world = WorldEvents.get(level.getServer());
        for (var v : world.sand.vortices) {
            if (!v.source.equals(c.getUUID()) || v.episode != world.natural.serial()) continue;
            for (var p : level.players()) {
                if (v.crossed.contains(p.getUUID()) && !v.hit.contains(p.getUUID()) && p.isAlive()
                    && p.distanceToSqr(c) >= 4 && BestiaryGoals.eligible(p) && active(level, p.blockPosition()))
                    world.natural.markSecret(p.getUUID(), EventGoal.VORTEX);
            }
        }
    }

    void stop() { vortices.clear(); }
}
