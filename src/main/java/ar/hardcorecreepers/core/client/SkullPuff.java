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

/** A cloud of vanilla smoke sprites, separate from the Corruptor's persistent area effect. */
final class SkullPuff extends TextureSheetParticle {
    private final Vec3 target;
    private final Vec3 lift;
    private final float radius;
    private final float opacity;
    private final float spin;
    private final int riseTicks;
    private final float duration;

    static void release(ClientLevel level, SpriteSet sprites, double x, double y, double z, float size) {
        Vec3 center = new Vec3(x, y + 2.9 * size, z);
        // Orient the plume once. It stays in world space even if the viewer turns.
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vec3 forward = center.subtract(camera).normalize();
        Vec3 side = forward.cross(new Vec3(0, 1, 0)).normalize();
        if (side.lengthSqr() < .01) side = new Vec3(1, 0, 0);
        Cloud cloud = new Cloud(level, sprites, center, side, side.cross(forward), forward, size);

        // A loose cap of smoke curls around the hollow sockets.
        for (int i = 0; i <= 14; i++) {
            double angle = Math.PI * i / 14;
            double u = 1.45 * Math.cos(angle), v = .12 + 1.25 * Math.sin(angle);
            cloud.puff(u, v, .88f, Layer.MIST);
            cloud.puff(u * .94, v, .66f, Layer.RIM);
        }
        for (int i = -3; i <= 3; i++) {
            cloud.puff(i * .35, .91 - i * i * .02, .85f, Layer.RIM);
        }
        cloud.puff(0, .32, .66f, Layer.RIM);
        cloud.puff(0, -.02, .49f, Layer.RIM);
        for (int sign : new int[]{-1, 1}) {
            cloud.puff(sign * .44, .44, .49f, Layer.RIM);
            cloud.puff(sign * .89, .55, .56f, Layer.RIM);
            cloud.puff(sign * 1.36, -.27, .61f, Layer.RIM);
            cloud.puff(sign * 1.1, -.52, .7f, Layer.MIST);
            cloud.puff(sign * 1.07, -.49, .64f, Layer.RIM);
            cloud.puff(sign * .69, -.53, .59f, Layer.RIM);
            cloud.puff(sign * .4, -.37, .51f, Layer.RIM);
            cloud.puff(sign * .76, -.91, .55f, Layer.RIM);
            cloud.puff(sign * .49, -.78, .53f, Layer.RIM);
        }
        cloud.puff(0, -1, .65f, Layer.RIM);
        for (int i = -2; i <= 2; i++) {
            cloud.puff(i * .34, -1.09, .52f, Layer.RIM);
            cloud.puff(i * .36, -1.46 + .055 * i * i, .36f, Layer.RIM);
        }
        // Darker curls linger in the hollows while the brighter rim disperses.
        for (int sign : new int[]{-1, 1}) {
            cloud.puff(sign * .74, .04, .71f, Layer.SHADOW);
            cloud.puff(sign * .56, -.06, .52f, Layer.SHADOW);
            cloud.puff(sign * .92, .12, .53f, Layer.SHADOW);
            cloud.puff(sign * .09, -.63, .34f, Layer.SHADOW);
        }
    }

    private record Cloud(ClientLevel level, SpriteSet sprites, Vec3 center, Vec3 side, Vec3 up,
                         Vec3 forward, float size) {
        void puff(double u, double v, float radius, Layer layer) {
            Vec3 offset = side.scale(u).add(up.scale(v));
            Minecraft.getInstance().particleEngine.add(new SkullPuff(this, offset, radius, layer));
        }
    }

    private enum Layer {
        MIST(.22), RIM(-.12), SHADOW(-.38);

        final double depth;

        Layer(double depth) {
            this.depth = depth;
        }
    }

    private SkullPuff(Cloud cloud, Vec3 offset, float width, Layer layer) {
        super(cloud.level, cloud.center.x, cloud.center.y, cloud.center.z);
        hasPhysics = false;
        float size = cloud.size;
        var preferences = BlastPreferences.of(Variant.CORRUPTOR);
        duration = preferences.duration();
        boolean shadow = layer == Layer.SHADOW;
        double depth = layer.depth + random.nextDouble() * .25;
        target = cloud.center.add(offset.add(cloud.forward.scale(depth))
            .offsetRandom(random, shadow ? .11f : .19f).scale(size));
        lift = offset.scale(.48).add(0, 1.45, 0).offsetRandom(random, .9f).scale(size);
        riseTicks = 6 + random.nextInt(5);
        lifetime = Math.round(duration * (shadow ? 27 + random.nextInt(4) : 26 + random.nextInt(9)));
        radius = width * size * preferences.size() * (.84f + random.nextFloat() * .32f);
        opacity = .64f + random.nextFloat() * .22f;
        spin = (random.nextFloat() - .5f) * .17f;
        roll = oRoll = random.nextFloat() * Mth.TWO_PI;
        float light = .75f + random.nextFloat() * .25f;
        switch (layer) {
            case SHADOW -> setColor(.38f, .08f, .55f);
            case MIST -> setColor(.83f, .42f, 1);
            case RIM -> setColor(.85f * light, .6f * light, light);
        }
        int rgb = preferences.color();
        if (rgb >= 0) {
            float shade = (shadow ? .45f : light) / 255;
            setColor((rgb >> 16) * shade, (rgb >> 8 & 255) * shade, (rgb & 255) * shade);
        }
        int sprite = switch (layer) {
            case SHADOW -> 1;
            case MIST -> 1 + random.nextInt(2);
            case RIM -> 0;
        };
        setSprite(cloud.sprites.get(sprite, 2));
        setAlpha(0);
        setPos(target.x - lift.x, target.y - lift.y, target.z - lift.z);
        xo = x;
        yo = y;
        zo = z;
        setParticleSpeed((random.nextDouble() - .5) * .13 * size, (.06 + random.nextDouble() * .1) * size,
            (random.nextDouble() - .5) * .13 * size);
    }

    @Override
    public void tick() {
        if (age++ >= lifetime) {
            remove();
            return;
        }
        xo = x;
        yo = y;
        zo = z;
        oRoll = roll;
        roll += spin / duration;
        // The initial updraft slows, then the edges break away at different times.
        float t = age / duration;
        float rise = Math.min(1, t / riseTicks);
        float remaining = (1 - rise) * (1 - rise);
        float fade = Math.max(0, 1 - (lifetime - age) / (10 * duration));
        float drift = t * .065f + fade * fade * 11;
        setPos(target.x - lift.x * remaining + xd * drift,
            target.y - lift.y * remaining + t * .026 + yd * drift,
            target.z - lift.z * remaining + zd * drift);
        quadSize = radius * (.75f + t * .018f + fade * .5f);
        setAlpha(opacity * Math.min(1, rise * 1.6f) * (1 - fade));
    }

    @Override
    protected int getLightColor(float partialTick) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
