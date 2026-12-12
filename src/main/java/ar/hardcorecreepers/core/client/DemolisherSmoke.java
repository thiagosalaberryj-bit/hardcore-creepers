package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.CreeperBlast.Variant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** A rising column that rolls outward into a broad, uneven cap. */
final class DemolisherSmoke extends TextureSheetParticle {
    private final Vec3 origin;
    private final double dx, dz, height;
    private final float width, turn, opacity, duration;
    private final boolean cap, dust;

    static void release(ClientLevel level, SpriteSet sprites, Vec3 base, double radius, int spokes) {
        var engine = Minecraft.getInstance().particleEngine;
        int count = Math.min(120, spokes * 8);
        for (int i = 0; i < count + count / 4; i++) {
            engine.add(new DemolisherSmoke(level, sprites, base, radius, i, count));
        }
        // Leave small pockets of dust on the surrounding terrain, including the rim of a crater.
        var random = level.random;
        double rotation = random.nextDouble() * Math.TAU;
        int nearby = Math.min(28, spokes * 2);
        int patches = nearby + Math.min(42, spokes * 3);
        for (int i = 0; i < patches; i++) {
            double angle = rotation + i * 2.39996;
            double r = radius * (i < nearby ? .72 + random.nextDouble() * .86 : 1.53 + random.nextDouble() * .95);
            Vec3 center = base.add(Math.cos(angle) * r, 0, Math.sin(angle) * r);
            BlockPos pos = BlockPos.containing(center).above(2);
            if (!level.hasChunkAt(pos)) continue;
            for (int step = 0; step < 10; step++, pos = pos.below()) {
                var floor = level.getBlockState(pos);
                if (!floor.isSolidRender(level, pos) || !level.getBlockState(pos.above()).isAir()) continue;
                Vec3 ground = new Vec3(center.x, pos.getY() + 1, center.z);
                for (int j = 0; j < 3; j++) {
                    engine.add(new GroundPuff(level, sprites, ground, radius, j));
                }
                break;
            }
        }
    }

    private static final class GroundPuff extends TextureSheetParticle {
        private final float width, opacity;

        GroundPuff(ClientLevel level, SpriteSet sprites, Vec3 ground, double radius, int part) {
            super(level, ground.x, ground.y, ground.z);
            var prefs = BlastPreferences.of(Variant.DEMOLEDOR);
            hasPhysics = false;
            width = (float)radius * (.07f + random.nextFloat() * .045f) * prefs.size();
            setPos(x + (random.nextDouble() - .5) * width * 1.7, y + width * (.2 + random.nextDouble() * .3),
                z + (random.nextDouble() - .5) * width * 1.7);
            xo = x;
            yo = y;
            zo = z;
            lifetime = Math.max(2, Math.round((part == 0 ? 123 : 112 + random.nextInt(12)) * prefs.duration()));
            opacity = .48f + random.nextFloat() * .2f;
            roll = oRoll = random.nextFloat() * Mth.TWO_PI;
            float light = (.8f + random.nextFloat() * .2f) / 255;
            int rgb = prefs.color() < 0 ? 0xE6DCD0 : prefs.color();
            setColor((rgb >> 16) * light, (rgb >> 8 & 255) * light, (rgb & 255) * light);
            setSprite(sprites.get(part == 0 ? 1 : 2, 2));
            setAlpha(0);
        }

        @Override
        public void tick() {
            if (++age >= lifetime) {
                remove();
                return;
            }
            float t = (float)age / lifetime;
            quadSize = width * (.8f + .35f * t);
            setAlpha(opacity * Math.min(1, t * 12) * Math.min(1, (1 - t) * 5));
        }

        @Override
        protected int getLightColor(float partialTick) { return LightTexture.FULL_BRIGHT; }

        @Override
        public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }

    private DemolisherSmoke(ClientLevel level, SpriteSet sprites, Vec3 base, double radius, int i, int count) {
        super(level, base.x, base.y, base.z);
        var prefs = BlastPreferences.of(Variant.DEMOLEDOR);
        origin = base;
        hasPhysics = false;
        dust = i >= count;
        cap = !dust && i >= count / 3;
        double angle = i * 2.39996 + random.nextDouble() * .28;
        double u = cap ? Math.sqrt(random.nextDouble()) : i * 3.0 / count;
        double reach = radius * (dust ? .36 + .19 * random.nextDouble() : cap ? .64 * u : .06 + .10 * random.nextDouble() + .09 * (1 - u));
        dx = Math.cos(angle) * reach;
        dz = Math.sin(angle) * reach;
        height = radius * ((dust ? .025 : cap ? 1.12 - .25 * u * u : .035 + .86 * u) + random.nextDouble() * (dust ? .045 : .11));
        width = (float)radius * (cap ? .24f : .19f) * (.83f + random.nextFloat() * .44f) * prefs.size();
        duration = prefs.duration();
        lifetime = Math.max(2, Math.round((102 + random.nextInt(16) + (cap ? 6 : 0)) * duration));
        opacity = dust ? .52f : .72f + .19f * random.nextFloat();
        turn = (random.nextFloat() - .5f) * 2;
        roll = oRoll = random.nextFloat() * Mth.TWO_PI;
        float shade = (.72f + .28f * random.nextFloat()) * (dust ? .95f : cap ? (float)(1 - .32 * u) : .64f);
        int rgb = prefs.color();
        if (rgb < 0) rgb = cap ? 0xFFE6C5 : 0xD6CEC4;
        setColor((rgb >> 16) * shade / 255, (rgb >> 8 & 255) * shade / 255, (rgb & 255) * shade / 255);
        setSprite(sprites.get(i % 4 == 0 ? 2 : 1, 2));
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
        oRoll = roll;
        float t = (float)age / lifetime;
        // Form quickly, hold the silhouette for three seconds, then disperse.
        float elapsed = age / duration;
        float rise = Math.min(1, elapsed / 18);
        float spread = (float)Mth.smoothstep(Mth.clamp((elapsed - 5) / 15, 0, 1));
        double drift = (dust ? .32 + .75 * rise : cap ? .14 + .86 * spread : rise) + t * t * .36;
        double lift = height * (rise * (2 - rise) + t * .19);
        setPos(origin.x + dx * drift, origin.y + lift, origin.z + dz * drift);
        roll += turn / lifetime;
        quadSize = width * (.25f + .64f * rise + .46f * t);
        setAlpha(opacity * Math.min(1, elapsed / 7) * Math.min(1, (lifetime - age) / (22 * duration)));
    }

    @Override
    protected int getLightColor(float partialTick) { return LightTexture.FULL_BRIGHT; }

    @Override
    public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
}
