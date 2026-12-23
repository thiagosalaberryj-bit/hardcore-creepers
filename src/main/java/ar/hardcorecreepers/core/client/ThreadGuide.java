package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.BlastPreferences;
import ar.hardcorecreepers.core.SoulThread;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.util.Arrays;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid="hc5core", value=Dist.CLIENT)
public final class ThreadGuide {
    private static final KeyMapping KEY=new KeyMapping("key.hc5core.thread",GLFW.GLFW_KEY_H,"key.categories.gameplay");
    private static final Vec3[] marks=new Vec3[SoulThread.LOOKAHEAD];
    private static int held,ttl;
    private static ClientLevel world;

    @SubscribeEvent public static void keys(RegisterKeyMappingsEvent event) { event.register(KEY); }

    static void receive(int index,Vec3 pos) {
        if (index<=0) Arrays.fill(marks,null);
        if (index<0) { ttl=0; world=null; return; }
        if (index>=marks.length) return;
        marks[index]=pos;
        ttl=12;
        world=Minecraft.getInstance().level;
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();
        boolean click=KEY.consumeClick();
        if (mc.player==null || !mc.player.isAlive() || SoulThread.rank(mc.player)==0) {
            held=0;
            if (world!=null) receive(-1,null);
            return;
        }
        if (mc.screen!=null) held=0;
        else if (KEY.isDown()) {
            if (++held==20) menu(null);
        } else {
            if (click || held>0 && held<20) SoulThread.request(SoulThread.TOGGLE);
            held=0;
        }
        if (mc.isPaused() || ttl<=0) return;
        if (--ttl==0 || world!=mc.level) { receive(-1,null); return; }
        for (int i=0;i<marks.length && marks[i]!=null;i++) {
            var at=marks[i];
            int tick=mc.player.tickCount-i*4;
            if (tick%5==0) world.addParticle(ParticleTypes.SOUL_FIRE_FLAME,true,
                at.x,at.y+.065*Math.sin(tick*.13),at.z,0,.009,0);
            if (tick%12==0) world.addParticle(ParticleTypes.GLOW,at.x,at.y+.2,at.z,0,.015,0);
        }
    }

    // Depth-tested light pools. The server light engine and block states are untouched.
    @SubscribeEvent public static void render(RenderLevelStageEvent event) {
        if (event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES || ttl==0 || marks[0]==null
            || world!=Minecraft.getInstance().level || !BlastPreferences.THREAD_LIGHT.get()) return;
        var old=RenderSystem.getShader();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        try {
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            var b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
            for (int i=0;i<marks.length && marks[i]!=null;i++) {
                var pos=marks[i].subtract(event.getCamera().getPosition());
                float x=(float)pos.x, y=(float)(pos.y-.15), z=(float)pos.z;
                int a=(int)(11+4*Math.sin(world.getGameTime()*.13-i*.6));
                for (int layer=1;layer<=5;layer++) {
                    float d=layer*.098f;
                    int tint=(a<<24)|0x40e9fc;
                    b.addVertex(x-d,y,z-d).setColor(tint);
                    b.addVertex(x-d,y,z+d).setColor(tint);
                    b.addVertex(x+d,y,z+d).setColor(tint);
                    b.addVertex(x+d,y,z-d).setColor(tint);
                }
            }
            BufferUploader.drawWithShader(b.buildOrThrow());
        } finally {
            RenderSystem.setShader(()->old);
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }

    static void menu(Screen parent) { Minecraft.getInstance().setScreen(new Controls(parent)); }
    static Component key() { return KEY.getTranslatedKeyMessage(); }

    private static Component label(String key) { return Component.translatable("hc5core.thread."+key); }

    private static final class Controls extends Screen {
        private final Screen parent;
        private int confirm;
        Controls(Screen parent) { super(label("title")); this.parent=parent; }

        private void button(String name,int row,Runnable action) {
            addRenderableWidget(Button.builder(label(name),b->action.run())
                .bounds(width/2-96,height/2-47+row*23,192,20).build());
        }

        @Override protected void init() {
            if (SoulThread.rank(minecraft.player)>0) {
                if (confirm!=0) {
                    button(confirm==SoulThread.NEW?"replace":"forget",1,()->apply(confirm));
                    button("back",2,()->{ confirm=0; rebuildWidgets(); });
                    return;
                }
                button("pause",0,()->apply(SoulThread.PAUSE));
                button("resume",1,()->apply(SoulThread.RESUME));
                button("new",2,()->{ confirm=SoulThread.NEW; rebuildWidgets(); });
                button("erase",3,()->{ confirm=SoulThread.ERASE; rebuildWidgets(); });
            }
            button("back",4,this::onClose);
        }

        private void apply(int id) { SoulThread.request(id); onClose(); }
        @Override public void onClose() { minecraft.setScreen(parent); }
        @Override public void render(GuiGraphics g,int x,int y,float delta) {
            super.render(g,x,y,delta);
            g.drawCenteredString(font,title,width/2,height/2-81,0x88efff);
            if (SoulThread.rank(minecraft.player)==0)
                g.drawCenteredString(font,label("helmet"),width/2,height/2-9,0xffdaaa);
            else if (confirm!=0)
                g.drawCenteredString(font,label("confirm"),width/2,height/2-47,0xffdaaa);
            else g.drawCenteredString(font,Component.translatable("hc5core.thread.key",KEY.getTranslatedKeyMessage()),
                width/2,height/2-66,0xffffff);
        }
    }
}
