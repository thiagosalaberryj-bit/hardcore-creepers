package ar.hardcorecreepers.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** A fragment rides the shock front, then peels off and drifts above the crater. */
final class CosmicDust extends TextureSheetParticle {
    private final Vec3 center;
    private final double reachX, reachZ, drop;
    private final int travel, release;
    private final float twinkle, brightness;
    private final boolean glint;

    CosmicDust(ClientLevel level, Vec3 center, TextureAtlasSprite sprite, boolean glint,
               double angle, double reach, double ripple, float size, float duration, int tint) {
        super(level, center.x, center.y, center.z);
        setSprite(sprite);
        this.center = center;
        this.glint = glint;
        hasPhysics = false;
        double dx = Math.cos(angle), dz = Math.sin(angle);
        reachX = dx * reach;
        reachZ = dz * reach;
        drop = 1.88 + .17 * ripple + .24 * (random.nextDouble() - .5);
        travel = Math.max(1, Math.round(20 * duration));
        // Release some dust early to fill the wake, leaving a bright broken leading edge.
        boolean wake = random.nextFloat() < .42f;
        float sample = random.nextFloat();
        float fraction = wake ? .09f + .66f * sample * sample : .8f + .2f * sample;
        release = Math.max(1, Math.round(travel * fraction));
        lifetime = release + Math.round((22 + random.nextInt(28)) * duration);
        quadSize = size * (glint ? .15f + random.nextFloat() * .1f : .055f + random.nextFloat() * .066f);
        brightness = .65f + .35f * random.nextFloat();
        twinkle = random.nextFloat() * Mth.TWO_PI;
        if (tint >= 0) setColor((tint >> 16) / 255f, (tint >> 8 & 255) / 255f, (tint & 255) / 255f);
        else {
            float light = glint ? 1 : random.nextFloat();
            setColor(.55f + .45f * light, .23f + .69f * light, 1);
        }
        double outward = .025 + .085 * random.nextDouble();
        double drift = .14 * (random.nextDouble() - .5);
        double lift = .04 + .21 * random.nextDouble();
        setParticleSpeed(dx * outward - dz * drift, lift, dz * outward + dx * drift);
        friction = .935f;
        gravity = .04f;
    }

    @Override public void tick() {
        if (age >= release) {
            super.tick();
            float t = (age - release) / (float)(lifetime - release);
            float shimmer = .78f + .22f * Mth.sin(twinkle + age * .44f);
            setAlpha(brightness * shimmer * Math.max(0, 1 - t * t));
            return;
        }
        xo = x; yo = y; zo = z;
        double t = ++age / (double)travel;
        double front = t * (2 - t);
        setPos(center.x + reachX * front, center.y - drop * Math.min(1, front * 1.5),
            center.z + reachZ * front);
        setAlpha(brightness);
    }

    @Override public float getQuadSize(float partialTick) {
        float t = age + partialTick;
        float wake = Mth.clamp((t - release) / 6, 0f, 1f);
        float scale = glint ? 1 : 1 - wake * .52f;
        // Fade out of the player's view as the wave crosses the camera.
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        float near = Math.min(1f, (float)camera.distanceToSqr(x, y, z) / 16f);
        return quadSize * scale * near * Mth.clamp(Math.min(t / 3, (lifetime - t) / 10), 0f, 1f);
    }

    @Override protected int getLightColor(float partialTick) { return LightTexture.FULL_BRIGHT; }
    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
}
