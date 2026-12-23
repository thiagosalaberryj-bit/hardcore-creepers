package ar.hardcorecreepers.core;

import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Higher priority than normal pursuit, below swimming and the vanilla fuse. */
public final class ForestTactics extends Goal {
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1,.69f,.08f),1.3f);
    private final Creeper mob;
    private UUID seen;
    private int sightTick, until, cooldown;
    private Vec3 last, aim;
    private Path flank;
    private boolean perch, launched;

    public ForestTactics(Creeper mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.LOOK,Flag.MOVE,Flag.JUMP));
    }

    private boolean active() {
        var tags = mob.getTags();
        return (tags.contains("hc4_acechador") || tags.contains("hc4_emboscador"))
            && !tags.contains("hc5_ai_demo") && !tags.contains("hc4_test")
            && !mob.isIgnited() && mob.getSwellDir() <= 0 && !mob.isPassenger() && !mob.isInWaterOrBubble()
            && !mob.isInLava() && mob.level() instanceof ServerLevel level
            && WorldEvents.localAt(level,mob.blockPosition()) == WorldEvent.FOREST && Core.tacticsEnabled(mob);
    }

    private boolean valid(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator() && !p.isCreative() && mob.canAttack(p)
            && WorldEvents.localAt(p.serverLevel(),p.blockPosition()) == WorldEvent.FOREST;
    }

    @Override public boolean canUse() {
        if (mob.tickCount < cooldown || !active()) {
            seen = null;
            return false;
        }
        perch = mob.getTags().contains("hc4_emboscador");
        if (perch) {
            if (!mob.onGround() || !mob.level().getBlockState(mob.blockPosition().below()).is(BlockTags.LEAVES)) return false;
            return mob.level().getNearestPlayer(mob.getX(),mob.getY(),mob.getZ(),36,
                p -> p instanceof ServerPlayer sp && valid(sp)) != null;
        }
        if (!(mob.getTarget() instanceof ServerPlayer p) || !valid(p)) {
            seen = null;
            return false;
        }
        if (mob.getSensing().hasLineOfSight(p)) {
            seen = p.getUUID();
            last = p.position();
            sightTick = mob.tickCount;
            return false;
        }
        if (!p.getUUID().equals(seen) || mob.tickCount-sightTick > 12 || !mob.onGround()) return false;
        seen = null;
        // Route around cover using the last visible position, never the hidden player's coordinates.
        var delta = last.subtract(mob.position()).multiply(1,0,1);
        if (delta.lengthSqr()<9 || delta.lengthSqr()>32*32) return false;
        var side = delta.normalize().yRot((mob.getId()%2==0 ? 1 : -1)*1.5707964f);
        for (int i : new int[]{3,-3,0}) {
            var dest = BlockPos.containing(last.add(side.scale(i)));
            if (!mob.level().hasChunkAt(dest) || !mob.isWithinRestriction(dest)) continue;
            var path = mob.getNavigation().createPath(dest,1,36);
            if (path == null || !path.canReach() || path.isDone()) continue;
            flank = path;
            return true;
        }
        return false;
    }

    @Override public void start() {
        mob.getNavigation().stop();
        until = mob.tickCount + (perch ? 400 : 40);
        if (!perch) mob.getNavigation().moveTo(flank,1.35);
    }

    @Override public boolean requiresUpdateEveryTick() { return true; }

    @Override public boolean canContinueToUse() {
        if (mob.tickCount>=until || !active()) return false;
        if (!perch) return mob.getTarget() instanceof ServerPlayer p && valid(p);
        if (launched) return !mob.onGround();
        return mob.onGround() && mob.hurtTime == 0 && mob.level().getBlockState(mob.blockPosition().below()).is(BlockTags.LEAVES);
    }

    @Override public void tick() {
        var level = (ServerLevel)mob.level();
        if (!perch) {
            if (mob.tickCount % 2 == 0)
                level.sendParticles(GOLD,mob.getX(),mob.getY(.45),mob.getZ(),5,.18,.18,.18,0);
            if (mob.getNavigation().isDone()) {
                if (mob.getTarget() instanceof ServerPlayer p && mob.hasLineOfSight(p)) mob.getNavigation().moveTo(p,1.35);
                else until = mob.tickCount;
            }
            return;
        }
        if (launched) return;
        if (aim == null) {
            if (mob.tickCount%4 != 0) return;
            var target = level.getNearestPlayer(mob.getX(),mob.getY(),mob.getZ(),12,
                p -> p instanceof ServerPlayer sp && valid(sp) && mob.getY()-sp.getY() >= 2
                    && mob.getY()-sp.getY() <= 10 && mob.hasLineOfSight(sp)
                    && trajectory(sp.position()) != null);
            if (target == null) return;
            mob.setTarget(target);
            aim = target.position();
            until = mob.tickCount+17;
            level.playSound(null,mob.blockPosition(),EventSounds.AZALEA_LEAVES_BREAK,SoundSource.HOSTILE,2f,.65f);
        }
        mob.getLookControl().setLookAt(aim.x,aim.y,aim.z);
        if ((until-mob.tickCount)%3 == 0) {
            var leaves = level.getBlockState(mob.blockPosition().below());
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,leaves),mob.getX(),mob.getY(),mob.getZ(),20,.75,.24,.75,.16);
            level.sendParticles(ParticleTypes.CHERRY_LEAVES,mob.getX(),mob.getY(),mob.getZ(),4,.55,.3,.55,.02);
        }
        if (until-mob.tickCount > 1) return;
        var impulse = trajectory(aim);
        if (impulse == null || !(mob.getTarget() instanceof ServerPlayer p) || !valid(p)) return;
        launched = true;
        mob.setOnGround(false);
        mob.setDeltaMovement(impulse);
        mob.hasImpulse = true;
        until = mob.tickCount+35;
        level.playSound(null,mob.blockPosition(),EventSounds.FOX_AGGRO,SoundSource.HOSTILE,.8f,.8f);
    }

    // Integrate the ordinary air drag and gravity, then check the whole body along the arc.
    private Vec3 trajectory(Vec3 dest) {
        var delta = dest.subtract(mob.position());
        if (delta.horizontalDistanceSqr()<2.25) return null;
        double dy=0, vy=.34, travel=0, speed=1;
        int ticks=0;
        while (dy>delta.y && ticks<26) {
            dy+=vy;
            vy=(vy-.08)*.98;
            travel+=speed;
            speed*=.91;
            ticks++;
        }
        if (ticks==0 || delta.horizontalDistance()>travel*1.1) return null;
        var launch = new Vec3(delta.x/travel,.34,delta.z/travel);
        var v = launch;
        var box = mob.getBoundingBox();
        for (int i=1; i<ticks; i++) {
            box = box.move(v);
            if (!mob.level().noCollision(mob,box)) return null;
            v = new Vec3(v.x*.91,(v.y-.08)*.98,v.z*.91);
        }
        return launch;
    }

    @Override public void stop() {
        cooldown = mob.tickCount+(perch ? 100 : 60);
        mob.getNavigation().stop();
        aim = null;
        flank = null;
        launched = false;
        seen = null;
    }
}
