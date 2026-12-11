package ar.hardcorecreepers.core;

import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;

public final class CreeperPlayerTargetGoal extends NearestAttackableTargetGoal<Player> {
    public CreeperPlayerTargetGoal(Creeper creeper) {
        super(creeper, Player.class, 4, true, false, null);
    }

    @Override
    protected void findTarget() {
        // The variant profile sets the follow range after the creeper's goals are constructed.
        targetConditions.range(getFollowDistance());
        super.findTarget();
    }
}
