package ar.hardcorecreepers.core;

import java.util.EnumSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** Only extend navigation range while actually following a marked player. */
final class ScentTargetGoal extends Goal {
    private static final ResourceLocation BONUS = ResourceLocation.parse("hc5core:scent_tracking");
    private static final double RANGE = 100;
    private final Mob mob;
    private ServerPlayer tracked;
    private int nextSearch, nextPath;

    private ScentTargetGoal(Mob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.TARGET));
    }

    static void join(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel && event.getEntity() instanceof Mob m && m instanceof Enemy
            && m.targetSelector.getAvailableGoals().stream().noneMatch(g -> g.getGoal() instanceof ScentTargetGoal))
            m.targetSelector.addGoal(1, new ScentTargetGoal(m));
    }

    private double scentDistanceSqr(ServerPlayer p) {
        if (p.level() != mob.level() || !p.isAlive() || p.isSpectator() || p.isCreative()
            || !p.hasEffect(CorruptorGas.SCENT) || p.isInWater()) return Double.POSITIVE_INFINITY;
        double distance = mob.distanceToSqr(p);
        // Only the outer band needs the local Mist event lookup.
        if (distance > 128 * 128 || (distance > RANGE * RANGE && !CorruptorGas.prey(mob, p)))
            return Double.POSITIVE_INFINITY;
        return mob.canAttack(p) ? distance : Double.POSITIVE_INFINITY;
    }

    @Override public boolean canUse() {
        if (mob.tickCount < nextSearch) return false;
        nextSearch = mob.tickCount + 20;
        tracked = null;
        double nearest = Double.POSITIVE_INFINITY;
        for (var player : ((ServerLevel) mob.level()).players()) {
            double distance = scentDistanceSqr(player);
            if (distance < nearest) {
                nearest = distance;
                tracked = player;
            }
        }
        return tracked != null;
    }

    @Override public boolean canContinueToUse() {
        return tracked != null && mob.getTarget() == tracked && Double.isFinite(scentDistanceSqr(tracked));
    }

    @Override public void start() {
        if (CorruptorGas.prey(mob,tracked)) mob.playSound(net.minecraft.sounds.SoundEvents.FOX_SNIFF,1.3f,.6f);
        updateRange();
        mob.setTarget(tracked);
        nextPath = mob.tickCount;
    }

    private void updateRange() {
        var range = mob.getAttribute(Attributes.FOLLOW_RANGE);
        if (range==null) return;
        double reach = CorruptorGas.prey(mob,tracked) ? 128 : RANGE;
        range.removeModifier(BONUS);
        if (range.getValue() < reach)
            range.addOrUpdateTransientModifier(new AttributeModifier(BONUS, reach - range.getValue(),
                AttributeModifier.Operation.ADD_VALUE));
    }

    @Override public void tick() {
        if (mob.tickCount%10==0 && mob.getTags().contains("hc4_cazador")) updateRange();
        // Some attack goals wait for visual contact. Guide idle mobs around cover until then.
        if (tracked != null && mob.tickCount >= nextPath && mob.getNavigation().isDone()
            && mob.distanceToSqr(tracked) > 16) {
            nextPath = mob.tickCount + 30;
            mob.getNavigation().moveTo(tracked, 1);
        }
    }

    @Override public void stop() {
        var range = mob.getAttribute(Attributes.FOLLOW_RANGE);
        if (range != null) range.removeModifier(BONUS);
        if (mob.getTarget() == tracked) {
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
        tracked = null;
    }
}
