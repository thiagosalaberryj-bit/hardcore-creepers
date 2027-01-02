package ar.hardcorecreepers.core.client;

import static ar.hardcorecreepers.core.BlastPreferences.EVENTS;

import ar.hardcorecreepers.core.Wind;
import ar.hardcorecreepers.core.WorldEvent;
import ar.hardcorecreepers.core.ToxicTrail;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.joml.Vector3f;

@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class WindVisuals {
    private static final DustParticleOptions SAND = new DustParticleOptions(new Vector3f(.90f,.48f,.15f), 1.25f);
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1,.73f,.31f), 1.45f);
    private static final List<SandWave> waves = new ArrayList<>();
    static SpriteSet cloudSprites;
    private static final List<Puff> puffs = new ArrayList<>();
    private static int ttl;
    private static float strength;
    private static boolean pressed;
    private static int rising;
    private static int trailCooldown;
    private static final int GRIT_TICKS = 10 * 20;
    private static int grit;

    public static float intensity() { return strength > 0 ? strength * EVENTS.sand.atmosphere() : 0; }

    static WorldEvent regionalEvent(int kind) {
        return switch(kind) {
            case Wind.WEATHER -> WorldEvent.SAND;
            case Wind.FOREST -> WorldEvent.FOREST;
            case Wind.MIST -> WorldEvent.MIST;
            case Wind.VISITORS -> WorldEvent.VISITORS;
            case Wind.DEPTHS -> WorldEvent.DEPTHS;
            default -> null;
        };
    }

    public static void receive(int kind, int value, Vec3 pos) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        var region = regionalEvent(kind);
        if (region != null && value > 0 && EVENTS.timers.get()) {
            mc.player.displayClientMessage(PhaseClock.regionalTime(region, value), true);
        }
        if (kind == Wind.SEISMIC) {
            SeismicVisuals.progress(value, (int)pos.x, pos.y > 0);
        } else if (kind == Wind.SHOCK) {
            SeismicVisuals.shock(pos,value);
        } else if (kind == Wind.REGIONAL_SCORE) {
            var event=regionalEvent(value);
            if (event!=null) EventMusic.regional(event,(int)pos.x,(long)pos.y);
        } else if (kind == Wind.LIFT) {
            HorizonEffects.suspend(value,pos);
        } else if (kind == Wind.COLLAPSE_SKY) {
            ar.hardcorecreepers.core.CollapseAtmosphere.receive(value,pos);
        } else if (kind == Wind.HORIZON) {
            HorizonSky.receive(value, pos);
        } else if (kind == Wind.GRAVITY_WELL || kind == Wind.ORBIT || kind == Wind.WELL_PATH || kind == Wind.WELL_BLINK) {
            HorizonEffects.receive(kind,value,pos);
        } else if (kind == Wind.SUPERCELL) {
            StormSky.receive(value,(int)pos.x,(int)pos.y,(int)pos.z);
        } else if (kind == Wind.STATIC_CHARGE) {
            StormSky.warning(value,pos);
        } else if (kind == Wind.ARC) {
            StormSky.arc(value,pos);
        } else if (kind == Wind.COLLAPSE_ZONE || kind == Wind.COLLAPSE_FIELD) {
            StormSky.collapse(kind==Wind.COLLAPSE_ZONE,value,pos);
        } else if (kind == Wind.RESIDUAL || kind == Wind.SURGE) {
            StormSky.charge(kind==Wind.SURGE,value,pos);
        } else if (kind == Wind.THREAD) {
            ThreadGuide.receive(value,pos);
        } else if (kind == Wind.DEPTHS || kind == Wind.BLACKOUT) {
            DepthsVisuals.receive(kind, value);
        } else if (kind == Wind.VISITORS) {
            Haunting.receive(value);
        } else if (kind == Wind.VEIL) {
            VeilHearts.receive(value,(float)pos.x);
        } else if (kind == Wind.TRAIL) {
            trailCooldown = value;
        } else if (kind == Wind.MIST) {
            MistVisuals.receive(value);
        } else if (kind == Wind.FOREST) {
            ForestVisuals.receive(value);
        } else if (kind == Wind.WEATHER) {
            ttl = value > 0 ? 50 : 0;
            if (ttl == 0) puffs.removeIf(p -> p.kind != Wind.GALE);
        } else {
            if (kind == Wind.GALE && value == mc.player.getId()) rising = 8;
            if (puffs.size() < 32) puffs.add(new Puff(mc.level, kind, pos));
        }
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        HorizonSky.reset();
        SingularityCharge.clear();
        SeismicVisuals.reset();
        EventMusic.reset();
        ttl = 0;
        strength = 0;
        pressed = false;
        trailCooldown = 0;
        grit = 0;
        rising = 0;
        puffs.clear();
        waves.clear();
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        var p = mc.player;
        var level = mc.level;
        if (p == null || level == null || mc.isPaused()) return;
        HorizonSky.tick(level);
        SingularityCharge.advance();
        SeismicVisuals.tick(level);
        HorizonEffects.tick(level);
        // Brief vanilla hotbar animation on recharge. The server owns the actual timer.
        if (trailCooldown>0 && --trailCooldown==0) {
            var power=p.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(ToxicTrail.POWER);
            for (int i=0;i<net.minecraft.world.entity.player.Inventory.getSelectionSize();i++) {
                var item=p.getInventory().getItem(i);
                if (item.getTagEnchantments().getLevel(power)>0) item.setPopTime(5);
            }
        }
        boolean down = mc.screen == null && mc.options.keyJump.isDown();
        // The server has already supplied the full impulse. Releasing early only shortens ascent,
        // leaving steering, collisions and external horizontal knockback untouched.
        if (rising > 0) {
            var v = p.getDeltaMovement();
            if (p.onGround() || v.y <= 0 || p.isInWaterOrBubble() || p.isFallFlying()
                || p.isPassenger() || p.getAbilities().flying || !p.isAlive()) rising = 0;
            else if (!down) {
                if (v.y>.13 && v.y<=.69) p.setDeltaMovement(v.x,.13,v.z);
                rising = 0;
            } else rising--;
        }
        if (down != pressed) {
            pressed = down;
            if (Wind.rank(p) > 0) Wind.key(down, p.input.forwardImpulse, p.input.leftImpulse);
        }
        if (level.dimension() != Level.OVERWORLD || !p.isAlive()) { ttl = 0; strength = 0; }
        if (ttl > 0) ttl--;
        if (ttl == 0 || p.isSpectator()) grit = 0;
        else if (grit > 0) grit--;
        waves.removeIf(wave -> {
            if (ttl == 0 || wave.level != level) return true;
            if (wave.advance(p)) grit = GRIT_TICKS;
            return wave.done();
        });
        boolean outside = ttl > 0 && level.canSeeSky(p.blockPosition().above());
        strength = Math.clamp(strength + (outside ? .025f : -.04f), 0f, 1f);
        if (outside && EVENTS.sand.emit(level.random)) dust(level, p.position());
        puffs.removeIf(puff -> puff.level != level || puff.kind != Wind.GALE && ttl == 0 || puff.tick());
    }

    static boolean sandActive() { return ttl > 0; }

    static void sandWave(ClientLevel level, Vec3 center) {
        if (ttl > 0 && waves.size() < 6) waves.add(new SandWave(level, center));
    }

    // Full-screen dust passes behind the HUD, including the crosshair.
    @SubscribeEvent public static void sandHit(RenderGuiEvent.Pre e) {
        var mc = Minecraft.getInstance();
        if (grit <= 0 || mc.level == null || mc.screen != null || !mc.options.getCameraType().isFirstPerson()) return;
        float t = (GRIT_TICKS - grit + e.getPartialTick().getGameTimeDeltaPartialTick(false)) / GRIT_TICKS;
        // Rise in a quarter second, hold, then clear over the last two and a half seconds.
        float fade = Math.clamp((1-t)*4, 0f, 1f);
        float alpha = EVENTS.sand.atmosphere() * Math.min(1, t*40) * fade;
        if (alpha > 0) SandGust.draw(e.getGuiGraphics(), t * GRIT_TICKS / 20f, alpha, EVENTS.sand.particles());
    }

    // Successive sheets of dust all travel east. Vanilla's particle settings still apply.
    private static void dust(ClientLevel level, Vec3 eye) {
        var random = level.random;
        for (int i=0; i<12; i++) {
            double x = eye.x + random.nextDouble()*40-23, z = eye.z + random.nextDouble()*36-18;
            double y = eye.y + random.nextDouble()*6-.5;
            if (Math.sin((x-level.getGameTime()*.24)*.55 + z*.09) < .25 || !level.canSeeSky(BlockPos.containing(x,y,z))) continue;
            level.addParticle(i%3 == 0 ? GOLD : SAND, x,y,z, .58, .02, .045);
        }
    }

    private static final class Puff {
        final ClientLevel level;
        final Vec3 pos;
        final int kind;
        final double phase;
        int age;

        Puff(ClientLevel level, int kind, Vec3 pos) {
            this.level=level;
            this.kind=kind;
            this.pos=pos;
            phase=level.random.nextDouble()*Math.TAU;
        }

        boolean tick() {
            boolean gale=kind==Wind.GALE;
            int life=gale ? 15 : Wind.TWISTER_TICKS;
            if (age==0 && cloudSprites!=null) {
                var mc=Minecraft.getInstance();
                var setting=mc.options.particles().get();
                int count=switch(setting) {
                    case ALL -> gale ? 78 : 152;
                    case DECREASED -> gale ? 44 : 82;
                    case MINIMAL -> gale ? 14 : 28;
                };
                if (mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(pos)>32*32) count/=2;
                for (int i=0;i<count;i++)
                    mc.particleEngine.add(new Swirl(this,i,life));
            }
            return ++age>=life;
        }
    }

    /** The sand funnel spins around the launch point. Only the boots' gale drifts. */
    private static final class Swirl extends TextureSheetParticle {
        private final Puff source;
        private final boolean gale, skirt, grain, wisp;
        private final double phase, orbit, speed, seed;
        private final float size, opacity;

        Swirl(Puff source, int i, int life) {
            super(source.level,source.pos.x,source.pos.y,source.pos.z);
            this.source=source;
            gale=source.kind==Wind.GALE;
            skirt=i%6==0;
            wisp=i%12==1;
            grain=i%4==1;
            seed=random.nextDouble();
            orbit=wisp ? 1.27 : .7+random.nextDouble()*.54;
            phase=source.phase+(i%3)*Math.TAU/3+random.nextGaussian()*.48;
            speed=(gale ? .059 : .026)*(1+random.nextDouble()*.62);
            lifetime=life;
            hasPhysics=false;
            size=(grain ? .085f : .27f)*(gale ? .80f : 1)*(random.nextFloat()*.7f+.65f);
            opacity=grain ? .91f : .38f+random.nextFloat()*.32f;
            float shade=grain ? 1f : .81f+random.nextFloat()*.19f;
            if (gale) setColor(.74f*shade,.95f*shade,shade);
            else setColor(shade,shade*(grain ? .91f : .77f),shade*(grain ? .59f : .39f));
            roll=oRoll=random.nextFloat()*6.28f;
            setSprite(cloudSprites.get(grain || random.nextBoolean() ? 2 : 1,2));
            place();
            xo=x; yo=y; zo=z;
        }

        private void place() {
            double u=seed+age*speed;
            double t=u-Math.floor(u);
            double lift=skirt ? .1*Math.sin(Math.PI*t) : t;
            double wind=source.phase+age*.16;
            double theta=phase+age*(gale ? .39 : .29)+8.6*t-1.85*t*t;
            double radius=skirt ? .18+1.18*(1-t)*(1-t) : .12+.24*t+.84*t*t;
            radius*=orbit*(1+.09*Math.sin(3*theta+wind));
            double drift=Math.max(0,1-(lifetime-age)/8.0);
            double dx=gale ? .20*lift*Math.sin(wind+4*lift)+.38*lift*lift+drift*drift*.9 : 0;
            double dz=gale ? .23*lift*Math.cos(wind*.8+3*lift) : 0;
            double grow=Math.min(1,(age+2)/(gale ? 3.0 : 6.0));
            radius*=grow+drift*.45;
            double width=gale ? .62 : 1;
            double h=lift*(gale ? 2.05 : 3.3)*grow;
            setPos(source.pos.x+width*(dx+radius*Math.cos(theta)),
                source.pos.y+(gale ? -1.1 : .08)+h+drift*.44,
                source.pos.z+width*(dz+radius*Math.sin(theta)));
            quadSize=size*(float)((skirt ? .92 : .55+1.32*lift)*(1+drift*.55));
            double envelope=Math.min(1,Math.min(t*7,(1-t)*5));
            setAlpha((float)(opacity*envelope*grow*(1-drift)));
        }

        @Override public void tick() {
            if (++age>=lifetime || !gale && ttl==0) { remove(); return; }
            xo=x; yo=y; zo=z;
            oRoll=roll;
            roll+=(float)(speed*2.5);
            place();
            // A new grain entering at the foot must not interpolate down from the plume.
            if (seed+age*speed-Math.floor(seed+age*speed)<speed) { xo=x; yo=y; zo=z; }
        }

        @Override public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }

        @Override public int getLightColor(float partial) {
            return grain || gale ? net.minecraft.client.renderer.LightTexture.FULL_BRIGHT : super.getLightColor(partial);
        }

        // Short tapering wakes follow the fastest grains. Keep the dust itself soft and unlit.
        @Override public void render(com.mojang.blaze3d.vertex.VertexConsumer out, net.minecraft.client.Camera camera, float partial) {
            super.render(out,camera,partial);
            if (!wisp || alpha<.08f || age<2 || x==xo && z==zo) return;
            float opacityNow=alpha, radiusNow=quadSize;
            for (int i=1; i<=5; i++) {
                quadSize=radiusNow*(1-i*.13f);
                alpha=opacityNow*(1-i*.16f);
                super.render(out,camera,partial-i*.21f);
            }
            quadSize=radiusNow;
            alpha=opacityNow;
        }
    }
}
