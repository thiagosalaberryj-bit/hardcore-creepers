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
