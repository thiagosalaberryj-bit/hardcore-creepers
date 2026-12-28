package ar.hardcorecreepers.core;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** A single illustrated sprite above a solid, inscribed copper plinth. */
@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class CollapseCoreRenderer implements BlockEntityRenderer<StormCore.Pedestal> {
    private static final RenderType PLAQUE=material("plaque");
    private static final RenderType HORIZON=material("contained_singularity");
    private static final RenderType STORM=material("storm_core");
    private static final RenderType COLLAPSE=material("collapse_core");

    private static RenderType material(String id) {
        return RenderType.entityCutoutNoCull(ResourceLocation.parse("hc5core:textures/relic/"+id+".png"));
    }

    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(StormCore.TYPE.get(),ctx -> new CollapseCoreRenderer());
    }

    @Override public AABB getRenderBoundingBox(StormCore.Pedestal be) {
        return new AABB(be.getBlockPos()).inflate(.25);
    }

    @Override public void render(StormCore.Pedestal be,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay) {
        if (be.getLevel()==null) return;
        var state=be.getBlockState();
        WorldEvent event=state.is(StormCore.CORE.get()) ? WorldEvent.STORM :
            state.is(StormCore.HORIZON.get()) ? WorldEvent.HORIZON : WorldEvent.COLLAPSE;
        float ticks=be.getLevel().getGameTime()%100+partial;
        int frame=(int)(ticks*32/100)&31;
        pose.pushPose();
        pose.translate(.5,0,.5);
        pose.scale(1/32f,1/32f,1/32f);
        pose.mulPose(Axis.YP.rotationDegrees(-be.facing));
        var base=buffers.getBuffer(PLAQUE);
        int glow=event==WorldEvent.HORIZON?0xffdfacff:0xff9bfaff;
        // A recessed enamel plate, a bevelled foot and a pair of copper shoulders.
        solid(pose,base,overlay,14,0,1.1f,8,0xff352a40);
        solid(pose,base,overlay,13.65f,1.1f,1.55f,7.65f,0xffa45335);
        solid(pose,base,overlay,13,1.55f,6.6f,6.4f,0xff4a394e);
        pose.pushPose();
        pose.translate(0,0,6.55f);
        box(pose,base,overlay,11.65f,1.34f,6.54f,.42f,0xffffffff);
        pose.popPose();
        solid(pose,base,overlay,13.55f,6.6f,7.1f,7.3f,0xffffb664);
        solid(pose,base,overlay,12.95f,7.1f,7.7f,6.9f,0xff65393f);
        solid(pose,base,overlay,9,7.7f,8.7f,4.8f,0xff302538);
        solid(pose,base,overlay,6.5f,8.7f,9.4f,3.5f,0xffca683c);
        solid(pose,base,overlay,4.25f,9.4f,10,2.5f,glow);
        for(int side=-1;side<=1;side+=2) {
            pose.pushPose();
            pose.translate(side*12.38f,0,0);
            solid(pose,base,overlay,.59f,1.55f,6.6f,7.16f,0xffc16b40);
            solid(pose,base,overlay,.69f,3.56f,4.65f,7.29f,glow);
            pose.popPose();
        }
        var eye=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        var offset=eye.subtract(be.getBlockPos().getCenter());
        pose.pushPose();
        pose.translate(0,9.72+.24*Math.sin(ticks*Math.PI/25),0);
        // Keep the sprite upright, leaving a slight angle relative to the plinth.
        float bearing=(float)Math.atan2(offset.x,offset.z)+(float)Math.toRadians(be.facing);
        pose.mulPose(Axis.YP.rotation(bearing-.36f*(float)Math.sin(bearing)));
        // The arms curve up around the icon both in front and behind it.
        // Their parallax gives the relic depth without duplicating its pixels.
        for(int side=-1;side<=1;side+=2) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(side<0?180:0));
            for(int z=-1;z<=1;z+=2) {
                pose.pushPose();
                pose.translate(1.5,0,z*1.3);
                pose.mulPose(Axis.YP.rotationDegrees(-z*22));
                pose.mulPose(Axis.ZP.rotationDegrees(24));
                solid(pose,base,overlay,3.25f,-.85f,.7f,.71f,0xffbd5b37);
                pose.translate(2.65,.1,0);
                pose.mulPose(Axis.ZP.rotationDegrees(32));
                solid(pose,base,overlay,2.32f,-.6f,.63f,.66f,0xffef8941);
                pose.translate(2,0,0);
                solid(pose,base,overlay,.65f,-.68f,.68f,.7f,0xffffd478);
                pose.popPose();
            }
            pose.popPose();
        }
        var sink=buffers.getBuffer(event==WorldEvent.STORM ? STORM : event==WorldEvent.HORIZON ? HORIZON : COLLAPSE);
        panel(pose,sink,overlay,13.75f,0,22.34f,0,0,1,(frame+26/32f)/32f,frame/32f,0xffffffff);
        pose.popPose();
        if(be.getBlockPos().distToCenterSqr(eye)<16*16) {
            var name=be.info.getString("name");
            line(pose,buffers,Component.translatable("hc5core.events."+event.id()),name.isBlank()?4.13f:4.93f,0xffffd481);
            if(!name.isBlank())line(pose,buffers,Component.translatable("hc5core.events.plaque",name,
                be.info.getInt("day")),3.29f,0xfffff4d6);
        }
        pose.popPose();
    }

    private static void line(PoseStack p,MultiBufferSource buffers,Component text,float y,int color) {
        var font=Minecraft.getInstance().font;
        int width=font.width(text);
        float scale=Math.min(.172f,18.3f/Math.max(1,width));
        p.pushPose();
        p.translate(0,y,7.04f);
        p.scale(scale,-scale,scale);
        font.drawInBatch(text,-width/2f,-3.5f,color,false,p.last().pose(),buffers,Font.DisplayMode.NORMAL,
            0,LightTexture.FULL_BRIGHT);
        p.popPose();
    }

    private static void solid(PoseStack p,VertexConsumer out,int overlay,float w,float bottom,float top,float d,int color) {
        // Sample a single pale texel of the plaque for unpatterned metal.
        p.pushPose();
        for(int i=0;i<4;i++) {
            panel(p,out,overlay,i%2==0?w:d,bottom,top,i%2==0?d:w,.15f,.15f,.06f,.06f,
                i%2==0?color:shade(color,.68f));
            p.mulPose(Axis.YP.rotationDegrees(90));
        }
        p.mulPose(Axis.XP.rotationDegrees(-90));
        panel(p,out,overlay,w,-d,d,top,.15f,.15f,.06f,.06f,shade(color,1.26f));
        panel(p,out,overlay,w,-d,d,bottom,.15f,.15f,.06f,.06f,shade(color,.48f));
        p.popPose();
    }

    private static int shade(int color,float factor) {
        return 0xff000000 | Math.min(255,(int)((color>>16&255)*factor))<<16 |
            Math.min(255,(int)((color>>8&255)*factor))<<8 | Math.min(255,(int)((color&255)*factor));
    }

    private static void box(PoseStack p,VertexConsumer out,int overlay,float w,float bottom,float top,float d,int color) {
        p.pushPose();
        for(int i=0;i<4;i++) {
            panel(p,out,overlay,i%2==0?w:d,bottom,top,i%2==0?d:w,0,1,1,0,color);
            p.mulPose(Axis.YP.rotationDegrees(90));
        }
        p.mulPose(Axis.XP.rotationDegrees(-90));
        panel(p,out,overlay,w,-d,d,top,0,1,.62f,.33f,color);
        panel(p,out,overlay,w,-d,d,bottom,0,1,.85f,.7f,color);
        p.popPose();
    }

    private static void panel(PoseStack p,VertexConsumer out,int overlay,float width,float bottom,float top,
                              float depth,float u,float U,float v,float V,int color) {
        for(int i=0;i<4;i++) {
            boolean left=i<2,up=i==1||i==2;
            out.addVertex(p.last(),left?-width:width,up?top:bottom,depth).setColor(color)
                .setUv(left?u:U,up?V:v).setOverlay(overlay).setLight(LightTexture.FULL_BRIGHT).setNormal(0,1,0);
        }
    }
}
