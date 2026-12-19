package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.CloudSpread;
import ar.hardcorecreepers.core.CorruptorGas;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;

/** The initial blast and lingering gas share the same terrain-following smoke. */
final class GasCloud extends TextureSheetParticle {
    private static final Comparator<Puff> FAR_FIRST = Comparator.comparingDouble((Puff p) -> p.depth).reversed();
    private final List<Puff> puffs = new ArrayList<>();
    private final int tint;

    private static final class Puff {
        final TextureAtlasSprite texture;
        final double x, y, z;
        final float width, phase, shade, delay;
        double depth;

        Puff(TextureAtlasSprite texture, double x, double y, double z, float width, float phase, float shade, float delay) {
            this.texture = texture;
            this.x = x;
            this.y = y;
            this.z = z;
            this.width = width;
            this.phase = phase;
            this.shade = shade;
            this.delay = delay;
        }
    }

    static TextureAtlasSprite[] smokeSprites() {
        var atlas = (TextureAtlas) Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
        var textures = new TextureAtlasSprite[6];
        for (int i = 0; i < textures.length; i++)
            textures[i] = atlas.getSprite(ResourceLocation.parse("hc5core:gas_" + i));
        return textures;
    }

    GasCloud(ClientLevel level, double x, double y, double z, CloudSpread field, int age, int duration,
             BlastPreferences prefs, ParticleStatus setting) {
        super(level, x, y, z);
        this.age = age;
        lifetime = duration;
        hasPhysics = false;
        tint = prefs.color() < 0 ? 0x8125bd : prefs.color();
        var textures = smokeSprites();

        // Keep the footprint covered on lower particle settings by widening the remaining puffs.
        float quality = switch (setting) { case ALL -> 1; case DECREASED -> .68f; case MINIMAL -> .36f; };
        var cells = field.cells();
        if (cells.isEmpty()) return;
        int count = Mth.clamp(Math.round(cells.size() * quality * prefs.amount()), 12, 1050);
        float width = Math.max(1.8f, 1.85f * Mth.sqrt((float) cells.size() / count)) * prefs.size();
        setBoundingBox(field.bounds().inflate(width * 2 + 2));
        random.setSeed(Mth.getSeed(Mth.floor(x), Mth.floor(y), Mth.floor(z)));
        // Sample across the sorted costs so both the center and the ends of passages get smoke.
        for (int i = 0; i < count; i++) {
            var cell = cells.get(i * cells.size() / count);
            double px = cell.x() + .2 + random.nextFloat() * .6;
            double pz = cell.z() + .2 + random.nextFloat() * .6;
            float reach = cell.narrow() ? field.range().tunnel() : field.range().open();
            float height = Math.min(cell.height() - .2f, Math.min(3.6f, .9f + (1 - cell.cost()) * reach * .72f));
            boolean high = (i & 1) == 1;
            double py = cell.y() + (high ? height * (.68 + random.nextFloat() * .28) : .55 + random.nextFloat() * .45);
            float phase = random.nextFloat() * Mth.TWO_PI;
            float shade = (high ? .90f : .67f) + random.nextFloat() * .20f;
            float size = cell.narrow() ? Math.min(width, 1.6f * prefs.size()) : width;
            puffs.add(new Puff(textures[random.nextInt(textures.length)], px, py, pz,
                size * (.96f + random.nextFloat() * .35f), phase, shade, cell.cost()));
        }
    }

    @Override public void tick() {
        if (++age >= lifetime) remove();
    }

    // SingleQuadParticle would cull the entire cloud using the last puff's size.
    @Override public AABB getRenderBoundingBox(float partial) { return getBoundingBox(); }

    @Override public void render(VertexConsumer buffer, Camera camera, float partial) {
        var eye = camera.getPosition();
        var view = camera.getLookVector();
        // A translucent rim must never write depth before the opaque smoke behind it.
        for (var p : puffs)
            p.depth = (p.x - eye.x) * view.x + (p.y - eye.y) * view.y + (p.z - eye.z) * view.z;
        puffs.sort(FAR_FIRST);
        var rotation = new Quaternionf();
        float t = age + partial;
        float front = CorruptorGas.spread(t + .5f);
        float end = (lifetime - t) / Math.min(48f, lifetime * .20f);
        for (var p : puffs) {
            if (p.depth < .9) break;
            // Roll each puff out from the center as the gas reaches its patch of terrain.
            float growth = Mth.clamp((front - p.delay + .065f) / .085f, 0, 1);
            if (growth == 0) continue;
            float wave = t * .046f + p.phase;
            float fade = Mth.clamp(end * 1.65f - .45f * p.delay - .18f * Mth.sin(p.phase), 0, 1);
            if (fade == 0) continue;
            float disperse = 1 - fade;
            float travel = .99f + .01f * growth;
            double px = Mth.lerp(travel, x, p.x) + (.23 + disperse) * Mth.sin(wave);
            double py = p.y + .29 * Mth.sin(wave * 1.24f) + 1.6 * disperse;
            double pz = Mth.lerp(travel, z, p.z) + (.23 + disperse) * Mth.cos(wave);
            // Use depth rather than distance so the edges of a large puff can't cover the camera.
            float depth = (float) ((px - eye.x) * view.x + (py - eye.y) * view.y + (pz - eye.z) * view.z);
            float near = Mth.clamp((depth - 2.05f) / 1.65f, 0, 1);
            if (near == 0) continue;
            setAlpha(fade * near);
            quadSize = p.width * growth * (.96f + .09f * Mth.sin(wave + 1.6f)) * (.52f + .48f * fade);
            setSprite(p.texture);
            float light = p.shade * (.94f + .06f * Mth.cos(wave)) / 255;
            setColor((tint >> 16) * light, (tint >> 8 & 255) * light, (tint & 255) * light);
            renderRotatedQuad(buffer, rotation.set(camera.rotation()).rotateZ(.34f * Mth.sin(wave * .65f)),
                (float) (px - eye.x), (float) (py - eye.y), (float) (pz - eye.z), partial);
        }
    }

    @Override public float getQuadSize(float partial) { return quadSize; }
    @Override protected int getLightColor(float partial) { return LightTexture.FULL_BRIGHT; }
    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
}
