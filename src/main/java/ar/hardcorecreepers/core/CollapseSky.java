package ar.hardcorecreepers.core;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.Random;

/** Local, deterministic sky. All geometry is in world directions, independent of the view. */
public final class CollapseSky {
    private static final ResourceLocation DISK=ResourceLocation.parse("hc5core:textures/environment/horizon.png");
    private static final ResourceLocation CLOUDS=ResourceLocation.parse("hc5core:textures/environment/collapse_clouds.png");
    // Same tangent plane and inner radius as HorizonSky / design/singularidad.cjs.
    // rift.ogg starts 3.4 s after the omen. Its four cracks and final impact
    // are at +0.52, +1.62, +3.63, +6.13 and +9.16 seconds.
    static final int RIFT_DELAY_TICKS=68;
    static final float MAX_SIZE=(13f/20)*(8.7f/36)*1.75f;
    private static final float[] STRIKES={3.44f,7.03f,10.33f,13.64f,17.31f,20.76f,24.75f,27.7f,30.1f,
        33.32f,35.67f,37.36f,39.25f,42.24f};
    private static final float[] X={-.60f,.55f,-.95f,.77f,-1.18f,1.14f,-1.06f,1.49f,1.18f,
        .96f,-1.13f,1.24f,-1.19f,.89f};
    private static final float[] Y={.21f,.15f,-.32f,.51f,.13f,-.36f,-.14f,.42f,-.30f,.15f,.30f,.27f,-.28f,.16f};
    private float motion,opacity=1,pulseAge=100;
    private float gravity,storm,finale;
    private boolean still;
    private float time,night,pressure,age,flash,dawn,shock,brightness;
    private int strike;
    int draws,discharges;
    float size;

    // Seconds from the first combat tick, scaled exactly like the four HUD intervals.
    public static int phaseStart(int phase,int combat,int warning) {
        int cue=switch(phase) {
            case 2 -> 145;
            case 3 -> 297;
            case 4 -> 447;
            default -> throw new IllegalArgumentException("Unknown transition "+phase);
        };
        return Math.round(combat*(cue-warning)/(float)Math.max(1,600-warning));
    }

    private void weather(float elapsed,int combat,int warning) {
        float span=Math.clamp(combat*.065f,1f,36f);
        gravity=ramp(elapsed-phaseStart(2,combat,warning),-span,span);
        storm=ramp(elapsed-phaseStart(3,combat,warning),-span,span);
        finale=ramp(elapsed-phaseStart(4,combat,warning),-span,span);
    }

    static float ramp(float x,float lo,float hi) {
        float f=Math.clamp((x-lo)/(hi-lo),0,1);
        return f*f*(3-2*f);
    }

    void advance(float t,boolean soft) {
        advance(t,soft,t,48,0);
    }

    private void advance(float t,boolean soft,float elapsed,int combat,int warning) {
        motion=time=t;
        still=false;
        weather(elapsed,combat,warning);
        night=ramp(t,.5f,11);
        dawn=ramp(t,42.55f,47.8f);
        pressure=ramp(t,6,37)*(1-ramp(t,42.2f,44));
        size=MAX_SIZE*(.23f*ramp(t,13f,15.3f)+.77f*ramp(t,15.3f,22.6f))*(1-ramp(t,39.7f,42.44f));
        strike=0;
        while(strike+1<STRIKES.length && STRIKES[strike+1]-.32f<=t) strike++;
        age=t-STRIKES[strike];
        float rise=ramp(age,-.32f,.07f);
        float fall=1-ramp(age,.20f,soft?1.3f:.83f);
        flash=rise*fall*(soft?.26f:.86f);
        brightness=ramp(age,0,.09f)*(1-ramp(age,.25f,.76f))*(soft?.62f:1);
        shock=ramp(t,42.21f,42.54f)*(1-ramp(t,42.6f,43.9f))*(soft?.2f:1);
    }

    void pulse(float pulse,boolean soft) {
        pulseAge=pulse;
        shock+=ramp(pulse,-.8f,-.36f)*(1-ramp(pulse,.12f,.95f))*(soft?.16f:.72f);
    }

    // Keep the opening and the dawn in real time. Only the middle expands to
    // fill a long night. Disk rotation and lightning retain their own clock.
    void night(float seconds,float duration,int warning,boolean soft,boolean still,float opacity) {
        float opening=Math.min(22.6f,duration*.70f);
        float closing=Math.min(44f,duration*.2f);
        float left=duration-seconds;
        float t=seconds<opening ? 22.6f*seconds/opening
            : left<closing ? 48-8.3f*left/closing
            : 22.6f+17.1f*(seconds-opening)/(duration-opening-closing);
        advance(t,soft,seconds-warning,Math.max(1,Math.round(duration)-warning),warning);
        this.still=still;
        // Let the first fracture finish at its audio cue. The disk emerges
        // over a minute, grows through the first movement, then recedes.
        if(duration>=90) {
            float emerge=Math.min(68,duration*.52f);
            float growth=.79f*ramp(seconds,13,emerge)+.21f*ramp(seconds,emerge*.65f,Math.min(250,duration*.77f));
            size=MAX_SIZE*growth*ramp(left,closing*.16f,closing);
            dawn=ramp(closing-left,closing*.36f,closing);
            shock=ramp(left,2,6)*(1-ramp(left,7,10))*(soft?.16f:.48f);
        }
        this.opacity=opacity;
        motion=still ? 23 : seconds;
        if(t>=22.6f && t<39.7f) {
            float since=seconds-opening;
            float interval=soft?4f:2.65f;
            strike=6+(int)(since/interval)%7;
            age=since%interval-.7f;
            flash=ramp(age,-.32f,.07f)*(1-ramp(age,.2f,soft?1.3f:.83f))*(soft?.26f:.86f);
            brightness=ramp(age,0,.09f)*(1-ramp(age,.25f,.76f))*(soft?.62f:1);
        }
        brightness*=opacity;
    }

    Vector3f horizon() {
        var haze=new Vector3f(.048f,.104f,.19f).lerp(new Vector3f(.15f,.084f,.29f),gravity)
            .lerp(new Vector3f(.032f,.19f,.29f),storm).lerp(new Vector3f(.095f,.047f,.205f),finale);
        return new Vector3f(.92f,.43f,.26f).lerp(haze,night)
            .lerp(new Vector3f(1,.73f,.50f),dawn).add(.10f*flash,.20f*flash,.28f*flash);
    }

    Vector3f skylight() {
        float glow=flash+shock;
        var ambient=new Vector3f(.44f,.85f,1.58f).lerp(new Vector3f(.83f,.63f,1.55f),gravity)
            .lerp(new Vector3f(.34f,1.09f,1.53f),storm).lerp(new Vector3f(.65f,.54f,1.46f),finale);
        return new Vector3f(2.4f,1.42f,1.04f).lerp(ambient,night)
            .lerp(new Vector3f(3.3f,2.67f,2.1f),dawn).add(.86f*glow,1.47f*glow,1.91f*glow);
    }

    void draw(ShaderInstance shader,Matrix4f view) {
        shader.safeGetUniform("Flow").set(motion,opacity);
        shader.safeGetUniform("Weather").set(gravity,storm,finale);
        // Eight blocks per voxel. Wrap in double precision before uploading far coordinates.
        var camera=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        float dy=(float)Math.clamp((camera.y-64)/8.,-7.,10.);
        if(still) shader.safeGetUniform("Eye").set(0f,0f,0f);
        else shader.safeGetUniform("Eye").set((float)((camera.x/8.)%256.),dy,(float)((camera.z/8.)%256.));
        // Sky rays and bolt leaders must share the same rotation-only frame.
        // At unit depth a camera translation used to displace the bolts 16x.
        var rotation=ar.hardcorecreepers.core.client.EventSkyView.stable(view,
            net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera());
        shader.safeGetUniform("SkyView").set(rotation);
        shader.safeGetUniform("PulseAge").set(pulseAge);
        shader.safeGetUniform("Clock").set(time,night,size,pressure);
        shader.safeGetUniform("Strike").set(X[strike],Y[strike],flash,shock);
        var color=horizon();
        shader.safeGetUniform("Peak").set(dawn,color.x,color.y,color.z);
        // The mixer is triggered on this same fractional world clock.
        float sound=time-RIFT_DELAY_TICKS/20f;
        float rift=sound<.52f ? 4.4f+sound-.52f :
            sound<1.62f ? 4.4f+1.2f*(sound-.52f)/1.10f :
            sound<3.63f ? 5.6f+1.5f*(sound-1.62f)/2.01f :
            sound<6.13f ? 7.1f+2.5f*(sound-3.63f)/2.5f :
            sound<9.16f ? 9.6f+3.34f*(sound-6.13f)/3.03f : 12.94f+(sound-9.16f);
        shader.safeGetUniform("Rift").set(rift,1-dawn);
        var saved=RenderSystem.getShader();
        int texture=RenderSystem.getShaderTexture(0),cloudTexture=RenderSystem.getShaderTexture(1);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            RenderSystem.setShaderTexture(0,DISK);
            RenderSystem.setShaderTexture(1,CLOUDS);
            RenderSystem.setShader(()->shader);
            var b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION);
            for (int d:new int[]{-16,16}) {
                b.addVertex(d,-16,-16); b.addVertex(d,16,-16); b.addVertex(d,16,16); b.addVertex(d,-16,16);
                b.addVertex(-16,d,-16); b.addVertex(16,d,-16); b.addVertex(16,d,16); b.addVertex(-16,d,16);
                b.addVertex(-16,-16,d); b.addVertex(16,-16,d); b.addVertex(16,16,d); b.addVertex(-16,16,d);
            }
            BufferUploader.drawWithShader(b.buildOrThrow());
            draws++;
            if(brightness>0) {
                RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,GlStateManager.DestFactor.ONE);
                RenderSystem.setShader(GameRenderer::getPositionColorShader);
                var mesh=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
                var plane=rotation.rotateX(-.60f).scale(16);
                bolt(mesh,plane,X[strike],Y[strike],strike,age,brightness);
                if(strike>=9 && strike<=12 && age>.06f)
                    bolt(mesh,plane,-X[strike]*.89f,-Y[strike]*.84f,strike+19,age-.06f,.85f*brightness);
                if(strike==12 && age>.12f)
                    bolt(mesh,plane,-.12f,.73f,42,age-.12f,.78f*brightness);
                BufferUploader.drawWithShader(mesh.buildOrThrow());
                discharges++;
            }
        } finally {
            RenderSystem.setShaderTexture(0,texture);
            RenderSystem.setShaderTexture(1,cloudTexture);
            RenderSystem.setShader(()->saved);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
        }
    }

    // Piecewise displaced leaders bend towards a tangent to the photon ring.
    private void bolt(BufferBuilder mesh,Matrix4f plane,float x,float y,int seed,float elapsed,float intensity) {
        var rng=new Random(39113L+311*seed);
        boolean ground=strike<2 || strike==7 || strike==13;
        float r=(float)Math.hypot(x,y);
        float dx=x/r,dy=y/r;
        float bend=(seed%3==0?1:-1)*(.20f+.24f*pressure);
        float px=x,py=y;
        for(int j=1;j<=48;j++) {
            float u=j/48f;
            if(j>1 && u>elapsed*6.3f) break;
            float side=(float)(Math.sin(u*Math.PI)*bend*u);
            float radial=r+(Math.max(.017f,size*1.024f)-r)*u;
            float ax=ground?x*(1-.26f*u):dx*radial-dy*side;
            float ay=ground?y-(y+1.05f)*u:dy*radial+dx*side;
            float jag=.023f*(1-u*u);
            ax+=rng.nextFloat(-1,1)*jag;
            ay+=rng.nextFloat(-1,1)*jag;
            segment(mesh,plane,px,py,ax,ay,.00295f*(1-.45f*u),intensity);
            if(j%7==3 && j<36) {
                float direction=rng.nextBoolean()?1:-1;
                float a=px,b=py;
                for(int i=0;i<9;i++) {
                    float h=(1-i/10f);
                    float c=a+(.035f*dy*direction-.023f*dx+rng.nextFloat(-.025f,.025f))*h;
                    float d=b+(-.035f*dx*direction-.023f*dy+rng.nextFloat(-.025f,.025f))*h;
                    if(Math.hypot(c,d)<size*1.08f) break;
                    segment(mesh,plane,a,b,c,d,.00165f*h,intensity*.84f*h);
                    a=c; b=d;
                }
            }
            px=ax; py=ay;
        }
    }

    private static void segment(BufferBuilder mesh,Matrix4f m,float x,float y,float u,float v,float width,float amount) {
        float k=width/(float)Math.max(.0001,Math.hypot(u-x,v-y));
        float dx=(v-y)*k,dy=(x-u)*k;
        for(int i=0;i<4;i++) {
            float w=switch(i) { case 0 -> 11; case 1 -> 4.5f; case 2 -> 2; default -> 1; };
            int tint=switch(i) { case 0 -> 0x163dff; case 1 -> 0x195dff; case 2 -> 0x3dbdff; default -> 0xffffff; };
            int alpha=(int)(amount*(i==0?20:i==1?47:i==2?132:255));
            int rgba=tint|(alpha<<24);
            float a=dx*w,b=dy*w;
            mesh.addVertex(m,-x-a-b,y+b-a,1).setColor(rgba);
            mesh.addVertex(m,-x+a-b,y-b-a,1).setColor(rgba);
            mesh.addVertex(m,-u+a+b,v-b+a,1).setColor(rgba);
            mesh.addVertex(m,-u-a+b,v+b+a,1).setColor(rgba);
        }
    }
}
