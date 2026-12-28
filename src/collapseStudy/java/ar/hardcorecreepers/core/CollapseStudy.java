package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.client.ProfileScreen;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import org.joml.Vector3f;
import java.io.IOException;
import java.nio.file.Files;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Only the isolated study client loads this class. No event or player data. */
@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class CollapseStudy {
    static final boolean SEISMIC=Boolean.getBoolean("hc5core.seismic");
    static final boolean DUSK=Boolean.getBoolean("hc5core.dusk");
    static final boolean VORTEX=Boolean.getBoolean("hc5core.vortex");
    static final boolean SINGULARITY=Boolean.getBoolean("hc5core.singularity");
    static final boolean TEMPEST=Boolean.getBoolean("hc5core.tempest");
    static final boolean ISLANDS=SINGULARITY || TEMPEST || Boolean.getBoolean("hc5core.islands");
    private static final String NAME=(SEISMIC?"El Colapso 5.7 - ":DUSK?"El Colapso 5.6 - ":VORTEX?"El Colapso 5.5 - ":SINGULARITY?"El Colapso 5.4 - ":TEMPEST?"El Colapso 5.3 - ":ISLANDS?"El Colapso 5.2 - ":"El Colapso 5.1 - ")+System.currentTimeMillis();
    private static final String ENCODER=System.getProperty("hc5core.studyEncoder");
    private static final boolean SOFT=Boolean.getBoolean("hc5core.softSky");
    static final boolean NIGHT=DUSK && Boolean.getBoolean("hc5core.fullNight");
    static final boolean PULSES=DUSK && Boolean.getBoolean("hc5core.pulseStudy");
    private static final boolean CYCLE=Boolean.getBoolean("hc5core.skyCycle");
    private static final int[] TIMES={0,6,12,82,223,378,391,519,570,592};

    public static float travel() {
        return running && CYCLE && frame>=1080 && frame<1260 ? (frame-1080)/180f : -1;
    }
    private static final int FPS=30, LENGTH=(CYCLE?6*TIMES.length:PULSES?94:NIGHT?604:SEISMIC?60:48)*FPS;
    private static final int[] STILLS=CYCLE?new int[]{130,192,301,358,388,447,638,801,981,1175,1356,1521,1741}:PULSES?new int[]{64,128,397,750,905,960,1080,1485,1570,1730,1810,2025,2430,2665,2775}:NIGHT?DuskLab.NIGHT_FRAMES:SEISMIC?SeismicLab.FRAMES:DUSK?DuskLab.FRAMES:VORTEX?VortexLab.FRAMES:SINGULARITY?SingularityLab.FRAMES:TEMPEST?TempestLab.FRAMES:ISLANDS?IslandLab.FRAMES:new int[]{30,110,160,219,252,270,283,318,417,529,632,690,751,840,912,1008,1078,1128,1186,1230,1274,1320,1425};
    private static final String[] NAMES=CYCLE?new String[]{"inicio","rama","presagio","grieta","apertura","desgarro","fractura","gravedad","tormenta","nubes","final","ocaso","alba"}:PULSES?new String[]{"aviso","presagio","ruptura","crecimiento","pulso","ascenso","islas","suspension","caida","alerta","segundo","campo","cierre","amanecer","fin"}:NIGHT?DuskLab.NIGHT_SHOTS:SEISMIC?SeismicLab.SHOTS:DUSK?DuskLab.SHOTS:VORTEX?VortexLab.SHOTS:SINGULARITY?SingularityLab.SHOTS:TEMPEST?TempestLab.SHOTS:ISLANDS?IslandLab.SHOTS:new String[]{"ocaso","primer-rayo","fisura","tormenta","grieta","apertura","espacio","semilla","ignicion","disco",
        "orbita","escala","atraccion","paisaje","flanco","retorno","convergencia","nucleo","limite",
        "contraccion","descarga","calma","amanecer"};
    private static int ticks,frame,shot,lightUpdates,waitFrom=-1;
    private static boolean launched,running,finished;
    private static volatile boolean ready;
    private static Process video;
    private static final CollapseSky sky=DUSK?CollapseAtmosphere.sky:new CollapseSky();


    @SubscribeEvent public static void fov(ViewportEvent.ComputeFov e) {
        if (running) e.setFOV(SEISMIC?SeismicLab.fov():DUSK?70:VORTEX || SINGULARITY && IslandLab.age>=260 ? 101 : 70);
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post e) throws IOException {
        var mc=Minecraft.getInstance();
        if (finished && !running) return;
        if (!launched && mc.screen instanceof TitleScreen && mc.getOverlay()==null) {
            launched=true;
            var settings=new LevelSettings(NAME,GameType.CREATIVE,false,SINGULARITY || TEMPEST?Difficulty.NORMAL:Difficulty.PEACEFUL,true,
                new GameRules(),WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel(NAME,settings,new WorldOptions(514L,false,false),
                r -> r.registryOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).createWorldDimensions(),mc.screen);
            return;
        }
        var server=mc.getSingleplayerServer();
        if (server==null || !NAME.equals(server.getWorldData().getLevelName()) || mc.player==null || mc.level==null) return;
        if (mc.screen instanceof ProfileScreen) mc.setScreen(null);
        if (++ticks==1) {
            // The desktop may initially clamp the study window to its work area.
            // Request the capture size before the encoder observes its first frame.
            if (mc.getMainRenderTarget().width!=1920 || mc.getMainRenderTarget().height!=1080) {
                long handle=mc.getWindow().getWindow();
                org.lwjgl.glfw.GLFW.glfwRestoreWindow(handle);
                org.lwjgl.glfw.GLFW.glfwSetWindowSize(handle,1920,1080);
            }
            mc.options.gamma().set(.68);
            if (ENCODER!=null) mc.options.framerateLimit().set(ISLANDS?60:FPS);
        }
        if(Boolean.getBoolean("hc5core.blastRange")) {
            if(ticks==15) server.execute(()->RangeLab.prepare(server));
            if(ticks==100) server.execute(()->RangeLab.measure(server));
            if(RangeLab.done) {
                Files.write(mc.gameDirectory.toPath().resolve("damage.csv"),RangeLab.results);
                Files.writeString(mc.gameDirectory.toPath().resolve("study.result"),"ok shots=0 range=true film=false soft=false");
                mc.stop();
            }
            if(ticks>160) throw new AssertionError("Range test timed out");
            return;
        }
        if (ticks==17) server.execute(()->{
            SouthRidge.build(server);
            ready=true;
        });
        if (SEISMIC && running) SeismicLab.input(mc);
        if (NIGHT && running && mc.player!=null && mc.player.tickCount%20==0)
            System.out.println("NIGHT frame="+frame+" t="+IslandLab.age+" sky="+CollapseAtmosphere.active());
        if (finished) {
            if (video!=null) {
                video.getOutputStream().close();
                try { if (video.waitFor()!=0) throw new IOException("Film failed"); }
                catch (InterruptedException ex) { throw new IOException(ex); }
            }
            if(ISLANDS && ENCODER!=null) Files.writeString(mc.gameDirectory.toPath().resolve("sync.csv"),sync);
            if(SEISMIC) SeismicLab.verify();
            else if(DUSK) DuskLab.verify();
            else if(VORTEX) VortexLab.verify(mc.gameDirectory.toPath());
            else if(SINGULARITY) SingularityLab.verify(mc.gameDirectory.toPath());
            else if(TEMPEST) TempestLab.verify(mc.gameDirectory.toPath());
            else if(ISLANDS) IslandLab.verify(mc.gameDirectory.toPath());
            if (shot!=NAMES.length || !SEISMIC && (!DUSK && lightUpdates<1 || sky.draws<shot || sky.discharges==0 || !DUSK && sky.size!=0))
                throw new IllegalStateException("Incomplete sky study "+shot);
            String result="shots="+shot+" sky="+sky.draws+" bolts="+sky.discharges+" lights="+lightUpdates;
            Files.writeString(mc.gameDirectory.toPath().resolve("study.result"),"ok "+result+" film="+(video!=null)+" soft="+SOFT);
            System.out.println("COLLAPSE "+result+" soft="+SOFT);
            running=false;
            mc.stop();
        } else if (!running && ready && ticks>120 && mc.screen==null && mc.level.getDayTime()%24000==13400) {
            mc.options.hideGui=!PULSES;
            mc.gui.getChat().clearMessages(false);
            running=true;
            frame=-10;
            if(SEISMIC) SeismicLab.begin(server);
            else if(DUSK) DuskLab.begin(server);
            else if(VORTEX) VortexLab.begin(server);
            else if(SINGULARITY) SingularityLab.begin(server);
            else if(TEMPEST) TempestLab.begin(server);
            else if(ISLANDS) IslandLab.begin(server);
        } else if (ticks>(NIGHT?13000:5400)) throw new IllegalStateException("Study timed out");
    }

    @SubscribeEvent public static void prepare(RenderFrameEvent.Pre e) {
        if (!running || finished) return;
        var mc=Minecraft.getInstance();
        if(SEISMIC || DUSK) return;
        float t=Math.max(0,frame)/(float)FPS;
        if(CYCLE) {
            float seconds=TIMES[Math.min(TIMES.length-1,(int)(t/6))]+t%6;
            sky.night(seconds,600,30,SOFT,false,1);
            sky.pulse(seconds>=30 && seconds<600 ? seconds%30 : 100,SOFT);
            mc.player.yRotO=0;
            mc.player.setYRot(0);
            mc.player.xRotO=-29;
            mc.player.setXRot(-29);
            return;
        }
        if(ISLANDS) {
            t=Math.max(0,IslandLab.age+mc.getTimer().getGameTimeDeltaPartialTick(false))/20f;
            sky.advance(t,SOFT);
            sky.pulse(t-(TEMPEST?TempestLab.PULSE:IslandLab.PULSE)/20f,SOFT);
            if(VORTEX) return;
            if(SINGULARITY) SingularityLab.camera(mc.player,t);
            else if(TEMPEST) TempestLab.camera(mc.player,t);
            else IslandLab.camera(mc.player,t);
            return;
        }
        sky.advance(t,SOFT);
        float pan=CollapseSky.ramp(t,25.6f,28.9f)-CollapseSky.ramp(t,29.6f,33.2f);
        float look=CollapseSky.ramp(t,2,11)-CollapseSky.ramp(t,42,47);
        mc.player.yRotO=66*pan;
        mc.player.setYRot(mc.player.yRotO);
        mc.player.xRotO=-16-7.5f*look+8*pan;
        mc.player.setXRot(mc.player.xRotO);
    }

    public static Vector3f skylight(Vector3f original) {
        if (!running || SEISMIC || DUSK) return original;
        lightUpdates++;
        return sky.skylight();
    }

    @SubscribeEvent public static void fog(ViewportEvent.ComputeFogColor e) {
        if (!running || SEISMIC || DUSK || e.getCamera().getFluidInCamera()!=net.minecraft.world.level.material.FogType.NONE) return;
        var color=sky.horizon();
        e.setRed(color.x); e.setGreen(color.y); e.setBlue(color.z);
    }

    @SubscribeEvent public static void draw(RenderLevelStageEvent e) {
        if (!SEISMIC && !DUSK && running && e.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY
            && e.getCamera().getFluidInCamera()==net.minecraft.world.level.material.FogType.NONE)
            sky.draw(CollapseAtmosphere.shader,e.getModelViewMatrix());
    }

    @SubscribeEvent public static void capture(RenderFrameEvent.Post e) throws IOException {
        if (!running || finished) return;
        var mc=Minecraft.getInstance();
        var target=mc.getMainRenderTarget();
        if(ISLANDS) {
            if(IslandLab.age<0) return;
            int to=Math.min(LENGTH-1,(int)((IslandLab.age+mc.getTimer().getGameTimeDeltaPartialTick(false))*1.5));
            if(frame<0) frame=0;
            while(frame<=to) {
                if(shot<STILLS.length && frame==STILLS[shot]) {
                    if(target.width!=1920 || target.height!=1080) throw new AssertionError("Unexpected resolution");
                    var dir=Files.createDirectories(mc.gameDirectory.toPath().resolve("screenshots"));
                    try(var image=Screenshot.takeScreenshot(target)) { image.writeToFile(dir.resolve(NAMES[shot]+".png")); }
                    shot++;
                }
                if(ENCODER!=null) {
                    if(frame%30==0) {
                        var audio=mc.gameDirectory.toPath().resolve("game.wav");
                        if(Files.exists(audio)) sync.append(frame).append(',').append(Files.size(audio)).append('\n');
                    }
                    record(mc);
                }
                frame++;
            }
            finished=frame>=LENGTH;
            return;
        }
        if (shot<STILLS.length && frame==STILLS[shot]) {
            if (ENCODER==null) {
                if (waitFrom<0) waitFrom=ticks;
                if (ticks-waitFrom<2) return;
                waitFrom=-1;
            }
            if (target.width!=1920 || target.height!=1080 || sky.draws<1
                || (frame==690 && Math.abs(sky.size-CollapseSky.MAX_SIZE)>.0001f))
                throw new AssertionError(NAMES[shot]+" "+target.width+"x"+target.height+" "+sky.size);
            try (var image=Screenshot.takeScreenshot(target)) {
                var dir=mc.gameDirectory.toPath().resolve("screenshots");
                Files.createDirectories(dir);
                image.writeToFile(dir.resolve(NAMES[shot]+".png"));
            }
            shot++;
        }
        if (ENCODER!=null && frame>=0) record(mc);
        if (frame<0 || ENCODER!=null) frame++;
        else frame=shot<STILLS.length ? STILLS[shot] : LENGTH;
        if (frame>=LENGTH) finished=true;
    }

    private static final StringBuilder sync=new StringBuilder();
    private static byte[] pixels;
    private static java.nio.ByteBuffer buffer;
    private static void record(Minecraft mc) throws IOException {
        var target=mc.getMainRenderTarget();
        if (video==null) {
            var dir=mc.gameDirectory.toPath().toAbsolutePath();
            video=new ProcessBuilder(ENCODER,"-nostdin","-v","error","-y","-f","rawvideo","-pixel_format","rgba",
                "-video_size",target.width+"x"+target.height,"-framerate",Integer.toString(FPS),"-i","pipe:0",
                "-vf","vflip,pad=ceil(iw/2)*2:ceil(ih/2)*2,setsar=1","-an",
                "-c:v","libx264","-threads","4","-preset","veryfast","-crf",NIGHT?"22":"16","-pix_fmt","yuv420p",
                dir.resolve("estudio.mp4").toString()).redirectError(dir.resolve("estudio.log").toFile()).start();
            pixels=new byte[target.width*target.height*4];
            buffer=org.lwjgl.BufferUtils.createByteBuffer(pixels.length);
        }
        com.mojang.blaze3d.systems.RenderSystem.bindTexture(target.getColorTextureId());
        org.lwjgl.opengl.GL11.glPixelStorei(org.lwjgl.opengl.GL11.GL_PACK_ROW_LENGTH,0);
        org.lwjgl.opengl.GL11.glGetTexImage(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,0,org.lwjgl.opengl.GL11.GL_RGBA,
            org.lwjgl.opengl.GL11.GL_UNSIGNED_BYTE,buffer.clear());
        buffer.get(pixels);
        video.getOutputStream().write(pixels);
    }
}
