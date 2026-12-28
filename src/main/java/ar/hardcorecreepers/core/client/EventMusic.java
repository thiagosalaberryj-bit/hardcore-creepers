package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.WorldEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SelectMusicEvent;

/** One non-positional score per client. Server phase updates renew the lease. */
@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class EventMusic extends AbstractTickableSoundInstance {
    private static EventMusic current;
    private final WorldEvent event;
    private final ClientLevel level;
    private final int segment, offset;
    private int ttl, lastOffset;
    private long serial;
    private float target;
    private int duck;

    static void duck() {
        if (current!=null && current.event==WorldEvent.HORIZON) current.duck=15;
    }

    public static void collapseImpact() {
        if (current!=null && current.event==WorldEvent.COLLAPSE && BlastPreferences.EVENTS.collapse.warning()>0
                && Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.AMBIENT)>0)
            current.duck=8;
    }

    private EventMusic(WorldEvent event, ClientLevel level,int segment,int offset) {
        super(SoundEvent.createVariableRangeEvent(ResourceLocation.parse("hc5core:music." + event.id() + (segment>1 ? segment : ""))),
            SoundSource.MUSIC, RandomSource.create());
        this.segment=segment;
        this.offset=offset;
        this.event = event;
        this.level = level;
        volume = .02f;
        relative = true;
        looping = false;
        attenuation = SoundInstance.Attenuation.NONE;
    }

    static void phase(WorldEvent event,int phase,int elapsed) {
        // Storm track 1 is the warning. Tracks 2–6 start on the server's five phase boundaries.
        int segment=event==WorldEvent.HORIZON ? phase : 1+Math.max(0,phase);
        if (event==WorldEvent.STORM) elapsed%=phase<0 ? 15 : 117;
        update(event,segment,phase,elapsed,0);
    }

    static void regional(WorldEvent event,int offset,long serial) {
        update(event,1,offset<0 ? 0 : 1,offset,serial);
    }

    /** A single continuous master starts on the first second of the omen.
     *  With a shortened encounter fade the cue under the last sky transition. */
    public static void collapse(int age, int remaining) {
        update(WorldEvent.COLLAPSE,1,age<0 || age>=600 ? 0 : 1,Math.max(0,age),0);
        if (age>=0 && age<600 && current!=null && current.event==WorldEvent.COLLAPSE)
            current.target=(age>=3 && age<15 && BlastPreferences.EVENTS.collapse.ambient()>0
                && Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.AMBIENT)>0 ? .46f : .84f)
                *Math.clamp(remaining/3f,0f,1f);
    }

    private static void update(WorldEvent event,int segment,int phase,int elapsed,long serial) {
        var mc = Minecraft.getInstance();
        var manager = mc.getSoundManager();
        if (phase == 0) {
            if (current != null && current.event == event) current.ttl = 0;
            return;
        }
        var settings = BlastPreferences.EVENTS;
        float gain = settings.soundGain("music."+event.id());
        if (gain == 0 || mc.options.getSoundSourceVolume(SoundSource.MUSIC) == 0
                || mc.options.getSoundSourceVolume(SoundSource.MASTER) == 0) {
            reset();
            return;
        }
        if (current == null || current.event != event || current.segment!=segment || current.level != mc.level
                || current.serial!=serial || !manager.isActive(current)
                || event!=WorldEvent.STORM && (elapsed<current.lastOffset || elapsed>current.lastOffset+2)) {
            reset();
            mc.getMusicManager().stopPlaying();
            current = new EventMusic(event,mc.level,segment,elapsed);
            current.serial=serial;
            manager.play(current);
        }
        current.lastOffset=elapsed;
        // The storm also sends short negative presage signals, every 90 ticks.
        current.ttl = phase < 0 ? 100 : 46;
        current.target = event == WorldEvent.STORM ? (phase < 0 ? .66f : .85f + .025f * phase)
            : event==WorldEvent.HORIZON ? .9f : .65f;
    }

    // Resume mid-phase on the IO thread. Discard short chunks, never buffer the entire score.
    @Override public java.util.concurrent.CompletableFuture<net.minecraft.client.sounds.AudioStream> getStream(
            net.minecraft.client.sounds.SoundBufferLibrary buffers,net.minecraft.client.resources.sounds.Sound sound,boolean loop) {
        var stream=buffers.getStream(sound.getPath(),loop);
        if (offset<=0) return stream;
        return stream.thenApplyAsync(audio -> {
            try {
                var format=audio.getFormat();
                int bytes=(int)(offset*format.getFrameRate())*format.getFrameSize();
                while (bytes>0 && !isStopped()) {
                    int read=audio.read(Math.min(65536,bytes)).remaining();
                    if (read==0) break;
                    bytes-=read;
                }
                return audio;
            } catch (java.io.IOException ex) {
                try { audio.close(); } catch (java.io.IOException ignored) {}
                throw new java.util.concurrent.CompletionException(ex);
            }
        },net.minecraft.Util.nonCriticalIoPool());
    }

    @SubscribeEvent
    public static void select(SelectMusicEvent e) {
        if (current != null && current.level == Minecraft.getInstance().level
                && Minecraft.getInstance().getSoundManager().isActive(current)) e.setMusic(null);
    }

    static void reset() {
        if (current != null) current.stop();
        current = null;
    }

    // Changing dimensions can drop the audio channel before the next sound tick.
    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload e) {
        if (e.getLevel() instanceof ClientLevel level && current!=null && current.level==level) reset();
    }

    @Override public void tick() {
        if (level != Minecraft.getInstance().level) { stop(); return; }
        if (ttl > 0) {
            ttl--;
            // Keep the master running. Make room for the transient, then ease back in.
            if (event==WorldEvent.COLLAPSE) {
                float gain=duck>0 ? target*.64f : target;
                volume+=Math.clamp(gain-volume,-.11f,.032f);
                if (duck>0) duck--;
            }
            else if (duck>0) { duck--; volume=Math.max(0,volume-.16f); }
            else volume += Math.clamp(target-volume,-.018f,event==WorldEvent.HORIZON ? .05f : .12f);
        } else if ((volume -= .025f) <= 0) {
            volume = 0;
            stop();
            if (current == this) current = null;
        }
    }
}
