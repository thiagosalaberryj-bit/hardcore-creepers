package ar.hardcorecreepers.core.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Creeper;

/** One continuous positional warning, renewed by the field packets, including on a cancelled fuse. */
public final class SingularityCharge extends AbstractTickableSoundInstance {
    private static final Map<Integer,SingularityCharge> active=new HashMap<>();
    private final Creeper mob;
    private int ttl=5;
    private int last;

    private SingularityCharge(Creeper c,int tick,float progress) {
        super(SoundEvent.createVariableRangeEvent(ResourceLocation.parse("hc5core:singularity.charge")),
            SoundSource.HOSTILE,RandomSource.create());
        mob=c;
        x=c.getX(); y=c.getY(); z=c.getZ();
        pitch=Math.clamp(100f*progress/(tick+1),.5f,2f);
        volume=1.25f;
    }

    // The default distance cutoff clips the far half of a 32-block field.
    // The bright edge lives briefly so the previous radius doesn't look active.
    public static void rim(Creeper c,int radius,float amount,float progress,boolean electric) {
        var mc=Minecraft.getInstance();
        if(mc.player==null || mc.player.distanceToSqr(c)>64*64) return;
        HorizonEffects.matchWell(c.position(),electric);
        int count=Math.clamp(Math.round(radius*5f*amount),12,240);
        for(int i=0;i<count;i++) {
            double angle=Math.TAU*i/count;
            var p=mc.particleEngine.createParticle(net.minecraft.core.particles.ParticleTypes.END_ROD,
                c.getX()+radius*Math.cos(angle),c.getY()+.28,c.getZ()+radius*Math.sin(angle),0,.012,0);
            if(p!=null) {
                p.setColor(electric?.64f:.75f,electric?.98f:.32f+.22f*progress,1f);
                p.scale(1.55f);
                p.setLifetime(6);
            }
        }
    }

    public static void spiral(Creeper c,int radius,float amount,int tick,float progress,boolean electric) {
        var mc=Minecraft.getInstance();
        if(mc.player==null || mc.player.distanceToSqr(c)>64*64) return;
        int arms=switch(mc.options.particles().get()) {
            case ALL -> 3;
            case DECREASED -> 2;
            case MINIMAL -> 0;
        };
        int steps=Math.clamp(Math.round(radius*1.65f*amount),6,54);
        // Positive azimuth follows the server's inward.yRot(). Each successive
        // sample starts farther down the same arm, trailing the moving head.
        for(int arm=0;arm<arms;arm++) for(int i=0;i<steps;i++) {
            double u=(i+1-(tick%12)/12.0)/steps;
            double r=1+(radius-1)*u*u;
            double a=Math.TAU*arm/arms+tick*.085-5.2*u;
            double x=Math.cos(a), z=Math.sin(a);
            double h=.25+1.25*(1-u)*(1-u);
            var p=mc.particleEngine.createParticle(net.minecraft.core.particles.ParticleTypes.END_ROD,
                c.getX()+x*r,c.getY()+h,c.getZ()+z*r,-.18*z-.06*x,.012,.18*x-.06*z);
            if(p!=null) {
                if(electric) p.setColor(.64f-.45f*(float)u,.98f-.22f*(float)u,1);
                else {
                    // Keep the outer spiral violet, even at maximum fuse brightness.
                    float luminance=.44f*(1-(float)u)+.56f*progress;
                    p.setColor(.57f+.35f*luminance,.21f+.48f*luminance,1);
                }
                p.scale(1.25f-.4f*(float)u);
                p.setLifetime(7);
            }
        }
    }

    public static void update(Creeper c,int tick,float progress) {
        var instance=active.get(c.getId());
        if (instance==null || instance.mob!=c || tick<instance.last) {
            if (instance!=null) instance.stop();
            instance=new SingularityCharge(c,tick,progress);
            active.put(c.getId(),instance);
            Minecraft.getInstance().getSoundManager().play(instance);
        }
        instance.last=tick;
        instance.ttl=5;
    }

    static void advance() {
        active.values().removeIf(s->{
            if (s.mob.level()==Minecraft.getInstance().level && s.mob.isAlive() && --s.ttl>0) return false;
            s.stop();
            return true;
        });
    }

    static void clear() { active.values().forEach(SingularityCharge::stop); active.clear(); }

    @Override public void tick() {
        x=mob.getX(); y=mob.getY(); z=mob.getZ();
    }
}
