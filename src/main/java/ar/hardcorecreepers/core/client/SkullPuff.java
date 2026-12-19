package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.CreeperBlast.Variant;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A short-lived skull formed from the same smoke as the gas cloud. */
final class SkullPuff extends TextureSheetParticle {
    private record Puff(float x, float y, float radius) {}

    // Mirror the plume about the bridge. The gaps form the eye sockets and nose.
    private static final Puff[] SHAPE = {
        new Puff(0, .66f, .48f), new Puff(.38f, .64f, .44f), new Puff(.68f, .44f, .37f),
        new Puff(.34f, .49f, .29f), new Puff(.77f, .12f, .28f), new Puff(.73f, -.14f, .26f),
        new Puff(0, .36f, .33f), new Puff(0, .10f, .20f), new Puff(0, -.045f, .17f),
        new Puff(.16f, -.12f, .15f),
        new Puff(.54f, -.28f, .30f), new Puff(.29f, -.21f, .21f),
        new Puff(.28f, -.38f, .18f), new Puff(.40f, -.49f, .23f), new Puff(.21f, -.54f, .21f), new Puff(0, -.55f, .21f),
        new Puff(.33f, -.76f, .20f), new Puff(0, -.78f, .21f)
    };
    private final TextureAtlasSprite[] smoke = GasCloud.smokeSprites();
    private final float radius, phase;

    static void release(ClientLevel level, double x, double y, double z, float size) {
        var mc = Minecraft.getInstance();
        Vec3 front = mc.gameRenderer.getMainCamera().getPosition().subtract(x, y, z).multiply(1, 0, 1);
        Vec3 base = new Vec3(x, y, z).add(front.scale(Math.min(.45, 6.2 / Math.max(1, front.length()))));
        var ceiling = BlockPos.containing(base).above();
        while (ceiling.getY() < y + 13 && !level.getBlockState(ceiling).isSolidRender(level, ceiling))
            ceiling = ceiling.above();
        float room = (float) (ceiling.getY() - y);
        var prefs = BlastPreferences.of(Variant.CORRUPTOR);
        float radius = Math.min(2.72f * size * prefs.size(), room * .22f);
        Vec3 center = base.add(0, Math.min(9.4, room - .86 * radius), 0);
        mc.particleEngine.add(new SkullPuff(level, center, radius, prefs));
    }

    private SkullPuff(ClientLevel level, Vec3 center, float radius, BlastPreferences prefs) {
        super(level, center.x, center.y, center.z);
        this.radius = radius;
        phase = random.nextFloat() * Mth.TWO_PI;
        lifetime = Math.round(74 * prefs.duration());
        hasPhysics = false;
        setBoundingBox(getBoundingBox().inflate(radius * 2));
        int rgb = prefs.color() < 0 ? 0xc582ff : prefs.color();
        setColor((rgb >> 16) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f);
    }

    @Override public void tick() {
        if (++age >= lifetime) remove();
    }

    @Override public void render(VertexConsumer buffer, Camera camera, float partial) {
        float t = (age + partial) / lifetime;
        float rise = Mth.clamp(t * 3.8f, 0, 1);
        float fade = Mth.clamp((t - .64f) / .36f, 0, 1);
        float drift = fade * fade;
        float scale = radius * (.64f + .4f * rise);
        var eye = camera.getPosition();
        var origin = new Vector3f((float)(x - eye.x), (float)(y - eye.y), (float)(z - eye.z));
        origin.y += radius * (.23f * t - 1.55f * (1 - rise) * (1 - rise));
        var rotation = new Quaternionf();
        var offset = new Vector3f();

        int index = 0;
        for (Puff puff : SHAPE) {
            for (int side = puff.x == 0 ? 1 : -1; side <= 1; side += 2) {
                float a = phase + index * 2.4f;
                float wave = Mth.sin(a + t * 6);
                float u = puff.x * side + (.012f + .65f * drift) * wave;
                float v = puff.y + .014f * Mth.cos(a + t * 7) + drift * (.8f + .5f * Mth.cos(a));
                offset.set(u, v, index * .002f).mul(scale).rotate(camera.rotation()).add(origin);
                setSprite(smoke[index++ % smoke.length]);
                quadSize = scale * puff.radius * (1 + .035f * wave + .55f * fade);
                setAlpha(rise * (.9f + .08f * wave) * (1 - fade));
                renderRotatedQuad(buffer, rotation.set(camera.rotation()).rotateZ((.19f + .46f * fade) * wave),
                    offset.x, offset.y, offset.z, partial);
            }
        }
    }

    @Override protected int getLightColor(float partial) { return LightTexture.FULL_BRIGHT; }
    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
}
