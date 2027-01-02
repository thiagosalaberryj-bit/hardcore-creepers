package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.WorldEvent;
import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPauseChangeEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.client.event.sound.PlayStreamingSourceEvent;

/** One non-positional score per client. Server phase updates renew the lease. */
@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class EventMusic extends AbstractTickableSoundInstance {
    // All event masters match Collapse at -13.1 LUFS before the player's volume controls.
    private static final float SCORE_GAIN = .84f;
    private static EventMusic current;
    private final WorldEvent event;
    private final ClientLevel level;
    private final int segment, offset;
    private int ttl, lastOffset;
    private long serial;
    private float target;
    private int duck;
    private ChannelAccess.ChannelHandle channel;
    private volatile boolean paused;
    private volatile boolean streamStarted;
    private float biomeGain = 1f;

    // A custom menu can pause the integrated server without calling Minecraft.pauseGame().
    public void bind(ChannelAccess.ChannelHandle handle) {
        channel = handle;
        setPaused(Minecraft.getInstance().isPaused());
    }

    private void setPaused(boolean pause) {
        if (paused == pause) return;
        paused = pause;
        if (channel != null) channel.execute(pause ? Channel::pause : Channel::unpause);
    }

    @SubscribeEvent public static void pauseChanged(ClientPauseChangeEvent.Post e) {
        if (current != null) current.setPaused(e.isPaused());
    }

    // Stream decoding can finish on the sound thread after the pause transition.
    @SubscribeEvent public static void streamReady(PlayStreamingSourceEvent e) {
        if (e.getSound() instanceof EventMusic music) {
            music.streamStarted = true;
            if (music.paused) e.getChannel().pause();
        }
    }

    /** Apply only to AmbientSounds loops, after Minecraft's own volume controls. */
    public static float biomeAmbienceGain() {
        var music = current;
        if (music == null || !music.streamStarted || music.isStopped()
                || music.channel == null || music.channel.isStopped()) return 1f;
        var mc = Minecraft.getInstance();
        if (music.level != mc.level || !mc.getSoundManager().isActive(music)
                || mc.options.getSoundSourceVolume(SoundSource.MASTER) == 0
                || mc.options.getSoundSourceVolume(SoundSource.MUSIC) == 0
                || BlastPreferences.EVENTS.soundGain(music.getLocation().getPath()) == 0) return 1f;
        return music.biomeGain;
    }

    public static float stormEffects(boolean warning) {
        if (current == null || current.event != WorldEvent.STORM || current.ttl <= 0) return 1;
        float music = Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MUSIC)
            * BlastPreferences.EVENTS.storm.music();
        if (music <= 0) return 1;
        // Keep imminent strikes audible even with the music slider near its minimum.
        return warning ? .55f : .35f;
    }

    static void duck() {
        if (current!=null && current.event==WorldEvent.HORIZON && BlastPreferences.EVENTS.horizon.warning()>0
                && Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.AMBIENT)>0)
            current.duck=15;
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
                && Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.AMBIENT)>0 ? .46f : SCORE_GAIN)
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
            // Keep the background steady across consecutive segments of the same event.
            boolean continuing = current != null && current.event == event && current.level == mc.level;
            float background = continuing ? current.biomeGain : 1f;
            // Preserve the attack at each score boundary, including the final minute of Horizon.
            float start = continuing && event == WorldEvent.HORIZON && current.segment != segment
                ? current.volume : .02f;
            reset();
            mc.getMusicManager().stopPlaying();
            current = new EventMusic(event,mc.level,segment,elapsed);
            current.biomeGain = background;
            current.volume = start;
            current.serial=serial;
            manager.play(current);
        }
        current.lastOffset=elapsed;
        // The storm also sends short negative presage signals, every 90 ticks.
        current.ttl = phase < 0 ? 100 : 46;
        current.target = SCORE_GAIN;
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
            if (streamStarted) biomeGain = Math.max(.2f, biomeGain - .1f);
            // Keep the master running. Make room for the transient, then ease back in.
            float gain = duck > 0 ? target * .64f : target;
            float rise = switch (event) {
                case COLLAPSE -> .032f;
                case HORIZON -> .05f;
                default -> .12f;
            };
            volume += Math.clamp(gain-volume, -.11f, rise);
            if (duck > 0) duck--;
        } else if ((volume -= .025f) <= 0) {
            volume = 0;
            stop();
            if (current == this) current = null;
        } else {
            biomeGain = Math.min(1f, biomeGain + .025f);
        }
    }
}
