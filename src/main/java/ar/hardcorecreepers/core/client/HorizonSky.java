package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.HorizonTimeline;
import static ar.hardcorecreepers.core.BlastPreferences.EVENTS;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Fixed on the southern sky, not the player's camera. Drawn before terrain by SandSky. */
@net.neoforged.fml.common.EventBusSubscriber(modid="hc5core",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class HorizonSky {
    private static final SoundEvent DRONE = sound("drone");
    private static final SoundEvent[] PULSE = {null,sound("pulse"),sound("pulse2"),sound("pulse3"),sound("release")};
    private static final ResourceLocation DISK = ResourceLocation.parse("hc5core:textures/environment/horizon.png");
    private static final HorizonClock phaseAge = new HorizonClock();
    private static float orbit, lastOrbit, lastSize;

    private static SoundEvent sound(String name) {
        return SoundEvent.createVariableRangeEvent(ResourceLocation.parse("hc5core:event.horizon."+name));
    }

    private static ClientLevel world;
    private static int phase, ttl;
    private static float size, target, visibility;

    private static int clock, length, left, worldLeft;
    private static double closing;
    private static int waveAge=200, anticipation;
    private static boolean release;
    private static net.minecraft.client.resources.sounds.SoundInstance shock;
    private static net.minecraft.client.resources.sounds.SoundInstance ambience;
    private static final OpeningCue fracture = new OpeningCue(4);

    private static void play(SoundEvent cue) {
        var instance=net.minecraft.client.resources.sounds.SimpleSoundInstance.forAmbientAddition(cue);
        Minecraft.getInstance().getSoundManager().play(instance);
        if (cue==DRONE) ambience=instance;
        else if (java.util.Arrays.asList(PULSE).contains(cue)) shock=instance;
    }

    static void wellSound() { play(sound("well")); }

    private static void stopRift() {
        if (ambience!=null) Minecraft.getInstance().getSoundManager().stop(ambience);
        ambience=null;
    }

    static void receive(int stage, Vec3 info) {
        var mc = Minecraft.getInstance();
        if (mc.level != world) reset();
        world = mc.level;
        if (stage==0) {
            PhaseClock.clear(ar.hardcorecreepers.core.WorldEvent.HORIZON);
            closing=opening(0);
            if (phase==4 && left<=1) {
                EventTitle.show(Component.translatable("hc5core.events.horizonClosed"),
                    Component.translatable("hc5core.events.gravityRestored"), 10, 70, 20);
                HorizonEffects.dawn();
            }
        }
        ttl = stage == 0 ? 0 : 45;
        length = Math.max(1,(int)info.y);
        left = (int)info.x;
        worldLeft = (int)info.z;
        int elapsed=Math.max(0,length-left);
        clock=0;
        int trackLength=HorizonTimeline.duration(stage);
        // The daylight clock can reach zero a tick before the calendar closes the event.
        // Moving the combat boundary must not cut the introduction or repeat part of the score.
        int nightAge=600-worldLeft;
        int track=stage, offset=elapsed%trackLength;
        if ((stage==1 && elapsed==nightAge || stage==2 && length-elapsed==300-nightAge) && nightAge>=0 && nightAge<300) {
            track=nightAge<120?1:2;
            offset=track==1?nightAge:nightAge-120;
        }
        EventMusic.phase(ar.hardcorecreepers.core.WorldEvent.HORIZON,left<=0 ? 0 : track,offset);
        if (stage > 0) {
            boolean change = phase != stage;
            phaseAge.sync(elapsed,change);
            int pulse=HorizonTimeline.pulse(stage,length,elapsed);
            if (pulse!=0) {
                waveAge=anticipation=0;
                release=pulse==4;
                HorizonEffects.pulse(world,stage==3 && elapsed>length/2,release);
            }
            if (length>=3) {
                int next=HorizonTimeline.pulse(stage,length,elapsed+2);
                if (next>0) {
                    play(PULSE[next]);
                    anticipation=40;
                }
            }
            var name = Component.translatable("hc5core.events.horizonPhase"+stage);
            if (change) {
                // Short warnings can end while the fracture sound is still playing.
                if (stage==1) {
                    stopRift();
                    fracture.start(openingTime());
                }
                if (stage==1 && elapsed<2) {
                    EventTitle.show(Component.translatable("hc5core.events.lookUp"),
                        Component.translatable("hc5core.events.lookSouth"), 10, 70, 20);
                }
                mc.player.displayClientMessage(name.copy().withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE)
                    .append(Component.literal(" · ").append(Component.translatable("hc5core.events.horizonGuide"+stage))
                        .withStyle(net.minecraft.ChatFormatting.WHITE)),false);
            }
            PhaseClock.show(ar.hardcorecreepers.core.WorldEvent.HORIZON,stage,4,name,left,-1);
            if (stage==1 && fracture.due(openingTime())) play(DRONE);
            if (stage==2 && elapsed==length/2-3) play(sound("orbit"));
            float t=(float)elapsed/length;
            target=switch(stage) {
                case 1 -> .2f+.27f*t*t;
                case 2 -> .47f+.53f*t;
                case 3 -> 1-.32f*t;
                default -> .68f-.1f*t;
            };
        } else {
            stopRift();
            HorizonEffects.clear();
            target=0;
            if (shock!=null && !release) mc.getSoundManager().stop(shock);
            shock=null;
            anticipation=0;
        }
        phase = stage;
    }

    static void reset() {
        PhaseClock.clear(ar.hardcorecreepers.core.WorldEvent.HORIZON);
        stopRift();
        HorizonEffects.clear();
        world = null;
        phase = ttl = clock = 0;
        if (shock!=null) Minecraft.getInstance().getSoundManager().stop(shock);
        shock=null;
        anticipation=0;
        waveAge=200;
        release=false;
        visibility = lastSize = size = target = lastOrbit = orbit = 0;
        phaseAge.sync(0,true);
    }

    static void tick(ClientLevel level) {
        if (world == null) return;
        if (level != world) { reset(); return; }
        if (ttl > 0) {
            ttl--;
            clock++;
            if (anticipation>0 && --anticipation==7) EventMusic.duck();
            if (waveAge<200) waveAge++;
            visibility = Math.min(1, visibility + .05f);
        } else {
            target = 0;
            visibility -= .05f;
            if (visibility <= 0) reset();
        }
        lastSize=size;
        size += (target-size)*.13f;
        phaseAge.tick();
        if (phase==1 && ttl>0 && fracture.due(openingTime())) play(DRONE);
        lastOrbit=orbit;
        if (world!=null && !EVENTS.stillSky.get())
            orbit+=.042f+.048f*size+.006f*phase+(anticipation>0 ? .02f : 0);
    }

    private static float openingTime() {
        return OpeningCue.horizonTime(phaseAge.at(0), length);
    }

    static double opening(float partial) {
        if (phase==0) return closing;
        if (phase==1) {
            return Math.min(16,OpeningCue.horizonTime(phaseAge.at(partial),length));
        }
        if (phase==4) return Math.min(16,Math.max(0,worldLeft-(clock+partial)/20.)*16/Math.min(5,length));
        return 16;
    }

    public static float darkness() {
        float partial=Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        return opacity()*(float)Math.clamp((opening(partial)-13.45)/1.35,0,1);
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void fog(net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor e) {
        float a=darkness();
        if (a<=0 || e.getCamera().getFluidInCamera()!=net.minecraft.world.level.material.FogType.NONE) return;
        e.setRed(e.getRed()*(1-a)+.008f*a);
        e.setGreen(e.getGreen()*(1-a)+.008f*a);
        e.setBlue(e.getBlue()*(1-a)+.02f*a);
    }

    public static float opacity() {
        return world != null && world == Minecraft.getInstance().level ? visibility*EVENTS.horizon.atmosphere() : 0;
    }

    private static int color(int rgb, double alpha) {
        return rgb | (int)(255*Math.clamp(alpha,0,1))<<24;
    }

    // Tangent-space quads keep the same apparent area at the sides and directly overhead.
    private static void stars(BufferBuilder mesh, Matrix4f axis, float alpha,float motion,float force) {
        if (alpha<=0) return;
        var rng=new java.util.Random(2704);
        int count=(int)(3350*EVENTS.horizon.particles());
        double pulse=EVENTS.stillSky.get() ? 0 : Math.max(0,1-waveAge/30.);
        for (int i=0;i<count;i++) {
            double a=rng.nextDouble()*Math.TAU;
            double t=Math.acos(1-2*rng.nextDouble());
            double layer=(i%5)*.25;
            a+=motion*(.014+.011*layer)+force*.13*Math.sin(3*t+motion*.18);
            double c=Math.cos(a), s=Math.sin(a);
            double w=.018+.054*Math.pow(rng.nextDouble(),2);
            double drift=(.046+.075*force)*Math.sin(motion*(.16+.08*layer)+a*3);
            t+=Math.sin(t)*(drift-.061*pulse-.18*force);
            double r=30*Math.sin(t), z=30*Math.cos(t);
            double tail=w*(1+6*pulse+force*force*layer*2);
            int tint=switch(i%7) {case 0,1 -> 0xb598ff; case 2 -> 0x92a6f7; default -> 0xfff2ff;};
            int col=color(tint,alpha*(.62+.19*Math.sin(i*2.4+motion*(.6+layer))));
            float x=(float)(r*c), y=(float)(r*s), depth=(float)z;
            float u=(float)(c*tail*z/30),v=(float)(s*tail*z/30),dz=(float)(tail*r/30);
            float wx=(float)(s*w),wy=(float)(c*w);
            mesh.addVertex(axis,x-u-wx,y-v+wy,depth+dz).setColor(col);
            mesh.addVertex(axis,x-u+wx,y-v-wy,depth+dz).setColor(col);
            mesh.addVertex(axis,x+u+wx,y+v-wy,depth-dz).setColor(col);
            mesh.addVertex(axis,x+u-wx,y+v+wy,depth-dz).setColor(col);
        }
    }

    // Small groups of falling stars curve across the whole dome toward the southern focus.
    private static void trails(BufferBuilder mesh,Matrix4f axis,float alpha,float motion,float force) {
        if (alpha<=0 || EVENTS.stillSky.get()) return;
        int count=(int)((9+force*24)*EVENTS.horizon.particles());
        for (int i=0;i<count;i++) {
            double cycle=motion*(.034+.009*(i%4))+i*.618034;
            double life=cycle-Math.floor(cycle);
            if (life>.46) continue;
            double base=i*2.4+Math.floor(cycle)*1.53;
            double head=2.86-life*(4.2+force);
            double opacity=alpha*Math.sin(Math.PI*life/.46);
            for (int j=0;j<10;j++) {
                double t=head+j*(.008+.015*force),end=t+.008+.015*force;
                double a=base+.26*Math.sin(t*1.6),b=base+.26*Math.sin(end*1.6);
                double w=(j==0?.0028:.0015)/Math.max(.2,Math.sin(t));
                int col=color(j<2 ? 0xfff4ff : 0xbca0ff,opacity*(1-j*.1));
                vault(mesh,axis,t,a-w,col);vault(mesh,axis,t,a+w,col);
                vault(mesh,axis,end,b+w,col);vault(mesh,axis,end,b-w,col);
            }
        }
    }

    private static void fractures(BufferBuilder mesh,Matrix4f axis,float alpha,double remain) {
        if (phase<2 || alpha<=0) return;
        var rng=new java.util.Random(831);
        int arms=3+phase*2;
        double split=phase==4 ? Math.clamp((17-remain)/7,0,1) : 0;
        for (int k=0;k<arms;k++) {
            double a=k*2.4;
            double last=a;
            for (int j=0;j<42;j++) {
                double t=.33*(1-split)+j*.065, next=a+.08*Math.sin(3*t+a)+.04*rng.nextDouble();
                double power=split+.22*Math.max(0,Math.sin(4*t+orbit*.12+k))*(phase-1);
                double width=.001+split*.002;
                int color=color(j%7==0 ? 0xf4eaff : 0xab82ff,alpha*power*.62);
                vault(mesh,axis,t,last-width,color);vault(mesh,axis,t,last+width,color);
                vault(mesh,axis,t+.065,next+width,color);vault(mesh,axis,t+.065,next-width,color);
                if (split>0) {
                    int shade= color(0x9e81ff,alpha*split*.14);
                    vault(mesh,axis,t,last+width,shade);vault(mesh,axis,t,last+.075,0x005027df);
                    vault(mesh,axis,t+.065,next+.075,0x005027df);vault(mesh,axis,t+.065,next+width,shade);
                }
                last=next;
            }
        }
    }

    private static void vault(BufferBuilder mesh,Matrix4f axis,double t,double a,int color) {
        float r=(float)(30*Math.sin(t));
        mesh.addVertex(axis,(float)Math.cos(a)*r,(float)Math.sin(a)*r,(float)(30*Math.cos(t))).setColor(color);
    }

    static void draw(Matrix4f view,float alpha,float partial) {
        double open=opening(partial);
        double remain=worldLeft-(clock+partial)/20.;
        double eclipse=phase==3 && length>=60 ? Math.clamp((5-Math.abs(left-(clock+partial)/20.-length/6.))/2,0,1) : 0;
        float motion=lastOrbit+(orbit-lastOrbit)*partial;
        float age=phaseAge.at(partial);
        float progress=Math.clamp(age/(20*length),0,1);
        float force=switch(phase) {
            case 1 -> .19f*progress;
            case 2 -> .19f+.34f*progress;
            case 3 -> .53f+.28f*progress;
            case 4 -> .81f+.19f*progress;
            default -> 0;
        };
        float pressure=EVENTS.stillSky.get()?0:Math.max(0,1-(waveAge+partial)/48f);
        HorizonRift.draw(view,(float)open,alpha,(float)(1-eclipse),motion,force,pressure);
        if (open<13) return;
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        var axis=new Matrix4f(view).rotateX(-.60f);
        var plane=new Matrix4f(axis).translate(0,0,20);
        var mesh=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        double reveal=phase==1 && length>=20 ? Math.clamp((age-320)/36.,0,1) : Math.clamp(open-15,0,1);
        float field=alpha*(float)(reveal*(1-eclipse));
        stars(mesh,axis,field,motion,force);
        trails(mesh,axis,field,motion,force);
        fractures(mesh,axis,field,remain);
        var random=new java.util.Random(24027);
        float birth=(float)Math.clamp((open-13.05)/2.95,0,1);
        float scale=13*(lastSize+(size-lastSize)*partial)*birth;
        double crush=phase==4 && length>=40 ? Math.clamp((10-remain)/4.3,0,1) : 0;
        scale*=1-crush;
        if (crush>0) {
            for (int i=0;i<96;i++) {
                double a=i*Math.TAU/96,b=(i+1)*Math.TAU/96;
                int col=color(0xfffaff,alpha*crush*Math.min(1,remain/3));
                point(mesh,plane,a,0,col);point(mesh,plane,b,.26,col);
                point(mesh,plane,b,2,0x009050ff);point(mesh,plane,a,2,0x009050ff);
            }
        }
        if (crush>0 && remain>2) {
            for (int i=0;i<620*EVENTS.horizon.particles();i++) {
                double r=(random.nextDouble()*38+38-(orbit*.55)%38)%38;
                double a=(i%13)*Math.TAU/13+.015*random.nextGaussian()+.004*r;
                double w=.025+.045*random.nextDouble();
                segment(mesh,plane,a,r,r+w*2,w,color(i%6==0 ? 0xfff4ff : 0xc3a2ff,alpha*crush*.82));
            }
        }
        if (!EVENTS.stillSky.get()) {
            if (anticipation>0) scale*=1-.07f*(1-anticipation/40.);
            if (waveAge<16) scale*=1+.06f*(1-waveAge/16.);
            plane.rotateZ(.046f*(float)Math.sin(motion*.46));
        }
        float light=alpha*birth*(float)(1-eclipse);
        // Fragments sweep around the accretion disk at the midpoint of expansion.
        if (phase==2 && Math.abs(left-length/2)<9 && !EVENTS.stillSky.get()) {
            double amount=Math.max(0,1-Math.abs(left-length/2-clock/20.)/9);
            for (int i=0;i<32*EVENTS.horizon.particles();i++) {
                double a=i*2.4+orbit*(1+i%3*.25);
                double r=scale*(.6+.6*random.nextDouble())+14*(1-amount);
                segment(mesh,plane,a,r,r+.24,.1,color(i%2==0?0xe7d5ff:0xa16cec,alpha*amount));
            }
        }
        for (int i=0; i<128; i++) {
            double a = i*Math.TAU/128, b=(i+1)*Math.TAU/128;
            float inner = scale*.29f, outer = scale*1.11f;
            int violet = color(0x8251eb, light*.17);
            point(mesh,plane,a,inner,violet);
            point(mesh,plane,b,inner,violet);
            point(mesh,plane,b,outer,0x009144fc);
            point(mesh,plane,a,outer,0x009144fc);
        }
        if (waveAge < 95 && !EVENTS.stillSky.get()) {
            double radius = scale*.34 + (waveAge+partial)*(release ? .86 : .38);
            int wave = color(0xd0b7ff,alpha*.64*(1-waveAge/95.));
            for (int i=0;i<96;i++) {
                double a=i*Math.TAU/96,b=(i+1)*Math.TAU/96;
                point(mesh,plane,a,radius,wave);
                point(mesh,plane,b,radius,wave);
                point(mesh,plane,b,radius+.75,0x00b296ff);
                point(mesh,plane,a,radius+.75,0x00b296ff);
            }
        }
        if (!EVENTS.softerFlashes.get() && phase==1 && Math.abs(open-13.1)<.55) {
            for(int i=0;i<64;i++) {
                double a=i*Math.TAU/64,b=(i+1)*Math.TAU/64;
                int c=color(0xffe5ff,alpha*.8*(1-Math.abs(open-13.1)/.55));
                point(mesh,plane,a,0,c);point(mesh,plane,b,0,c);
                point(mesh,plane,b,3,0x00934aff);point(mesh,plane,a,3,0x00934aff);
            }
        }
        BufferUploader.drawWithShader(mesh.buildOrThrow());
        if (scale<=.01f) return;
        int previous = RenderSystem.getShaderTexture(0);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, DISK);
        int frame=(int)(motion*25.46479f)%160;
        float u=(frame%16)/16f,v=(frame/16)/10f,h=scale*2/3;
        var disk = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        int tint = color(0xe6e5ff,alpha);
        disk.addVertex(plane, scale, h,0).setUv(u,v).setColor(tint);
        disk.addVertex(plane, scale,-h,0).setUv(u,v+1/10f).setColor(tint);
        disk.addVertex(plane,-scale,-h,0).setUv(u+1/16f,v+1/10f).setColor(tint);
        disk.addVertex(plane,-scale, h,0).setUv(u+1/16f,v).setColor(tint);
        BufferUploader.drawWithShader(disk.buildOrThrow());
        RenderSystem.setShaderTexture(0,previous);
    }

    private static void point(BufferBuilder b, Matrix4f m, double angle, double r, int color) {
        b.addVertex(m,(float)(r*Math.cos(angle)),(float)(r*Math.sin(angle)),0).setColor(color);
    }

    private static void segment(BufferBuilder b, Matrix4f m, double a, double r, double end, double w, int c) {
        double x=Math.cos(a), y=Math.sin(a);
        b.addVertex(m,(float)(x*r-y*w),(float)(y*r+x*w),0).setColor(c);
        b.addVertex(m,(float)(x*r+y*w),(float)(y*r-x*w),0).setColor(c);
        b.addVertex(m,(float)(x*end+y*w),(float)(y*end-x*w),0).setColor(c);
        b.addVertex(m,(float)(x*end-y*w),(float)(y*end+x*w),0).setColor(c);
    }
}
