package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.CreeperBlast.Variant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Fast, purely visual dust front. It passes the viewer at eye height before breaking up. */
final class SmokeWave extends TextureSheetParticle {
    private final float width, opacity;
    private final Vec3 origin, offset;

    static void release(ClientLevel level, SpriteSet sprites, Vec3 base, double radius, int spokes, double rotation) {
        int count = Math.min(128, spokes * 8);
        var engine = Minecraft.getInstance().particleEngine;
        for (int i = 0; i < count; i++) {
            double angle = rotation + Math.TAU * i / count;
            engine.add(new SmokeWave(level, sprites, base, radius, angle, i % 2 == 0));
        }
    }

    private SmokeWave(ClientLevel level, SpriteSet sprites, Vec3 base, double radius, double angle, boolean leading) {
        super(level, base.x, base.y + .35, base.z);
        var prefs = BlastPreferences.of(Variant.DEMOLEDOR);
        origin = base;
        hasPhysics = false;
        double reach = radius * (leading ? 3.3 : 2.95) * (.96 + .08 * random.nextDouble());
        offset = new Vec3(Math.cos(angle) * reach, .8 + random.nextDouble() * 1.6, Math.sin(angle) * reach);
        lifetime = Math.max(2, Math.round(15 * prefs.duration()));
        width = (float)(1.1 + radius * .18) * prefs.size() * (.8f + .4f * random.nextFloat());
        opacity = leading ? .46f : .32f;
        roll = oRoll = random.nextFloat() * Mth.TWO_PI;
        int rgb = prefs.color() < 0 ? 0xF5EDDB : prefs.color();
        float light = (.8f + random.nextFloat() * .2f) / 255;
        setColor((rgb >> 16) * light, (rgb >> 8 & 255) * light, (rgb & 255) * light);
        setSprite(sprites.get(leading ? 1 : 2, 2));
        setAlpha(0);
    }

    @Override
    public void tick() {
        if (++age >= lifetime) {
            remove();
            return;
        }
        xo = x;
        yo = y;
        zo = z;
        float t = (float)age / lifetime;
        float travel = t * (1.32f - .32f * t);
        setPos(origin.x + offset.x * travel, origin.y + .35 + offset.y * travel, origin.z + offset.z * travel);
        quadSize = width * (.4f + travel);
        setAlpha(opacity * Math.min(1, t * 6) * Math.min(1, (1 - t) * 3));
    }

    @Override
    protected int getLightColor(float partialTick) { return LightTexture.FULL_BRIGHT; }

    @Override
    public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
}
