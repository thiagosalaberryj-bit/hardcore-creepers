package ar.hardcorecreepers.core;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Approach a real opening, warn on both faces and cross only that one block. */
public final class Visitors extends Goal {
    private static final String MARK="hc5core:visitor_safe";
    private final Creeper mob;
    private ServerPlayer prey;
    private BlockPos opening;
    private Direction inward;
    private int retry, warning, timeout;
    private boolean window;

    public Visitors(Creeper c) {
        mob=c;
        setFlags(EnumSet.of(Flag.MOVE,Flag.LOOK));
    }

    public static void mark(Creeper c,ServerLevel level) {
        if (WorldEvents.localAt(level,c.blockPosition())!=WorldEvent.VISITORS) return;
        if (!c.getPersistentData().contains(MARK)) c.getPersistentData().putBoolean(MARK,true);
        // A proximity debuff through the wall would hide the crossing warning.
        if (c.tickCount%5!=0) return;
        var player=level.getNearestPlayer(c,10);
        if (player==null || c.hasLineOfSight(player)) return;
        deferDarkness(c,level,15);
    }

    private static void deferDarkness(Creeper c,ServerLevel level,int ticks) {
        var board=level.getScoreboard();
        var cd=board.getObjective("hc4.cd");
        if (cd!=null) {
            var score=board.getOrCreatePlayerScore(c,cd);
            if (score.get()<ticks) score.set(ticks);
        }
    }

    public static boolean protectedGhost(Creeper c) {
        if (!c.getTags().contains("hc4_fantasma")) return false;
        if (c.level() instanceof ServerLevel level) mark(c,level);
        return c.getPersistentData().contains(MARK);
    }

    public static boolean passable(BlockState state) {
        return state.getBlock() instanceof DoorBlock && !state.getValue(DoorBlock.OPEN)
            || state.is(Blocks.GLASS) || state.is(Blocks.GLASS_PANE)
            || state.getBlock() instanceof StainedGlassBlock || state.getBlock() instanceof StainedGlassPaneBlock;
    }

    private boolean active(ServerLevel level) {
        return mob.getTags().contains("hc4_fantasma") && Core.tacticsEnabled(mob,CreeperBlast.Variant.FANTASMA)
            && !mob.getTags().contains("hc5_ai_demo") && !mob.getTags().contains("hc4_test")
            && !mob.isIgnited() && mob.getSwellDir()<=0 && !mob.isPassenger() && !mob.isInWaterOrBubble() && !mob.isInLava()
            && WorldEvents.localAt(level,mob.blockPosition())==WorldEvent.VISITORS;
    }

    @Override public boolean canUse() {
        if (!(mob.level() instanceof ServerLevel level) || mob.tickCount<retry || !active(level)) return false;
        retry=mob.tickCount+15;
        var closest=level.getNearestPlayer(mob,30);
        if (!(closest instanceof ServerPlayer p) || p.isCreative() || p.isSpectator() || !p.isAlive()
            || WorldEvents.localAt(level,p.blockPosition())!=WorldEvent.VISITORS
            || Math.abs(p.getY()-mob.getY())>1.25 || mob.hasLineOfSight(p)) return false;
        prey=p;
        Vec3 from=mob.position().add(0,1.45,0);
        var hit=level.clip(new ClipContext(from,p.getEyePosition(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mob));
        if (hit.getType()!=HitResult.Type.BLOCK || !hit.getDirection().getAxis().isHorizontal()) return false;
        inward=hit.getDirection().getOpposite();
        // A solid section of wall can have an accessible window a few steps to the side.
        for (int i=0;i<=8;i++) {
            opening=hit.getBlockPos().relative(inward.getClockWise(),(i+1)/2*(i%2==0 ? -1 : 1));
            if (!level.hasChunkAt(opening) || !passable(level.getBlockState(opening))) continue;
            window=!(level.getBlockState(opening).getBlock() instanceof DoorBlock);
            if (!valid(level)) continue;
            var approach=outside();
            if (mob.distanceToSqr(Vec3.atBottomCenterOf(approach))<1.3) return true;
            var path=mob.getNavigation().createPath(approach,0);
            if (path!=null && path.canReach()) return true;
        }
        return false;
    }

    private BlockPos outside() { return opening.relative(inward.getOpposite()).below(); }
    private BlockPos inside() { return opening.relative(inward).below(); }

    private boolean clear(ServerLevel level,BlockPos pos) {
        if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)
            || !level.getBlockState(pos.below()).isFaceSturdy(level,pos.below(),Direction.UP)
            || !level.getFluidState(pos).isEmpty() || !level.getFluidState(pos.above()).isEmpty()) return false;
        var offset=Vec3.atBottomCenterOf(pos).subtract(mob.position());
        return level.noCollision(mob,mob.getBoundingBox().move(offset).expandTowards(0,1,0));
    }

    private boolean valid(ServerLevel level) {
        if (!level.hasChunkAt(opening) || !passable(level.getBlockState(opening))) return false;
        boolean door=level.getBlockState(opening).getBlock() instanceof DoorBlock;
        if (window==door) return false;
        if (!window && !(level.getBlockState(opening.below()).getBlock() instanceof DoorBlock)) return false;
        if (window && mob.getBbHeight()>1 && !passable(level.getBlockState(opening.above()))
            && !level.isEmptyBlock(opening.above())) return false;
        return clear(level,outside()) && clear(level,inside()) && inside().closerThan(prey.blockPosition(),14)
            && Vec3.atCenterOf(opening).vectorTo(prey.position()).dot(Vec3.atLowerCornerOf(inward.getNormal()))>.35;
    }

    @Override public boolean requiresUpdateEveryTick() { return true; }
    @Override public void start() {
        warning=0;
        timeout=mob.tickCount+175;
        var pos=Vec3.atBottomCenterOf(outside());
        mob.getNavigation().moveTo(pos.x,pos.y,pos.z,1.05);
    }

    @Override public boolean canContinueToUse() {
        return mob.tickCount<timeout && prey.isAlive() && !prey.isSpectator() && !prey.isCreative()
            && mob.level() instanceof ServerLevel l && prey.level()==l && active(l) && (warning>=46 || valid(l))
            && WorldEvents.localAt(l,prey.blockPosition())==WorldEvent.VISITORS;
    }

    @Override public void tick() {
        var level=(ServerLevel)mob.level();
        if (warning>=46) {
            // Briefly materialize before resuming the ordinary five-tick fuse.
            mob.removeEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY);
            mob.getLookControl().setLookAt(prey,45,45);
            mob.getNavigation().stop();
            mob.setSwellDir(-1);
            return;
        }
        var center=Vec3.atCenterOf(opening);
        var approach=Vec3.atBottomCenterOf(outside());
        mob.getLookControl().setLookAt(center.x,center.y,center.z);
        if (mob.distanceToSqr(approach)>.64 || Math.abs(mob.getY()-approach.y)>.25) {
            if (warning>0 || mob.getNavigation().isDone() && mob.distanceToSqr(approach)>2) timeout=0;
            else if (mob.getNavigation().isDone()) mob.getMoveControl().setWantedPosition(approach.x,approach.y,approach.z,.55);
            return;
        }
        mob.getNavigation().stop();
        warning++;
        if (warning==1 || warning==9 || warning==24)
            level.playSound(null,opening,window ? EventSounds.GLASS_HIT : EventSounds.WOODEN_DOOR_CLOSE,
                SoundSource.HOSTILE,.8f,warning==24 ? .63f : .92f);
        if (warning%2==0) {
            double a=warning*.38;
            for (int side : new int[]{-1,1}) {
                var p=center.relative(inward,side*.57).relative(inward.getClockWise(),.38*Math.sin(a));
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,p.x,p.y+.45*Math.cos(a),p.z,2,.06,.1,.06,.014);
                level.sendParticles(ParticleTypes.SCULK_SOUL,p.x,p.y-.5,p.z,1,.13,.14,.13,.012);
            }
        }
        if (warning<46) return;
        timeout=0;
        var dest=Vec3.atBottomCenterOf(inside());
        if (!valid(level) || level.getNearestPlayer(dest.x,dest.y,dest.z,1.6,false)!=null) return;
        level.playSound(null,opening,EventSounds.SOUL_ESCAPE,SoundSource.HOSTILE,1,.72f);
        level.sendParticles(ParticleTypes.SOUL,center.x,center.y,center.z,16,.45,.45,.45,.035);
        mob.teleportTo(dest.x,dest.y,dest.z);
        mob.setTarget(prey);
        mob.removeEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY);
        deferDarkness(mob,level,35);
        timeout=mob.tickCount+26;
    }

    @Override public void stop() {
        retry=mob.tickCount+70;
        mob.getNavigation().stop();
        prey=null;
    }
}
