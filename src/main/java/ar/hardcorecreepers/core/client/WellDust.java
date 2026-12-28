package ar.hardcorecreepers.core.client;

import net.minecraft.client.Minecraft;
import static ar.hardcorecreepers.core.HorizonTimeline.*;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.phys.Vec3;

import static ar.hardcorecreepers.core.BlastPreferences.EVENTS;
import static ar.hardcorecreepers.core.CollapseAtmosphere.active;

/** Free particles in world space. Only the grains and glints of the original blast are used. */
final class WellDust extends TextureSheetParticle {
    static SpriteSet grains;
    private final Vec3 center;
    private final double azimuth, reach, incline, offset;
    private final boolean dark, outward;

    static void emit(ClientLevel level,Vec3 center,int age) {
        var mc=Minecraft.getInstance();
        if (grains==null || age<0 || age>=RELEASE+10 ||
            mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(center)>48*48) return;
        var quality=mc.options.particles().get();
        int budget=switch (quality) { case MINIMAL -> 5; case DECREASED -> 10; default -> 17; };
        boolean outward=age>=RELEASE;
        double radius=wellRadius(active(),age);
        double scale=(.55+.45*Math.min(1,age/18.))*radius/6.;
        int beat=age%100;
        if (age>=WARNING && beat<16) scale+=.14*Math.sin(Math.PI*beat/16);
        double spin=EVENTS.stillSky.get()?0:age*.047+Math.max(0,age-WARNING)*.036;
        var rng=level.random;
        int count=Math.round(budget*(active()?EVENTS.collapse:EVENTS.horizon).particles());
        if (!outward && count>0) {
            double tilt=.32+.24*Math.sin(spin*.25)+center.z*.29;
            int points=count+count/2;
            for (int i=0;i<points;i++) {
                double angle=Math.TAU*(i+rng.nextDouble())/points+spin;
                mc.particleEngine.add(new Lens(level,center,tilt,angle,scale));
            }
        }
        for (int i=0;i<count;i++) {
            boolean dark=!outward && i%4==0;
            boolean glint=!dark && rng.nextInt(17)==0;
            int arm=(age+i)%2;
            double angle=center.x+spin+arm*3.38+rng.nextGaussian()*.055;
            double reach=radius*(arm==0?1:.89)*(.94+.10*rng.nextDouble());
            double rise=.11+rng.nextDouble()*.18;
            if (i%7==2) {
                reach*=.48;
                angle+=1.1;
                rise=.48+rng.nextDouble()*.32;
            }
            if (i%5==1) {
                // Broken upper stream falls obliquely into the mouth during the warning.
                angle+=1.45+rng.nextDouble()*.32;
                rise=age<WARNING ? 2.6+rng.nextDouble()*1.3 : .9+rng.nextDouble()*.65;
                reach*=.72;
            }
            if (dark) {
                angle=rng.nextDouble()*Math.TAU;
                reach=scale*(.22+.44*rng.nextDouble());
                rise=rng.nextDouble()*.24;
            }
            mc.particleEngine.add(new WellDust(level,center,angle,reach,rise,glint,dark,outward));
        }
    }

    // A bent far stream and a narrow foreground band echo the explosion's lens.
    // Grains move independently, with a fixed world-space axis for the whole well.
    private static final class Lens extends TextureSheetParticle {
        private final Vec3 center;
        private final double axis,angle,span,scale;
        Lens(ClientLevel level,Vec3 center,double axis,double angle,double scale) {
            super(level,center.x,center.y,center.z);
            this.center=center;
            this.axis=axis;
            this.angle=angle;
            this.scale=scale;
            this.span=1.12+random.nextDouble()*.69;
            hasPhysics=false;
            lifetime=9;
            setSprite(grains.get(EventHorizon.GRAIN,EventHorizon.LAST));
            quadSize=(float)((.049+.034*random.nextFloat())*Math.sqrt(scale));
            positionInLens();
            xo=x; yo=y; zo=z;
        }

        private void positionInLens() {
            double a=angle+(EVENTS.stillSky.get()?0:age*.102);
            double x=span*Math.cos(a), z=.20*span*Math.sin(a);
            double bend=(z<0 ? .84 : -.12)/(1+Math.pow(x/.72,4));
            double h=.36+.13*x+bend;
            z-=.44*bend;
            double cos=Math.cos(axis),sin=Math.sin(axis);
            setPos(center.x+scale*(cos*x-sin*z),center.y+scale*h,center.z+scale*(sin*x+cos*z));
            float l=(float)Math.clamp(1.8-span+.16*Math.sin(3*a),0,1);
            if(HorizonEffects.blueWell(center)) setColor(.13f+.65f*l,.64f+.36f*l,1);
            else setColor(.51f+.49f*l,.27f+.73f*l,1);
            setAlpha(Math.min(1,(lifetime-age)*.38f));
        }

        @Override public void tick() {
            if (++age>=lifetime) { remove(); return; }
            xo=x; yo=y; zo=z;
            positionInLens();
        }

        @Override protected int getLightColor(float partial) { return LightTexture.FULL_BRIGHT; }
        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }

    private WellDust(ClientLevel level,Vec3 center,double angle,double reach,double rise,
                     boolean glint,boolean dark,boolean outward) {
        super(level,center.x,center.y,center.z);
        this.center=center;
        this.azimuth=angle;
        this.reach=reach;
        this.incline=rise;
        this.dark=dark;
        this.outward=outward;
        offset=random.nextDouble();
        lifetime=outward?13:dark?16:24;
        hasPhysics=false;
        setSprite(grains.get(glint ? EventHorizon.STAR : EventHorizon.GRAIN,EventHorizon.LAST));
        quadSize=dark ? .105f+random.nextFloat()*.075f : glint ? .16f : .042f+.052f*random.nextFloat();
        orbit();
        xo=x; yo=y; zo=z;
    }

    private void orbit() {
        double t=(age+offset)/lifetime;
        double u=outward ? 1-t : t;
        double a=azimuth+4.25*u+2.3*u*u;
        double r=reach*(1-u*u);
        double h=(dark ? .28 : .08)+incline*(1-u*u*u)+.11*Math.sin(3*a)*(1-u);
        if (outward) h+=t*1.3;
        setPos(center.x+r*Math.cos(a),center.y+h,center.z+r*Math.sin(a));
        if (dark) {
            float edge=(float)(r*r);
            if(HorizonEffects.blueWell(center)) setColor(.01f+.3f*edge,.08f+1.08f*edge,.23f+1.35f*edge);
            else setColor(.08f+.68f*edge,.025f+.29f*edge,.19f+1.35f*edge);
        }
        else if(HorizonEffects.blueWell(center)) setColor((float)(.12+.56*u),(float)(.61+.39*u),1);
        else setColor((float)(.46+.54*u),(float)(.18+.74*u*u),1);
        setAlpha((float)Math.min(1,Math.min(t*6,(1-t)*8)));
    }

    @Override public void tick() {
        if (++age>=lifetime) { remove(); return; }
        xo=x; yo=y; zo=z;
        orbit();
    }

    @Override protected int getLightColor(float partial) { return LightTexture.FULL_BRIGHT; }
    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
}
