package ar.hardcorecreepers.core.client;

import static ar.hardcorecreepers.core.BlastPreferences.EVENTS;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** Camera-centred sky dome. Terrain draws afterwards, so the glow stays behind roofs and hills. */
@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class SandSky {
    private static final int STEPS = 384;
    private static final double STEP = Math.TAU / STEPS;
    private static final float[] X = new float[STEPS + 1], Z = new float[STEPS + 1];
    static {
        for (int i = 0; i <= STEPS; i++) {
            X[i] = (float)Math.sin(i * STEP);
            Z[i] = (float)Math.cos(i * STEP);
        }
    }

    private final Matrix4f view;
    private final BufferBuilder mesh;
    private final double seconds;
    private final float opacity;

    private SandSky(Matrix4f view, float opacity, double seconds) {
        this.view = new Matrix4f(view);
        this.opacity = opacity;
        this.seconds = seconds;
        mesh = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
    }

    @SubscribeEvent
    public static void sky(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        float mist = MistVisuals.intensity();
        float night = Haunting.intensity();
        float horizon = HorizonSky.opacity();
        float opacity = Math.max(horizon, Math.max(night,Math.max(mist, WindVisuals.intensity())));
        if (opacity <= 0 || event.getCamera().getFluidInCamera() != FogType.NONE) return;
        // The custom sky uses an un-fogged shader. Hide its landmarks under Corruptor gas.
        float clear = 1 - Math.min(1f, GasMist.inside(event.getCamera()) / .75f);
        opacity *= clear;
        if (opacity <= 0) return;
        var player = Minecraft.getInstance().player;
        if (player == null || player.hasEffect(MobEffects.BLINDNESS) || player.hasEffect(MobEffects.DARKNESS)) return;
        var shader = RenderSystem.getShader();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            var view=EventSkyView.rotation(event.getModelViewMatrix());
            if (horizon>0) {
                HorizonSky.draw(view,horizon*clear,event.getPartialTick().getGameTimeDeltaPartialTick(false));
                return;
            }
            var dome = new SandSky(view, opacity,
                EVENTS.stillSky.get() ? 0 : (player.tickCount + event.getPartialTick().getGameTimeDeltaPartialTick(false)) / 20.0);
            if (night>0) dome.haunted();
            else if (mist>0) dome.marsh(Minecraft.getInstance().level.getSkyDarken(event.getPartialTick().getGameTimeDeltaPartialTick(false)));
            else dome.draw();
            var sky = dome.mesh.build();
            if (sky != null) BufferUploader.drawWithShader(sky);
        } finally {
            RenderSystem.setShader(() -> shader);
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
        }
    }

    private void point(int i, double h, int color) {
        // h is the tangent of elevation. Normalizing keeps the entire vault inside a short far plane.
        float r = (float)(40 / Math.sqrt(1 + h * h));
        mesh.addVertex(view, X[i] * r, (float)h * r, Z[i] * r).setColor(color);
    }

    private int color(int rgb, double alpha) {
        return rgb | (int)(255 * opacity * Math.clamp(alpha, 0, 1)) << 24;
    }

    private void band(int i, int j, double bottom, double top, int lower, int upper) {
        point(i, bottom, lower);
        point(j, bottom, lower);
        point(j, top, upper);
        point(i, top, upper);
    }

    private static double random(int seed) {
        int n = seed * 0x45d9f3b;
        n = (n ^ n >>> 16) * 0x45d9f3b;
        return ((n ^ n >>> 16) & 65535) / 65536.0;
    }

    private void haunted() {
        int glow=color(0x257697,.84), blue=color(0x122d5e,.81), dark=color(0x080f2b,.64);
        for (int i=0;i<STEPS;i+=4) {
            band(i,i+4,-.25,.018,color(0x398bad,.05),glow);
            band(i,i+4,.018,.16,glow,blue);
            band(i,i+4,.16,.55,blue,dark);
            band(i,i+4,.55,10000,dark,color(0x020619,.35));
        }
        for (int i=0;i<STEPS;i++) {
            double a=i*Math.TAU/STEPS;
            double strength=.1+.14*(1+Math.sin(a*5+seconds*.19))+.07*Math.sin(a*19-seconds*.23);
            double h=.31+.10*Math.sin(3*a-seconds*.13)+.04*Math.cos(7*a+seconds*.23);
            int ribbon=color(0x4cdded,strength);
            band(i,i+1,h-.13,h,color(0x31d7f5,0),ribbon);
            band(i,i+1,h,h+.22+.17*random(i),ribbon,color(0x2264ba,0));
        }
    }

    // The mist has a low luminous horizon and two drifting curtains of vapour. Vary the
    // angular frequencies independently so the sky never rotates as a single sheet.
    private void marsh(float daylight) {
        int haze=color(0x684185,.91), violet=color(0x351a50,.96);
        int indigo=color(0x17132f,.97), zenith=color(0x080a18,.98);
        for (int i=0;i<STEPS;i+=4) {
            band(i,i+4,-.32,.025,color(0xa86cb9,0),haze);
            band(i,i+4,.025,.22,haze,violet);
            band(i,i+4,.22,.72,violet,indigo);
            band(i,i+4,.72,2,indigo,zenith);
            band(i,i+4,2,10000,zenith,color(0x060613,.98));
        }
        for (int layer=0;layer<2;layer++) {
            for (int i=0;i<STEPS;i++) {
                double a=i*STEP, wind=seconds*(layer==0?.084:-.042);
                double wave=.12*Math.sin(a*3+wind)+.042*Math.sin(a*7-wind*1.3+layer);
                double y=.41+.34*layer+wave;
                double light=(.28+.20*Math.sin(a*4+layer*3-wind)+.075*Math.sin(a*9+wind))
                    *(.8+.2*Math.sin(a*31+wind*4))*(1-.24*daylight);
                int rim=color(layer==0?0x60d4af:0x5a87ba,light*.82);
                band(i,i+1,y-.09,y,color(0x70e6d9,0),rim);
                band(i,i+1,y,y+.28+wave,rim,color(0x74bbef,0));
            }
        }
        for(int i=0;i<STEPS;i+=3) {
            double a=i*STEP+seconds*.009;
            double y=Math.floor((.2+.056*Math.sin(a*6)+.03*Math.cos(a*19)+.024*Math.sin(9*a+seconds*.12))*44)/44;
            int base=color(0x170c2b,.58+.18*Math.sin(a*17));
            band(i,i+3,y-.015,y,color(0xb27bc2,.15),base);
            band(i,i+3,y,y+.095,base,color(0x553372,0));
        }
        for (int n=0;n<Math.round(185 * EVENTS.mist.particles());n++) {
            double t=(random(n+97)+seconds*(.014+.021*random(n+202)))%1;
            double h=.035+t*.63;
            double w=.0012+.0017*random(n+301);
            spark(random(n+370)*Math.TAU+.025*Math.sin(6*t+n),h,w,w,
                color(n%3==0?0xfad9ff:0xa0ffdc,Math.sin(Math.PI*t)*.8));
        }
    }

    private void draw() {
        int horizon = color(0xffb146, .98), fire = color(0xf3521b, .96);
        int smoke = color(0x711d30, .99), night = color(0x281329, 1);
        for (int i = 0; i < STEPS; i += 4) {
            band(i, i + 4, -.28, .01, color(0xbd331e, .04), horizon);
            band(i, i + 4, .01, .19, horizon, fire);
            band(i, i + 4, .19, .54, fire, smoke);
            band(i, i + 4, .54, 1.25, smoke, night);
            band(i, i + 4, 1.25, 4, night, color(0x181124, 1));
            band(i, i + 4, 4, 10000, color(0x181124, 1), color(0x100f20, 1));
        }
        clouds();
        if (EVENTS.sand.particles() > 0) embers();
    }

    // Staggered steps and lit lower edges keep the smoke readable against Minecraft's clouds.
    private void clouds() {
        for (int layer = 0; layer < 3; layer++) {
            double spin = seconds * (.016 + layer * .009);
            for (int i = 0; i < STEPS; i += 3) {
                double a = i * STEP + spin;
                double shape = .16 * Math.sin(a * 4 + layer * 2)
                    + .08 * Math.sin(a * 11 - layer) + .034 * Math.sin(a * 23 + spin);
                double y = Math.floor((.43 + layer * .25 + shape) * 31) / 31;
                int edge = color(layer == 0 ? 0xff792a : 0xdf4b23, .48);
                int shadow = color(layer == 0 ? 0x701e2d : 0x311227, .74);
                band(i, i + 3, y, y + .017, edge, shadow);
                band(i, i + 3, y + .017, y + .45, shadow, 0);
            }
        }
        for (int k = 0; k < 56; k++) {
            int i = (int)(random(k + 17) * (STEPS - 16));
            int width = 3 + (int)(random(k + 30) * 12);
            double h = .035 + random(k + 25) * .2 + .014 * Math.sin(seconds * .29 + k);
            band(i, i + width, h, h + .025, color(0xb6301c, .62), color(0x971926, .02));
        }
    }

    private void embers() {
        for (int n = 0; n < Math.round(420 * EVENTS.sand.particles()); n++) {
            double t = (random(51 + n) + seconds * (.018 + .048 * random(n + 3))) % 1;
            double angle = random(n + 81) * Math.TAU + .055 * Math.sin(t * 7 + n);
            double y = -.03 + t * .9;
            double size = .0015 + random(n + 21) * .003;
            int tint = color(n % 5 == 0 ? 0xffef9e : 0xff9e39, Math.sin(Math.PI * t) * .93);
            spark(angle, y, size, size * 1.5, tint);
        }
    }

    private void spark(double angle, double h, double w, double height, int tint) {
        float r = (float)(40 / Math.sqrt(1 + h * h));
        float x = (float)Math.sin(angle) * r, z = (float)Math.cos(angle) * r;
        float dx = (float)w * z, dz = (float)w * x;
        float y0 = (float)(h - height) * r, y1 = (float)(h + height) * r;
        mesh.addVertex(view, x - dx, y0, z + dz).setColor(tint);
        mesh.addVertex(view, x + dx, y0, z - dz).setColor(tint);
        mesh.addVertex(view, x + dx, y1, z - dz).setColor(tint);
        mesh.addVertex(view, x - dx, y1, z + dz).setColor(tint);
    }
}
