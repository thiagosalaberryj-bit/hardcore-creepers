package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.CloudSpread;
import ar.hardcorecreepers.core.CorruptorGas;
import ar.hardcorecreepers.core.CreeperBlast.Variant;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Ground-hugging gas in the world and moving wisps in first person. */
@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class GasMist {
    private static final ResourceLocation SMOKE = ResourceLocation.parse("hc5core:textures/particle/gas_0.png");
    private static final ResourceLocation PUFF = ResourceLocation.parse("hc5core:textures/particle/gas_4.png");
    private static final Map<AreaEffectCloud, Hiss> clouds = new HashMap<>();
    private static final Map<BlockPos, GasCloud> bursts = new HashMap<>();
    private static float density;

    private GasMist() {}

    private static final class Hiss extends AbstractTickableSoundInstance {
        private final AreaEffectCloud cloud;
        private final CloudSpread field;
        private long expires;
        private long started;
        private float strength;
        private GasCloud smoke;

        Hiss(AreaEffectCloud cloud, CloudSpread field) {
            super(CorruptorGas.HISS.value(), SoundSource.HOSTILE, RandomSource.create());
            this.cloud = cloud;
            this.field = field;
            x = cloud.getX();
            y = cloud.getY() + .8;
            z = cloud.getZ();
            looping = true;
            volume = .01f;
        }

        float depth(Vec3 point) {
            return field.depth(point, CorruptorGas.spread(cloud.level().getGameTime() - started));
        }

        boolean gone() {
            return cloud.isRemoved() || Minecraft.getInstance().level != cloud.level()
                || cloud.level().getGameTime() >= expires;
        }

        @Override public void tick() {
            if (gone()) {
                stop();
                return;
            }
            volume = .85f * strength * BlastPreferences.of(Variant.CORRUPTOR).volume();
            if (MistVisuals.active()) volume *= BlastPreferences.EVENTS.mist.warning();
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            clouds.clear();
            bursts.clear();
            density = 0;
            return;
        }
        if (mc.isPaused()) return;
        bursts.values().removeIf(smoke -> !smoke.isAlive());
        clouds.values().removeIf(sound -> {
            if (!sound.gone()) return false;
            if (sound.smoke != null) sound.smoke.remove();
            return true;
        });
        float target = 0;
        if (mc.player.isAlive() && !mc.player.isSpectator()) {
            for (var sound : clouds.values()) {
                float depth = sound.depth(mc.player.position());
                if (depth > 0) target = Math.max(target, sound.strength * Math.min(1, .35f + depth * .38f));
            }
        }
        density = Mth.approach(density, target, target > density ? .15f : .075f);
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Pre event) {
        var mc = Minecraft.getInstance();
        if (density <= 0 || mc.level == null || mc.screen != null || !mc.options.getCameraType().isFirstPerson()) return;
        GuiGraphics g = event.getGuiGraphics();
        float t = (mc.level.getGameTime() % 120 + event.getPartialTick().getGameTimeDeltaPartialTick(false)) / 120;
        int w = g.guiWidth(), h = g.guiHeight();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // Draw behind the hotbar. The bank stays low in the middle.
        g.setColor(.72f, .32f, .95f, .4f * density);
        for (int i = -2; i <= 2; i++) {
            float rise = .22f + .04f * i * i + .032f * Mth.sin(t * Mth.TWO_PI * 2 + i * 2);
            g.blit(SMOKE, w / 3 + i * w / 5, h - Math.round(h * rise), w / 3, h / 2, 0f, 0f, 12, 12, 12, 12);
        }
        // Small puffs drift up independently, expanding as they dissolve.
        for (int i = 0; i < 12; i++) {
            float age = (t * 2 + i / 12f) % 1f;
            float x = (i * 7 % 12 + .5f) / 12 + .065f * Mth.sin(age * 5 + i);
            float y = 1 - age * (.64f + .1f * (i % 4));
            int size = Math.round(h * (.09f + .15f * age + .025f * (i % 3)));
            g.setColor(.89f, .57f, 1, .24f * density * Mth.sin(age * Mth.PI));
            g.blit(i % 2 == 0 ? SMOKE : PUFF, Math.round(x * w) - size / 2, Math.round(y * h) - size / 2,
                size, size, 0f, 0f, 12, 12, 12, 12);
        }
        g.setColor(1, 1, 1, 1);
        g.flush();
        RenderSystem.disableBlend();
    }

    static void burst(ClientLevel level, double x, double y, double z, CloudSpread.Range range, BlastPreferences prefs,
                      ParticleStatus setting) {
        var field = new CloudSpread(level, BlockPos.containing(x, y, z), range);
        var smoke = new GasCloud(level, x, y, z, field, 0, 3 * CorruptorGas.PERIOD, prefs, setting);
        var previous = bursts.put(BlockPos.containing(x, y, z), smoke);
        if (previous != null) previous.remove();
        Minecraft.getInstance().particleEngine.add(smoke);
    }

    public static void pulse(AreaEffectCloud cloud, int age, int duration, CloudSpread.Range range) {
        var mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null || cloud.level() != level || duration <= age
            || mc.player.distanceToSqr(cloud) > Mth.square(range.tunnel() + 64)) return;
        float fade = Math.min(1f, (duration - age) / (duration * .32f));
        var sound = clouds.get(cloud);
        boolean start = sound == null;
        if (start) {
            sound = new Hiss(cloud, new CloudSpread(level, cloud.blockPosition(), range));
            clouds.put(cloud, sound);
        }
        sound.strength = fade;
        sound.started = level.getGameTime() - age;
        sound.expires = level.getGameTime() + Math.min(duration - age, CorruptorGas.PERIOD + 6);
        if (start) mc.getSoundManager().play(sound);

        var prefs = BlastPreferences.of(Variant.CORRUPTOR);
        if (prefs.amount() == 0) return;
        var setting = mc.options.particles().get();
        if (sound.smoke == null || !sound.smoke.isAlive()) {
            // Resample the floor after terrain damage, without drawing the fading burst over it.
            var burst = bursts.remove(cloud.blockPosition());
            if (burst != null) burst.remove();
            sound.smoke = new GasCloud(level, cloud.getX(), cloud.getY(), cloud.getZ(), sound.field,
                age, duration, prefs, setting);
            mc.particleEngine.add(sound.smoke);
        }
        if (setting == ParticleStatus.MINIMAL) return;
        var cells = sound.field.cells();
        if (cells.isEmpty()) return;
        float rate = setting == ParticleStatus.ALL ? 1 : .56f;
        int count = Math.round(Math.min(32, cells.size() * .07f + 1) * rate * prefs.amount() * fade);
        for (int i = 0; i < count; i++) {
            var cell = cells.get(level.random.nextInt(cells.size()));
            if (cell.cost() > CorruptorGas.spread(age)) continue;
            double a = i * 2.4 + age * .075;
            double x = cell.x() + .5, z = cell.z() + .5;
            double y = cell.y() + .16 + level.random.nextDouble() * Math.min(3.4, cell.height() * .65);
            // Like the trophy, lift short curling trails at different heights instead of marking a perimeter.
            double lift = .7 + level.random.nextDouble() * 1.5;
            for (int j = 0; j < 4; j++) {
                double turn = a + j * .55;
                var wisp = mc.particleEngine.createParticle(ParticleTypes.WITCH,
                    x + Math.sin(turn) * .16, y + j * .16 * lift, z + Math.cos(turn) * .16, 0, 0, 0);
                if (wisp == null) continue;
                wisp.setColor(.55f + j * .07f, .14f + j * .06f, .8f);
                wisp.setParticleSpeed(.015 * Math.cos(turn), .056 * lift, -.015 * Math.sin(turn));
                wisp.setLifetime(Math.min(duration - age, 26 + j * 2));
                wisp.scale((1.05f - j * .16f) * fade);
            }
        }
    }

    // Block sightlines to the sky and distant terrain when looking out of the core, in any direction.
    static float inside(Camera camera) {
        if (clouds.isEmpty() || camera.getFluidInCamera() != FogType.NONE) return 0;
        var eye = camera.getPosition();
        var viewer = camera.getEntity();
        var feet = viewer != null && viewer.isAlive() && !viewer.isSpectator() ? viewer.position() : eye;
        float amount = 0;
        for (var sound : clouds.values()) {
            if (sound.gone()) continue;
            float front = CorruptorGas.spread(sound.cloud.level().getGameTime() - sound.started);
            amount = Math.max(amount, sound.strength * sound.field.obscurity(eye, feet, front));
        }
        return amount;
    }

    // Vanilla celestial bodies and cloud layers are drawn separately from terrain fog.
    public static boolean hidesSky(Camera camera) {
        return inside(camera)>=.75f;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void color(ViewportEvent.ComputeFogColor event) {
        float f = inside(event.getCamera());
        if (f <= 0) return;
        event.setRed(Mth.lerp(f, event.getRed(), .25f));
        event.setGreen(Mth.lerp(f, event.getGreen(), .06f));
        event.setBlue(Mth.lerp(f, event.getBlue(), .39f));
    }

    // Regional fog cancels RenderFog to commit its distances. Tighten those distances last.
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void fog(ViewportEvent.RenderFog event) {
        float f = inside(event.getCamera());
        float far = event.getFarPlaneDistance();
        if (f <= 0 || far <= 0) return;
        float limit = Math.min(far, 1 / Mth.lerp(f, 1 / far, 1 / 4.8f));
        event.setFogShape(com.mojang.blaze3d.shaders.FogShape.SPHERE);
        event.setFarPlaneDistance(limit);
        event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(), limit * .26f));
        event.setCanceled(true);
    }
}
