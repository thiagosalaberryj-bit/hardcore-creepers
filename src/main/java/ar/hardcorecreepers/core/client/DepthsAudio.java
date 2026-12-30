package ar.hardcorecreepers.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** Client-local acoustics. All layers obey the vanilla Ambient slider. */
final class DepthsAudio {
    private static final SoundEvent HOLLOW=SoundEvent.createVariableRangeEvent(ResourceLocation.parse("hc5core:depths.hollow"));
    private static final ResourceLocation ANSWER=ResourceLocation.parse("hc5core:depths.answer");
    private static final ResourceLocation RUBBLE=ResourceLocation.parse("hc5core:depths.rubble");
    private static CaveLoop air;
    private static SoundInstance reply,fall;
    private static int nextFall, nextReply, lastHit, firstHit;

    private static final class CaveLoop extends AbstractTickableSoundInstance {
        float target=.37f;
        CaveLoop() {
            super(HOLLOW,SoundSource.AMBIENT,RandomSource.create());
            looping=true;
            relative=true;
            attenuation=Attenuation.NONE;
            volume=.025f;
        }
        @Override public void tick() {
            volume+=(target-volume)*.12f;
            if (volume<.005f && target==0) stop();
        }
    }

    static void clear() {
        if (air!=null) air.target=0;
        air=null;
        var manager=Minecraft.getInstance().getSoundManager();
        if (reply!=null) manager.stop(reply);
        if (fall!=null) manager.stop(fall);
        reply=fall=null;
        nextReply=firstHit=lastHit=nextFall=0;
    }

    private static SoundInstance play(Minecraft mc, ResourceLocation id,Vec3 pos,float volume) {
        var sound=new SimpleSoundInstance(id,SoundSource.AMBIENT,volume,.89f+mc.level.random.nextFloat()*.17f,
            RandomSource.create(),false,0,SoundInstance.Attenuation.LINEAR,pos.x,pos.y,pos.z,false);
        mc.getSoundManager().play(sound);
        return sound;
    }

    static void tick(Minecraft mc,int age,boolean blackout) {
        var player=mc.player;
        var r=mc.level.random;
        if (air==null || age%40==0 && !mc.getSoundManager().isActive(air)) {
            air=new CaveLoop();
            mc.getSoundManager().play(air);
        }
        air.target=blackout ? .18f : .37f;
        var eye=player.getEyePosition();
        var facing=Vec3.directionFromRotation(0,player.getYRot());
        var side=new Vec3(facing.z,0,-facing.x);
        if (nextFall==0) nextFall=age+49;
        if (mc.gameMode!=null && mc.gameMode.isDestroying() && age>=nextReply) {
            if (firstHit==0) firstHit=age;
            lastHit=age;
        }
        // Wait for a break in the player's own mining. Also answer long uninterrupted digs.
        if (firstHit>0 && (age-lastHit>=7 || age-firstHit>=65)) {
            if (!blackout) {
                var behind=eye.subtract(facing.scale(4)).add(side.scale(r.nextBoolean()?3:-3));
                reply=play(mc,ANSWER,behind,1f);
                nextFall=Math.max(nextFall,age+65);
            }
            nextReply=age+46;
            firstHit=0;
        }
        if (!blackout && firstHit==0 && age>=nextFall) {
            var above=eye.add(0,2.3,0).add(side.scale(r.nextBoolean()?5:-5)).subtract(facing.scale(2));
            fall=play(mc,RUBBLE,above,.82f);
            nextFall=age+151+r.nextInt(145);
        }
    }

    private DepthsAudio() {}
}
