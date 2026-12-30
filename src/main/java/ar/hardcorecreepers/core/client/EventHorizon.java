package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.CreeperBlast;
import ar.hardcorecreepers.core.Singularity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;

/** Full-bright, animated accretion disk. The orbiting debris lives in world space. */
public final class EventHorizon extends TextureSheetParticle {
    private final SpriteSet frames;
    private final float radius;
    private final double rotation;
    private final Vec3 face, side, up;
    private final int points;
    private final BlastPreferences prefs;

    static EventHorizon create(ClientLevel level, double x, double y, double z, SpriteSet frames, double power, int ticks, double scale) {
        var prefs = BlastPreferences.of(CreeperBlast.Variant.SINGULARIDAD);
        if (prefs.amount() == 0) return null;
        // The sign carries the charge bit. Both disks have exactly the same diameter.
        return new EventHorizon(level, x, y, z, frames, Mth.clamp(power, 1, 16), ticks, prefs,
            (float)Mth.clamp(Math.abs(scale), 1, 1.9), scale<0);
    }

    // SpriteSet order matches design/singularidad.cjs. Zero ticks selects the local impact flash.
    private static final int DISK_FRAMES = 40, FLASH_FRAMES = 30;
    static final int STAR = DISK_FRAMES + FLASH_FRAMES, GRAIN = STAR + 1;
    // Only the visual tail extends past impact. The disk must close on the server's hit tick.
    private static final int FLASH_PEAK = 7, AFTERGLOW = 39;
    private static final int ELECTRIC_DISK=GRAIN+1;
    static final int LAST=GRAIN+2;
    private final boolean burst;
    private final int grid;
    private int cell;

    private void frame(int index) {
        cell = grid==1 ? 0 : index;
        int sprite = grid==1 ? (burst ? DISK_FRAMES : 0)+index : burst ? LAST : ELECTRIC_DISK;
        setSprite(frames.get(sprite,LAST));
    }

    private float u(int x) { return Mth.lerp((cell%grid+x)/(float)grid,super.getU0(),super.getU1()); }
    private float v(int y) { return Mth.lerp((cell/grid+y)/(float)grid,super.getV0(),super.getV1()); }
    @Override protected float getU0() { return u(0); }
    @Override protected float getU1() { return u(1); }
    @Override protected float getV0() { return v(0); }
    @Override protected float getV1() { return v(1); }
    private final int tint;

    private EventHorizon(ClientLevel level, double x, double y, double z, SpriteSet frames,
                         double power, int ticks, BlastPreferences prefs, float scale, boolean electric) {
        super(level, x, y + .75, z);
        this.frames = frames;
        this.prefs = prefs;
        if (scale>1) HorizonEffects.matchWell(new Vec3(x,y,z),electric);
        tint = electric ? 0x99F4FF : prefs.color();
        grid = electric ? (ticks == 0 ? 6 : 7) : 1;
        burst = ticks == 0;
        var setting = Minecraft.getInstance().options.particles().get();
        boolean minimal = setting == ParticleStatus.MINIMAL;
        int count = 4 + (int)Math.ceil(power * .75);
        if (setting == ParticleStatus.DECREASED) count = (count + 1) / 2;
        points = minimal ? 1 : Math.max(1, Math.round(count * prefs.amount()));
        rotation = random.nextDouble() * Math.TAU;
        face = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(this.x, this.y, this.z).normalize();
        side = Math.abs(face.y) > .999 ? new Vec3(1, 0, 0) : new Vec3(face.z, 0, -face.x).normalize();
        up = face.cross(side).normalize();
        float size = (float)(.68 + .13 * Math.sqrt(power));
        radius = Mth.clamp((minimal ? 2.4f : 5.35f) * size * prefs.size() * scale, .5f, 12f);
        lifetime = burst ? Math.round((FLASH_PEAK + AFTERGLOW) * prefs.duration()) : Math.clamp(ticks, 2, 120);
        hasPhysics = false;
        quadSize = burst ? radius * 1.45f : radius;
        frame(0);
    }

    @Override public float getQuadSize(float partialTick) {
        if (burst) return quadSize;
        float elapsed = age + partialTick;
        float u = Mth.clamp(Math.min(elapsed / Singularity.OPEN_TICKS,
            (lifetime - elapsed) / Singularity.CLOSE_TICKS), 0f, 1f);
        return radius * (.035f + .965f * u * u * (3 - 2 * u));
    }

    @Override public void tick() {
        if (++age >= lifetime) {
            remove();
            return;
        }
        if (burst) {
            // Keep the first flash sharp, then stretch only the fading frames.
            float elapsed = age * (FLASH_PEAK + AFTERGLOW) / (float)lifetime;
            float tail = Math.max(0, (elapsed - FLASH_PEAK) / AFTERGLOW);
            int frame = (int)(Math.min(elapsed, FLASH_PEAK) + tail * (FLASH_FRAMES - FLASH_PEAK));
            frame(frame);
            setAlpha(1 - tail * tail);
            if (age == 1 && points > 1) releaseDust();
            if (elapsed <= FLASH_PEAK) scatterStars();
            return;
        }
        float t = (float)age / lifetime;
        oRoll = roll;
        roll = .22f * t * t;
        frame(age * DISK_FRAMES / lifetime);
        if (age >= lifetime - 1) return;
        // Seed the first arc so the pull is visible as soon as the disk opens.
        if (age == 1) {
            for (int i = 1; i <= 5; i++) emitArc(i);
        }
        emitArc(0);
    }

    private void emitArc(int lead) {
        int span = Math.min(16, lifetime - age + lead);
        if (lead >= span) return;
        emitStream(lead, span, false);
        emitStream(lead, span, true);
    }

    private void emitStream(int lead, int span, boolean ground) {
        // Two long streams above the terrain and three around the disk.
        int arms = ground ? 2 : 3;
        int count = Math.min(ground ? 22 : 26, points * 2);
        double reach = radius * (ground ? 1.52 : 1.26) * Math.min(1, span / 12.0);
        for (int i = 0; i < count; i++) {
            double offset = (i + random.nextDouble()) / count;
            double phase = (i + age) % arms * Math.TAU / arms;
            double angle = rotation + phase + (age - lead - offset) * (ground ? .18 : .155);
            boolean stray = random.nextInt(ground ? 6 : 5) == 0;
            if (stray) angle += random.nextDouble() * (ground ? .75 : 1.5);
            double distance = reach * (.94 + .14 * random.nextDouble());
            var grain = new Infall(this, angle, distance, lead, span, offset, stray, ground);
            Minecraft.getInstance().particleEngine.add(grain);
        }

        // Occasional bright fragments leave a short, tapered trail along the same curve.
        if (lead != 0 || points < 4 || span < 5 || age % 3 != (ground ? 0 : 1)) return;
        double angle = rotation + age * 2.4;
        for (int i = 0; i < 5; i++) {
            var spark = new Infall(this, angle, reach * 1.16, 0, span, .9 - i * .22, false, ground);
            spark.trailSize(i, prefs.size());
            Minecraft.getInstance().particleEngine.add(spark);
        }
    }

    // Keep the orbit plane fixed at birth. Moving the camera never drags the particles.
    private static final class Infall extends TextureSheetParticle {
        private final EventHorizon disk;
        private final double angle, distance, offset;
        private final boolean ground;

        Infall(EventHorizon disk, double angle, double distance, int lead, int span, double offset, boolean stray, boolean ground) {
            super(disk.level, disk.x, disk.y, disk.z);
            this.disk = disk;
            this.angle = angle;
            this.distance = distance;
            this.offset = offset;
            this.ground = ground;
            age = lead;
            lifetime = span;
            hasPhysics = false;
            boolean glint = random.nextInt(12) == 0;
            setSprite(disk.frames.get(glint ? STAR : GRAIN, LAST));
            quadSize = (glint ? .15f : .045f + .05f * random.nextFloat()) * disk.prefs.size();
            if (stray) quadSize *= .72f;
            if (ground) quadSize *= .76f;
            positionOnSpiral();
            xo = x; yo = y; zo = z;
        }

        private void trailSize(int index, float scale) {
            setSprite(disk.frames.get(index == 0 ? STAR : GRAIN, LAST));
            quadSize = (index == 0 ? .24f : .12f - .019f * index) * scale;
        }

        private void positionOnSpiral() {
            double u = (age + offset) / lifetime;
            double a = angle + (ground ? 4.25 : 3.25) * u + 2.3 * u * u;
            double collapse = Math.min(1, (disk.lifetime - disk.age) / (double)Singularity.CLOSE_TICKS);
            double r = distance * (1 - u * u) * collapse;
            if (ground) {
                // Stay close to the terrain on the outer arc, then curl up into the core.
                double drop = (1.96 + .11 * Math.sin(3 * a)) * (1 - u * u * u) * collapse;
                setPos(disk.x + r * Math.cos(a), disk.y - drop, disk.z + r * Math.sin(a));
            } else {
                positionOnDisk(r, a);
            }
            int tint = disk.tint;
            if (tint >= 0) setColor((tint >> 16) / 255f, (tint >> 8 & 255) / 255f, (tint & 255) / 255f);
            else setColor((float)(.54 + .46*u), (float)(.25 + .75*u), 1);
        }

        private void positionOnDisk(double r, double a) {
            double horizontal = r * Math.cos(a);
            double vertical = r * Math.sin(a) * .78;
            // Compress the lower arc just above the ground.
            if (vertical < -1.5) vertical = -1.5 - .75 * Math.tanh((-vertical - 1.5) / .75);
            double depth = r * (.08 + .16 * Math.sin(2 * a));
            var side = disk.side;
            var up = disk.up;
            var face = disk.face;
            setPos(disk.x + horizontal * side.x + vertical * up.x + depth * face.x,
                   disk.y + horizontal * side.y + vertical * up.y + depth * face.y,
                   disk.z + horizontal * side.z + vertical * up.z + depth * face.z);
        }

        @Override public void tick() {
            if (++age >= lifetime || !disk.isAlive()) {
                remove();
                return;
            }
            xo = x; yo = y; zo = z;
            positionOnSpiral();
        }

        @Override public float getQuadSize(float partialTick) {
            return quadSize * Mth.clamp((lifetime - age - partialTick) * .45f, 0, 1);
        }

        @Override protected int getLightColor(float partialTick) { return LightTexture.FULL_BRIGHT; }
        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }

    private void releaseDust() {
        // Emit once per impact. The same particles form the wave and its lingering dust.
        int count = Math.min(420, 32 * points);
        var engine = Minecraft.getInstance().particleEngine;
        var center = new Vec3(x, y, z);
        float size = prefs.size(), duration = prefs.duration();
        for (int i = 0; i < count; i++) {
            double a = rotation + Math.TAU * (i + random.nextDouble() * .8) / count;
            double ripple = Math.sin(7 * a) + .55 * Math.cos(11 * a);
            if (ripple < -1.23 && random.nextBoolean()) continue;
            double reach = radius * (1.78 + .095 * ripple - random.nextDouble() * .115);
            boolean glint = random.nextInt(11) == 0;
            var sprite = frames.get(glint ? STAR : GRAIN, LAST);
            engine.add(new CosmicDust(level, center, sprite, glint, a, reach, ripple, size, duration, tint));
        }
    }

    private void scatterStars() {
        for (int i = 0; i < points; i++) {
            double a = rotation + Math.TAU * (i + random.nextDouble()) / points;
            double elevation = random.nextDouble() * 1.3 - .35;
            double speed = .15 + .64 * random.nextDouble();
            var star = new Stardust(level, x, y, z, frames, prefs, tint);
            star.setParticleSpeed(Math.cos(a) * speed * Math.cos(elevation),
                speed * Math.sin(elevation), Math.sin(a) * speed * Math.cos(elevation));
            Minecraft.getInstance().particleEngine.add(star);
        }
    }

    private static final class Stardust extends TextureSheetParticle {
        Stardust(ClientLevel level, double x, double y, double z, SpriteSet frames, BlastPreferences prefs, int tint) {
            super(level, x, y, z);
            setSprite(frames.get(STAR, LAST));
            quadSize = (.09f + random.nextFloat() * .23f) * prefs.size();
            lifetime = Math.round((18 + random.nextInt(27)) * prefs.duration());
            hasPhysics = false;
            friction = .90f;
            if (tint >= 0) setColor((tint >> 16) / 255f, (tint >> 8 & 255) / 255f, (tint & 255) / 255f);
            else if (random.nextBoolean()) setColor(.77f, .58f, 1f);
        }

        @Override public float getQuadSize(float partialTick) {
            float t = (age + partialTick) / lifetime;
            return quadSize * Mth.clamp(Math.min(t * 6, (1 - t) * 1.5f), 0, 1);
        }

        @Override protected int getLightColor(float partialTick) { return LightTexture.FULL_BRIGHT; }
        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }

    @Override protected int getLightColor(float partialTick) { return LightTexture.FULL_BRIGHT; }
    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
}
