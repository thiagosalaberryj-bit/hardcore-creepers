package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.Core;
import ar.hardcorecreepers.core.CreeperBlast;
import ar.hardcorecreepers.core.CreeperBlast.Variant;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import org.joml.Vector3f;

/** A short-lived vanilla-style explosion emitter. All children stay local to this client. */
@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class BlastEmitter extends NoRenderParticle {
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1, .8f, .05f), 1.4f);
    private static final DustParticleOptions GREEN = new DustParticleOptions(new Vector3f(.1f, .6f, .12f), 1.6f);
    private static final DustParticleOptions RED = new DustParticleOptions(new Vector3f(.95f, .08f, .04f), 1.4f);
    static final DustParticleOptions PURPLE = new DustParticleOptions(new Vector3f(.58f, .08f, .7f), 1.8f);

    private static long shakeStart;
    private static float impulse;

    @SubscribeEvent
    public static void camera(net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles event) {
        ClientLevel world = Minecraft.getInstance().level;
        if (impulse <= 0 || world == null) return;
        double elapsed = world.getGameTime() - shakeStart + event.getPartialTick();
        if (elapsed >= 8 || elapsed < 0) {
            impulse = 0;
            return;
        }
        double decay = 1 - elapsed / 8;
        event.setRoll(event.getRoll() + (float)(impulse * Math.sin(elapsed * 1.8) * decay * decay));
    }

    private final Variant variant;
    private final SpriteSet cloudSprites;
    private final double radius;
    private final double rotation;
    private final float size;
    private final int spokes;
    private final boolean minimal, electric, sandBurst;
    private final BlastPreferences preferences;
    private final int color;

    @SubscribeEvent
    public static void register(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(CreeperBlast.HORIZON.get(), sprites -> {
            WellDust.grains=sprites;
            return (type, level, x, y, z, power, duration, unused) ->
                EventHorizon.create(level, x, y, z, sprites, power, (int)duration, unused);
        });
        event.registerSpriteSet(CreeperBlast.TYPE.get(), sprites -> {
            WindVisuals.cloudSprites = sprites;
            return (blast, level, x, y, z, dx, dy, dz) -> new BlastEmitter(blast, level, x, y, z, sprites);
        });
    }

    private BlastEmitter(CreeperBlast blast, ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        variant = blast.variant();
        preferences = BlastPreferences.of(variant);
        boolean darkFlash = variant == Variant.FLASHBANG && BlastPreferences.darkFlash();
        electric = blast.electric();
        color = electric ? 0x9CEFFF : darkFlash ? 0x394153 : preferences.color();
        cloudSprites = sprites;
        // Visual footprint only. Bound the cost even at maximum charged power.
        double power = Mth.clamp(blast.power(), 1, 16);
        radius = blast.collapseBurst() ? Math.min(24, blast.power()) * .96 : .45 + .66 * power;
        size = (float) (.68 + .13 * Math.sqrt(power));
        rotation = random.nextDouble() * Math.TAU;
        ParticleStatus setting = Minecraft.getInstance().options.particles().get();
        minimal = setting == ParticleStatus.MINIMAL;
        int count = 4 + (int) Math.ceil(power * .75);
        int baseCount = switch (setting) {
            case ALL -> count;
            case DECREASED -> (count + 1) / 2;
            case MINIMAL -> 3;
        };
        spokes = minimal ? baseCount : Math.max(1, Math.round(baseCount * preferences.amount()));
        sandBurst = variant == Variant.DEMOLEDOR && blast.burst() == CreeperBlast.SAND_BURST;
        if (sandBurst) WindVisuals.sandWave(level, new net.minecraft.world.phys.Vec3(x,y,z));
        if (preferences.amount() == 0) {
            remove();
            return;
        }
        lifetime = switch (variant) {
            case SINGULARIDAD -> ticks(22);
            case FLASHBANG -> 3;
            case ACECHADOR -> 4;
            case KAMIKAZE -> 5;
            case CAZADOR -> 6;
            case NORMAL, EMBOSCADOR -> 7;
            case FANTASMA, TEMPESTAD, CORRUPTOR -> 9;
            case DEMOLEDOR -> 13;
        };

        if (variant == Variant.SINGULARIDAD) {
            double burst = blast.collapseBurst() ? Math.min(1.9, 1.25 + blast.power() / 36) : 1;
            Minecraft.getInstance().particleEngine.createParticle(CreeperBlast.HORIZON.get(), x, y + 1.65, z, power, 0, electric ? -burst : burst);
            return;
        }
        if (variant == Variant.CORRUPTOR) {
            // Cover the interval before the server identifies the lingering cloud.
            GasMist.burst(level, x, y, z, Core.corruptorRange(), preferences, setting);
            return;
        }
        puff(0, 1.15 * size, 0, size * 1.15f, 0xFFFFFF);
        if (variant == Variant.DEMOLEDOR && !minimal) {
            puff(0, .55, 0, size * 1.7f, 0xFFF4D7);
            if (preferences.shake() > 0) {
                var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
                double distance = camera.getPosition().distanceTo(new net.minecraft.world.phys.Vec3(x, y, z));
                if (distance < radius * 2) {
                    shakeStart = level.getGameTime();
                    impulse = (float)(.6 * preferences.shake() * (1 - distance / (radius * 2)));
                }
            }
        }
        if (variant == Variant.FLASHBANG && !minimal && !darkFlash) {
            level.addParticle(ParticleTypes.FLASH, x, y + .9, z, 0, 0, 0);
        }
    }

    @Override
    public void tick() {
        if (!isAlive()) return;
        double t = (age + 1.0) / lifetime;
        if (variant == Variant.SINGULARIDAD) {
            singularityRing(t);
            if (++age >= lifetime) remove();
            return;
        }
        double front = radius * (1 - (1 - t) * (1 - t));
        if (variant == Variant.CORRUPTOR) {
            if (++age >= lifetime) {
                if (!minimal && !MistVisuals.active()) SkullPuff.release(level, x, y, z, size);
                remove();
            }
            return;
        }
        if (!minimal && variant == Variant.KAMIKAZE) {
            if (age == 0 || age == 2) fireRing();
            if (age == 1) puff(0, 1.45 * size, 0, size * 1.25f, 0xFFF2B5);
        }
        if (!minimal && variant == Variant.DEMOLEDOR) {
            front *= 1.28;
            // The sand front replaces the low smoke wave, but the mushroom still rises at the origin.
            if (!sandBurst && age == 0) SmokeWave.release(level, cloudSprites, new net.minecraft.world.phys.Vec3(x, y, z),
                radius, spokes, rotation);
            if (age == 3) DemolisherSmoke.release(level, cloudSprites, new net.minecraft.world.phys.Vec3(x, y, z),
                radius * 1.21, spokes);
        }
        if (!minimal && variant == Variant.DEMOLEDOR && age % 2 == 0) {
            double drift = radius * t * .24;
            double angle = rotation + age * 2.4 + random.nextDouble();
            puff(Math.cos(angle) * drift, 1 + radius * t * .78, Math.sin(angle) * drift,
                size * (float)(1.55 - .75 * t), t < .35 ? 0xFFF2DE : 0xB5ACA1);
        }
        for (int i = 0; i < spokes; i++) {
            double angle = rotation + Math.TAU * (i + random.nextDouble() * .25) / spokes;
            if (variant == Variant.TEMPESTAD) angle += t * 1.7;
            if (variant == Variant.FANTASMA) angle += t * (i % 2 == 0 ? .55 : -.55);
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);
            double reach = front * (.8 + random.nextDouble() * .25);
            // Stagger neighboring puffs so the center opens up as the wave spreads.
            if (minimal ? age == lifetime / 2 : (age + i) % 3 == 0) {
                wave(dx, dz, reach, t);
            }
            if (!minimal) accent(dx, dz, reach, t, i);
        }
        if (++age >= lifetime) remove();
    }

    private void singularityRing(double t) {
        if(electric && !minimal && age==0)
            StormSky.burst(new net.minecraft.world.phys.Vec3(x,y+2.4,z),rotation,Math.min(8,spokes),radius);
        // Broken, staggered fronts leave gaps for the stars and the terrain behind them.
        int n = minimal ? 3 : Math.min(40, spokes * 2);
        for (int wave = 0; wave < (minimal ? 1 : 3); wave++) {
            double u = (t - wave * .12) / .76;
            if (u <= 0 || u >= 1) continue;
            double front = radius * (1.85 - .30 * wave) * (1 - Math.pow(1 - u, 2.3));
            for (int i = 0; i < n; i++) {
                double a = rotation + Math.TAU * (i + .28 * age) / n;
                if (Math.sin(6*a + wave*2) + .61*Math.cos(9*a + wave) < -.55) continue;
                double r = front * (1 + .08*Math.sin(7*a + wave) + .065*Math.cos(11*a) - random.nextDouble()*.11);
                double dx = Math.cos(a), dz = Math.sin(a);
                double height = 2.4 - u + r * (.09 * dz + .05 * Math.sin(5*a + wave));
                boolean spark = random.nextInt(4) == 0;
                var p = spawn(spark ? ParticleTypes.END_ROD : PURPLE, dx*r, height, dz*r);
                if (p == null) continue;
                if (color < 0 && !spark) p.setColor(.85f - .3f * (float)u, .68f - .36f * (float)u, 1f);
                p.setLifetime(ticks(4 + random.nextInt(5)));
                p.scale(spark ? .9f : (float)(.48 + .25 * u));
                p.setParticleSpeed(dx * .14, random.nextDouble() * .12 - .04, dz * .14);
            }
        }
    }

    private void wave(double dx, double dz, double reach, double t) {
        double height = .35 + random.nextDouble() * size;
        float scale = size * (float) (1 - .55 * t);
        int tint = 0xEEEEEE;
        switch (variant) {
            case NORMAL -> height += t * 1.25;
            case ACECHADOR -> {
                height *= .65;
                tint = 0xFFF1BB;
            }
            case EMBOSCADOR -> {
                reach *= .75;
                height += t * t * 2;
                tint = 0xCEE6C9;
            }
            case DEMOLEDOR -> {
                height = .24 + random.nextDouble() * .42 + t * t * size;
                scale *= 1.35f;
                tint = t < .35 ? 0xFFF2D7 : 0xC5BFB7;
            }
            case CAZADOR -> {
                height += t * .65;
                scale *= .8f;
                tint = t < .5 ? 0xFFE2D8 : 0xDE9E91;
            }
            case KAMIKAZE -> {
                reach *= .7;
                height = .75 + .85 * (1 - t);
                tint = t < .5 ? 0xFFF1B0 : 0xFF823D;
            }
            case FANTASMA -> {
                height += t * 1.8;
                scale *= .75f;
                tint = 0xB8F9FF;
            }
            case TEMPESTAD -> {
                height += t * reach * .6;
                tint = t < .5 ? 0xF1FBFF : 0xBBDFFF;
            }
            case FLASHBANG -> scale *= .55f;
        }
        puff(dx * reach, height, dz * reach, scale, tint);
    }

    private void accent(double dx, double dz, double reach, double t, int i) {
        double lift = random.nextDouble();
        switch (variant) {
            case NORMAL -> {
                if ((age + i) % 2 == 0) trail(ParticleTypes.SMOKE, dx, dz, reach, .4 + lift, .045, .06);
            }
            case ACECHADOR -> trail(GOLD, dx, dz, reach, .25 + lift * .55, .18, .018);
            case EMBOSCADOR -> {
                if ((age + i) % 2 == 0) {
                    trail(GREEN, dx, dz, reach * .75, .2 + lift, .015, .06 + t * .14);
                } else {
                    // Use the vanilla fluttering leaf, tinted in two shades of foliage.
                    Particle leaf = spawn(ParticleTypes.CHERRY_LEAVES, dx * reach * .65, 1.2 + lift * 2, dz * reach * .65);
                    if (leaf != null) {
                        double drift = .045 + lift * .06;
                        leaf.setParticleSpeed(dx * drift, -.035 - random.nextDouble() * .06, dz * drift);
                        leaf.scale(2.6f);
                        if (color < 0) leaf.setColor(lift < .5 ? .22f : .42f, 1, .12f);
                        leaf.setLifetime(ticks(26 + random.nextInt(13)));
                    }
                }
            }
            case DEMOLEDOR -> {
                if (age == 0) debris(dx, dz);
                if (!sandBurst && age >= 5 && (age + i) % 3 == 0) {
                    trail(ParticleTypes.LARGE_SMOKE, dx, dz, reach * .65, .5 + lift * 2, .08, .15 + lift * .15);
                }
            }
            case CAZADOR -> {
                trail(RED, dx, dz, reach, .45 + t * 1.6, .24, .055);
                if (age == 1) trail(ParticleTypes.CRIT, dx, dz, reach + .45, 1.2, .35, .12);
                // Three staggered pairs of cuts, each on a different axis.
                if (age % 2 == 1 && (i == 0 || i == spokes / 2)) {
                    double angle = rotation + (age / 2) * Math.PI / 3 + (i == 0 ? 0 : Math.PI);
                    Particle slash = spawn(ParticleTypes.SWEEP_ATTACK, Math.cos(angle) * reach * .8,
                        1 + t * 1.65, Math.sin(angle) * reach * .8);
                    if (slash != null) {
                        slash.scale(1.35f);
                        if (color < 0) slash.setColor(1, .22f, .12f);
                    }
                }
            }
            case KAMIKAZE -> {
                if (age == 1) trail(ParticleTypes.LAVA, dx, dz, radius * .12, .9, .09 + lift * .13, .3 + lift * .2);
                if (age == 2) trail(ParticleTypes.LARGE_SMOKE, dx, dz, radius * .22, .85, .065, .12 + lift * .1);
                if (age == 4) trail(ParticleTypes.SMALL_FLAME, dx, dz, radius * .4, 1 + lift, .095, .1 + lift * .13);
            }
            case FANTASMA -> trail(ParticleTypes.SOUL_FIRE_FLAME, dx, dz, reach * (.55 + lift * .45),
                .5 + lift * 1.3, .04 + random.nextDouble() * .09, .045 + (1 - lift) * .14);
            case TEMPESTAD -> trail(ParticleTypes.ELECTRIC_SPARK, dx, dz, reach, .35 + lift * reach * .7, .07, .08 + lift * .07);
            case FLASHBANG -> trail(ParticleTypes.END_ROD, dx, dz, reach, .6 + lift, .12, (lift - .4) * .25);
        }
    }

    // Read only loaded terrain. Near a crater, sample progressively farther out to its rim.
    private void debris(double dx, double dz) {
        for (int ring = 1; ring <= 3; ring++) {
            double r = radius * ring * .36;
            BlockPos pos = BlockPos.containing(x + dx * r, y - .2, z + dz * r);
            if (!level.hasChunkAt(pos)) return;
            var state = level.getBlockState(pos);
            if (!state.isSolidRender(level, pos)) continue;
            var material = new BlockParticleOption(ParticleTypes.BLOCK, state);
            for (int j = 0; j < 2; j++) {
                Particle shard = spawn(material, dx * r, .24, dz * r);
                if (shard == null) continue;
                double speed = .11 + random.nextDouble() * .23;
                shard.setParticleSpeed(dx * speed, .21 + random.nextDouble() * .38, dz * speed);
                shard.scale(.85f + random.nextFloat() * .8f);
                shard.setLifetime(ticks(13 + random.nextInt(12)));
            }
            return;
        }
    }

    private void fireRing() {
        // The trailing flames rise as the leading edge skims the ground.
        int count = spokes * 3;
        for (int i = 0; i < count; i++) {
            double angle = rotation + Math.TAU * (i + (age == 0 ? 0 : .5)) / count;
            trail(ParticleTypes.FLAME, Math.cos(angle), Math.sin(angle), radius * .31, .35 + random.nextDouble() * .22,
                radius * .071, age == 0 ? .012 : .075 + random.nextDouble() * .06);
        }
    }

    @Nullable
    private Particle spawn(ParticleOptions type, double dx, double height, double dz) {
        Particle particle = Minecraft.getInstance().particleEngine.createParticle(type, x + dx, y + height, z + dz, 0, 0, 0);
        if (particle != null) {
            if (preferences.size() != 1) particle.scale(preferences.size());
            if (preferences.duration() != 1) particle.setLifetime(ticks(particle.getLifetime()));
            if (color >= 0) particle.setColor((color >> 16) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f);
        }
        return particle;
    }

    private int ticks(int original) {
        return Math.max(1, Math.round(original * preferences.duration()));
    }

    private void puff(double dx, double height, double dz, float scale, int tint) {
        Particle puff = spawn(ParticleTypes.EXPLOSION, dx, height, dz);
        if (puff == null) return;
        puff.scale(scale);
        if (color >= 0) tint = color;
        float light = (tint == 0xFFFFFF ? 1 : .68f + random.nextFloat() * .32f) / 255;
        puff.setColor((tint >> 16) * light, (tint >> 8 & 255) * light, (tint & 255) * light);
    }

    private void trail(ParticleOptions type, double dx, double dz, double distance, double height,
                       double speed, double rise) {
        Particle particle = spawn(type, dx * distance, height, dz * distance);
        if (particle == null) return;
        particle.setParticleSpeed(dx * speed, rise, dz * speed);
        if (type == ParticleTypes.SOUL_FIRE_FLAME) particle.scale(1.65f);
        if (type == ParticleTypes.FLAME) particle.scale(2.2f);
        particle.setLifetime(ticks(switch (variant) {
            case KAMIKAZE -> type == ParticleTypes.FLAME ? 12 + random.nextInt(4) : 14 + random.nextInt(7);
            case TEMPESTAD -> 24 + random.nextInt(11);
            case CORRUPTOR, DEMOLEDOR -> 18 + random.nextInt(10);
            default -> 7 + random.nextInt(6);
        }));
    }
}
