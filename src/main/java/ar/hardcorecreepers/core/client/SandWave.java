package ar.hardcorecreepers.core.client;

import static ar.hardcorecreepers.core.BlastPreferences.EVENTS;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A visual front, independent of the damaging radius or the player's knockback resistance. */
final class SandWave {
    private static final int TRAVEL = 45; // 36 blocks in 2.25 s at 20 TPS
    private static final double RANGE = 36;
    final ClientLevel level;
    private final Vec3 center;
    private final double phase;
    private final float detail;
    private int age;
    private boolean passed;

    SandWave(ClientLevel level, Vec3 center) {
        this.level = level;
        this.center = center;
        phase = level.random.nextDouble() * Math.TAU;
        detail = EVENTS.sand.particles() * switch (Minecraft.getInstance().options.particles().get()) {
            case ALL -> 1f;
            case DECREASED -> .55f;
            case MINIMAL -> .16f;
        };
    }

    boolean done() { return age >= TRAVEL; }

    boolean advance(Player player) {
        age++;
        double radius = RANGE * age / TRAVEL;
        if (detail > 0 && WindVisuals.cloudSprites != null) emit(radius);
        if (passed) return false;
        Vec3 delta = player.position().subtract(center);
        if (delta.horizontalDistanceSqr() > radius * radius) return false;
        passed = true;
        if (Math.abs(delta.y) > 5 || player.isSpectator() || player.isCreative()) return false;
        var ray = new ClipContext(center.add(0,1.25,0), player.getEyePosition(),
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player);
        return level.clip(ray).getType() == HitResult.Type.MISS;
    }

    private void emit(double radius) {
        var engine = Minecraft.getInstance().particleEngine;
        var rng = level.random;
        int count = Math.max(1, Math.round((float)(8 + .82 * radius) * detail));
        // Offset successive rings so the leading edge never breaks up into radial spokes.
        for (int i = 0; i < count; i++) {
            double angle = phase + (i + age * .382 + rng.nextFloat() * .32) * Math.TAU / count;
            double dx = Math.cos(angle), dz = Math.sin(angle);
            double x = center.x + dx * radius, z = center.z + dz * radius;
            BlockPos top = BlockPos.containing(x,center.y + 4,z);
            if (!level.hasChunkAt(top)) continue;
            BlockPos ground = top;
            while (ground.getY() >= center.y - 6 && !level.getBlockState(ground).isSolidRender(level,ground))
                ground = ground.below();
            if (ground.equals(top) || ground.getY() < center.y - 6
                    || !level.getFluidState(ground.above()).isEmpty()) continue;
            double y = ground.getY() + 1.05;
            double crest = 1 + .26 * Math.sin(angle * 9 + age * .09) + .18 * Math.sin(angle * 17);
            float fade = Math.min(1, (TRAVEL + 1 - age) / 10f);
            engine.add(new Spray(level,x,y,z,dx,dz,crest,fade,false));
            if (i % 3 != 1) engine.add(new Spray(level,x,y,z,dx,dz,crest,fade,true));
        }
    }

    /** Low rolling ochre sand with brighter grains that arc above the crest. */
    private static final class Spray extends TextureSheetParticle {
        private final double x0,y0,z0,dx,dz,lift;
        private final float width,opacity,spin;
        private final boolean grain;

        Spray(ClientLevel level, double x, double y, double z, double dx, double dz,
              double crest, float fade, boolean grain) {
            super(level,x,y,z);
            x0=x; y0=y; z0=z;
            this.grain=grain;
            hasPhysics=false;
            lifetime = grain ? 18 + random.nextInt(13) : 26 + random.nextInt(18);
            double travel = grain ? 3 + random.nextDouble()*3 : 1 + random.nextDouble()*2;
            this.dx=dx*travel; this.dz=dz*travel;
            lift=crest*(grain ? 2.2+random.nextDouble()*3.6 : .55+random.nextDouble()*2.1);
            width=grain ? .09f+random.nextFloat()*.16f : .65f+random.nextFloat()*.76f;
            opacity=fade*(grain ? .95f : .36f+random.nextFloat()*.28f);
            spin=(random.nextFloat()-.5f)*3;
            float sun=random.nextFloat();
            if (grain) setColor(1,.70f+.26f*sun,.22f+.36f*sun);
            else setColor(1,.54f+.29f*sun,.16f+.26f*sun);
            roll=oRoll=random.nextFloat()*Mth.TWO_PI;
            // Use the untinted white sprite for sunlit grains above the darker ridge.
            setSprite(WindVisuals.cloudSprites.get(grain ? 2 : 1,3));
            setAlpha(0);
        }

        @Override public void tick() {
            if (++age >= lifetime || !WindVisuals.sandActive()) { remove(); return; }
            xo=x; yo=y; zo=z; oRoll=roll;
            float t=age/(float)lifetime;
            double drift=t*(2-t);
            double height=grain ? 4*t*(1-t) : Math.sin(Math.PI*t*.82);
            setPos(x0+dx*drift+t*t*1.3,y0+lift*height,z0+dz*drift);
            roll+=spin/lifetime;
            quadSize=grain ? width : width*(.55f+.85f*t);
            setAlpha(opacity*Math.min(1,t*6)*Math.min(1,(1-t)*2));
        }

        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
        @Override protected int getLightColor(float partial) { return LightTexture.FULL_BRIGHT; }
    }
}
