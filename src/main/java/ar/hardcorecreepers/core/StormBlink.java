package ar.hardcorecreepers.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class StormBlink {
    private StormBlink() {}

    public static void tryShift(ServerLevel level, Creeper c, int attempt, int charge) {
        if (!(c.getTarget() instanceof Player p) || !c.onGround() || c.isPassenger() || c.isVehicle()
            || c.isLeashed() || c.isInvisible() || c.isInWaterOrBubble() || c.isInLava()
            || c.distanceToSqr(p) < 25 || !c.hasLineOfSight(p)) return;

        Vec3 direction = p.position().subtract(c.position()).multiply(1, 0, 1);
        if (direction.lengthSqr() < 16) return;
        boolean collapse = GlobalCombat.collapse(c) && c.getTags().contains("hc4_tempestad");
        Vec3 offset = destination(level,c,direction.normalize(),attempt,collapse);
        if (offset==null) return;

        // The status effect expires on its own, even if the entity unloads mid-blink.
        if (!c.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 7, 0, false, false, false))) return;
        Vec3 dest = c.position().add(offset);
        c.getNavigation().stop();
        c.teleportTo(dest.x, dest.y, dest.z);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, dest.x, dest.y + 1, dest.z, 16, .25, .55, .25, .06);
        if (c.getTags().contains("hc5_ai_demo")) {
            p.displayClientMessage(Component.translatable("hc5core.ai.blink", charge), true);
        }
    }

    private static Vec3 destination(ServerLevel level,Creeper c,Vec3 forward,int attempt,boolean collapse) {
        if(collapse && (attempt&1)==1) {
            for(int distance=3;distance>0;distance--) {
                var offset=forward.scale(distance);
                if(clear(level,c,offset)) return offset;
            }
        }
        int flank=collapse ? attempt/2 : attempt;
        int side=((c.getId()+flank)&1)==0 ? 1 : -1;
        var lateral=new Vec3(-forward.z,0,forward.x).scale(5*side);
        if(clear(level,c,lateral)) return lateral;
        return clear(level,c,lateral.reverse()) ? lateral.reverse() : null;
    }

    private static boolean clear(ServerLevel level, Creeper c, Vec3 offset) {
        AABB swept = c.getBoundingBox().expandTowards(offset);
        AABB landing = c.getBoundingBox().move(offset);
        if (!level.hasChunksAt(BlockPos.containing(swept.minX, swept.minY, swept.minZ),
                BlockPos.containing(swept.maxX, swept.maxY, swept.maxZ))
            || !level.getWorldBorder().isWithinBounds(landing)
            || !c.isWithinRestriction(BlockPos.containing(landing.getCenter()))
            || !level.noCollision(c, swept) || level.containsAnyLiquid(swept)
            || !level.getEntitiesOfClass(LivingEntity.class, landing.inflate(.2), other -> other != c && other.isAlive()).isEmpty()
            || level.players().stream().anyMatch(p -> !p.isSpectator() && p.isAlive()
                && p.distanceToSqr(c.position().add(offset)) < 16)) return false;

        // Support the whole footprint, including larger sizes configured by a modpack.
        for (BlockPos pos : BlockPos.betweenClosed(
            BlockPos.containing(landing.minX + .01, landing.minY - .01, landing.minZ + .01),
            BlockPos.containing(landing.maxX - .01, landing.minY - .01, landing.maxZ - .01))) {
            var floor = level.getBlockState(pos);
            if (!floor.isFaceSturdy(level, pos, Direction.UP) || floor.is(Blocks.MAGMA_BLOCK)
                || floor.is(Blocks.CACTUS) || floor.is(Blocks.CAMPFIRE) || floor.is(Blocks.SOUL_CAMPFIRE)
                || level.getBlockState(pos.above()).is(net.minecraft.tags.BlockTags.FIRE)) return false;
        }
        return true;
    }
}
