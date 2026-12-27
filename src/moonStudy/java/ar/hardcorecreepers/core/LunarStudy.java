package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.client.ProfileScreen;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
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
public final class LunarStudy {
    private static final String NAME="Luna 5.1 - "+System.currentTimeMillis();
    private static final String ENCODER=System.getProperty("hc5core.studyEncoder");
    // Orange, blue, white, violet and red. Rows preserve the approved order.
    private static final int[][] ORDERS={{0,1,2},{4,2,3},{1,3,0},{2,0,4},{3,4,1}};
    private static final float[] CHANNELS=new float[5];
    private static final int FPS=30, LENGTH=27*FPS;
    private static final int[] STILLS={-1,90,180,300,420,540,660,780};
    private static final String[] NAMES={"normal","grande","detalle","fractura","naranja","azul","blanco","paisaje"};
    private static int ticks,frame,shot,calls;
    private static float seconds,open,zoom;
    private static boolean launched,running,finished;
    private static volatile boolean ready;
    private static ShaderInstance shader;
    private static Process video;

    @SubscribeEvent public static void register(RegisterShadersEvent e) throws IOException {
        e.registerShader(new ShaderInstance(e.getResourceProvider(),ResourceLocation.parse("hc5core:lunar_study"),
            DefaultVertexFormat.POSITION_TEX),s -> shader=s);
    }
    public static float scale() { return !running || frame<0 ? 1 : 2.8f; }

    public static ShaderInstance shader() {
        if (!running || frame<0) return null;
        if (shader==null) throw new IllegalStateException("Missing study shader");
        shader.safeGetUniform("Scene").set(open,seconds,80f/scale(),CHANNELS[4]);
        shader.safeGetUniform("Lights").set(CHANNELS[0],CHANNELS[1],CHANNELS[2],CHANNELS[3]);
        calls++;
        return shader;
    }

    private static float ease(float t) {
        t=Math.clamp(t,0,1);
        return t*t*(3-2*t);
    }

    @SubscribeEvent public static void fov(ViewportEvent.ComputeFov e) {
        if (running) e.setFOV(70-35*zoom);
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post e) throws IOException {
        var mc=Minecraft.getInstance();
        if (!launched && mc.screen instanceof TitleScreen && mc.getOverlay()==null) {
            launched=true;
            var settings=new LevelSettings(NAME,GameType.CREATIVE,false,Difficulty.PEACEFUL,true,
                new GameRules(),WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel(NAME,settings,new WorldOptions(514L,false,false),
                r -> r.registryOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).createWorldDimensions(),mc.screen);
            return;
        }
        var server=mc.getSingleplayerServer();
        if (server==null || !NAME.equals(server.getWorldData().getLevelName()) || mc.player==null || mc.level==null) return;
        if (mc.screen instanceof ProfileScreen) mc.setScreen(null);
        if (++ticks==1) mc.options.gamma().set(.68);
        if (ticks==17) server.execute(()->{
            LakeStage.build(server);
            ready=true;
        });
        if (finished) {
            if (video!=null) {
                video.getOutputStream().close();
                try { if (video.waitFor()!=0) throw new IOException("Film failed"); }
                catch (InterruptedException ex) { throw new IOException(ex); }
            }
            if (calls<20 || shot!=NAMES.length+12 || mc.level.getMoonPhase()!=0)
                throw new IllegalStateException("Incomplete lunar study "+calls+" "+shot);
            Files.writeString(mc.gameDirectory.toPath().resolve("study.result"),"ok");
            System.out.println("MOON study OK shots="+shot+" calls="+calls);
            running=false;
            finished=false;
            mc.stop();
        } else if (!running && ready && ticks>120 && mc.screen==null && mc.level.getDayTime()%24000==14700) {
            mc.options.hideGui=true;
            mc.gui.getChat().clearMessages(false);
            running=true;
            frame=-10;
        } else if (ticks>2700) throw new IllegalStateException("Study timed out");
    }

    @SubscribeEvent public static void prepare(RenderFrameEvent.Pre e) {
        if (!running || finished) return;
        var mc=Minecraft.getInstance();
        int sequence=frame<LENGTH ? 0 : 1+(frame-LENGTH)/9;
        seconds=sequence==0 ? Math.max(0,frame)/(float)FPS : 14+4*((frame-LENGTH)/3%3);
        open=ease((seconds-6)/3.7f);
        zoom=ease((seconds-3)/3)-ease((seconds-22)/3);
        java.util.Arrays.fill(CHANNELS,0f);
        for (int k=0;k<3;k++) CHANNELS[ORDERS[sequence][k]]=ease((seconds-11-4*k)/2.2f);
        float altitude=(float)-Math.toDegrees(Math.asin(Math.cos(mc.level.getTimeOfDay(0)*Math.TAU)));
        mc.player.yRotO=-90;
        mc.player.setYRot(-90);
        mc.player.xRotO=-altitude+8*(1-zoom);
        mc.player.setXRot(mc.player.xRotO);
    }

    @SubscribeEvent public static void capture(RenderFrameEvent.Post e) throws IOException {
        if (!running || finished) return;
        var mc=Minecraft.getInstance();
        var target=mc.getMainRenderTarget();
        boolean extra=frame>=LENGTH && (frame-LENGTH)%3==2;
        if ((shot<STILLS.length && frame==STILLS[shot]) || extra) {
            int index=shot-STILLS.length;
            String name=extra ? "serie-"+(2+index/3)+"-"+(1+index%3) : NAMES[shot];
            long lit=0;
            for (float value:CHANNELS) if (value>0) lit++;
            int expected=extra ? 1+index%3 : Math.clamp(shot-3,0,3);
            if (lit!=expected || frame>=0 && calls==0) throw new AssertionError(name);
            try (var image=Screenshot.takeScreenshot(target)) {
                var dir=mc.gameDirectory.toPath().resolve("screenshots");
                Files.createDirectories(dir);
                image.writeToFile(dir.resolve(name+".png"));
            }
            System.out.println("MOON "+name+" "+target.width+"x"+target.height+" lights="+lit+" scale="+scale());
            shot++;
        }
        if (ENCODER!=null && frame>=0 && frame<LENGTH) record(mc);
        if (frame<0 || frame>=LENGTH || ENCODER!=null) frame++;
        else frame=shot<STILLS.length ? STILLS[shot] : LENGTH;
        if (frame>=LENGTH+36) finished=true;
    }

    private static byte[] pixels;
    private static java.nio.ByteBuffer buffer;
    private static void record(Minecraft mc) throws IOException {
        var target=mc.getMainRenderTarget();
        if (video==null) {
            var dir=mc.gameDirectory.toPath().toAbsolutePath();
            video=new ProcessBuilder(ENCODER,"-nostdin","-v","error","-y","-f","rawvideo","-pixel_format","rgba",
                "-video_size",target.width+"x"+target.height,"-framerate",Integer.toString(FPS),"-i","pipe:0",
                "-vf","vflip,crop=trunc(ih*9/32)*2:ih,scale=720:1280:flags=lanczos,setsar=1","-an",
                "-c:v","libx264","-threads","4","-preset","veryfast","-crf","14","-pix_fmt","yuv420p",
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
