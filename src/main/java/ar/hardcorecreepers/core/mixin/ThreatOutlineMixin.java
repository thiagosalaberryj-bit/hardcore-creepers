package ar.hardcorecreepers.core.mixin;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.SoulThread;
import ar.hardcorecreepers.core.ThreatOutline;
import ar.hardcorecreepers.core.client.FlashbangClient;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
abstract class ThreatOutlineMixin {
    // Share the visibility result between the render passes of the same tick.
    @Unique private final WeakHashMap<Entity, Integer> hc5$visibility = new WeakHashMap<>();

    @Inject(method="shouldEntityAppearGlowing", at=@At("RETURN"), cancellable=true)
    private void hc5$outline(Entity entity, CallbackInfoReturnable<Boolean> result) {
        Minecraft mc = (Minecraft)(Object)this;
        if (FlashbangClient.blinded()) {
            // Even existing glow must not leak through the flash. Check both eyes and camera.
            result.setReturnValue(entity instanceof ThreatOutline threat && entity.isAlive()
                && entity.distanceToSqr(mc.player)<=16*16
                && (threat.hc5$outlineTarget()==ThreatOutline.GHOST || SoulThread.rank(mc.player)>0)
                && mc.player.hasLineOfSight(entity)
                && hc5$clear(entity,mc.gameRenderer.getMainCamera().getPosition(),entity.getEyePosition()));
            return;
        }
        if (result.getReturnValueZ() || !(entity instanceof ThreatOutline threat)) return;
        int target = threat.hc5$outlineTarget();
        if (target < 0 || mc.player == null || !entity.isAlive() || entity.isInvisibleTo(mc.player)) return;
        var mode = BlastPreferences.OUTLINE.get();
        if (mode == BlastPreferences.Outline.ALWAYS || mode == BlastPreferences.Outline.NEARBY
            && mc.getCameraEntity() == mc.player && ThreatOutline.behindCover(target, mc.player.getId(),
                entity.distanceToSqr(mc.player), entity.getY() - mc.player.getY())) {
            result.setReturnValue(true);
            return;
        }
        Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
        if (eye.distanceToSqr(entity.position()) > 32 * 32) return;
        int tick = entity.tickCount + 1;
        int cached = hc5$visibility.getOrDefault(entity, 0);
        if (Math.abs(cached) != tick) {
            boolean visible = hc5$clear(entity, eye, entity.getEyePosition())
                || hc5$clear(entity, eye, entity.getBoundingBox().getCenter());
            cached = visible ? tick : -tick;
            hc5$visibility.put(entity, cached);
        }
        if (cached > 0) result.setReturnValue(true);
    }

    @Unique private static boolean hc5$clear(Entity entity, Vec3 from, Vec3 to) {
        return entity.level().clip(new ClipContext(from, to, ClipContext.Block.VISUAL,
            ClipContext.Fluid.NONE, entity)).getType() == HitResult.Type.MISS;
    }
}
