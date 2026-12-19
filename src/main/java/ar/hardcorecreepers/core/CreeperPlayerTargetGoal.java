package ar.hardcorecreepers.core;

import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;

public final class CreeperPlayerTargetGoal extends NearestAttackableTargetGoal<Player> {
    private final Creeper creeper;
    private final HunterTrail trail;
    private final TargetingConditions byRange;
    private int nextSearch, lastSight, nextAlert;

    public CreeperPlayerTargetGoal(Creeper creeper, HunterTrail trail) {
        super(creeper, Player.class, 4, true, false, null);
        this.creeper = creeper;
        this.trail = trail;
        // Use the live radius without vanilla's visibility scaling or two-block minimum.
        byRange = TargetingConditions.forCombat().ignoreLineOfSight().selector(candidate -> {
            double radius = getFollowDistance();
            return creeper.distanceToSqr(candidate) <= radius * radius;
        });
    }

    public static boolean tracksBehindCover(Creeper creeper) {
        var tags = creeper.getTags();
        return (tags.contains("hc4_cazador") || tags.contains("hc4_flashbang")) && Core.tacticsEnabled(creeper);
    }

    @Override
    public boolean canUse() {
        if (!Core.tacticsEnabled(creeper)) return super.canUse();
        // Same average search frequency as the old random roll, without long unlucky gaps.
        if (creeper.tickCount < nextSearch) return false;
        nextSearch = creeper.tickCount + 4;
        findTarget();
        return target != null;
    }

    @Override
    public void start() {
        super.start();
        if (creeper.getTags().contains("hc4_cazador") && Core.tacticsEnabled(creeper)
            && creeper.getTarget() instanceof ServerPlayer player && creeper.hasLineOfSight(player)) {
            sighted(player);
        }
    }

    private void sighted(ServerPlayer player) {
        lastSight = creeper.tickCount;
        trail.seen(player, lastSight);
        if (lastSight < nextAlert) return;
        HunterAlert.send(player, creeper.getId());
        nextAlert = lastSight + 60;
    }

    @Override
    public boolean canContinueToUse() {
        if (!tracksBehindCover(creeper) || !(creeper.getTarget() instanceof ServerPlayer player))
            return super.canContinueToUse();
        if (player.level() != creeper.level() || !byRange.test(creeper, player)) return false;
        if (creeper.getTags().contains("hc4_flashbang")) return true;
        int unseen = creeper.tickCount - lastSight;
        if (!creeper.hasLineOfSight(player)) return trail.follow(player, creeper.tickCount);
        if (unseen >= 20) sighted(player);
        else {
            lastSight = creeper.tickCount;
            trail.seen(player, lastSight);
        }
        return true;
    }

    @Override
    public void stop() {
        trail.clear();
        super.stop();
    }

    @Override
    protected void findTarget() {
        boolean tracking = tracksBehindCover(creeper);
        if (!tracking || !creeper.getTags().contains("hc4_flashbang")) {
            // The profile sets the follow range after goals are constructed.
            targetConditions.range(getFollowDistance());
            super.findTarget();
            // Improved Mobs can relax the sight check for block breakers.
            if (tracking && target != null && !creeper.hasLineOfSight(target)) target = null;
            return;
        }
        target = creeper.level().getNearestPlayer(byRange, creeper);
        if (target == null) return;

        // Only prefer a distracted opponent within a short detour of the nearest one.
        double best = Math.min(24, creeper.distanceTo(target) + 8);
        for (Player candidate : creeper.level().players()) {
            if (!CreeperTactics.fighting(candidate) || creeper.distanceToSqr(candidate) > best * best
                || !byRange.test(creeper, candidate)) continue;
            target = candidate;
            best = creeper.distanceTo(candidate);
        }
    }
}
