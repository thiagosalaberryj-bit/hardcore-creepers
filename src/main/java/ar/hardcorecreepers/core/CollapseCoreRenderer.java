package ar.hardcorecreepers.core;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.minecraft.client.ParticleStatus;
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

/** Miniature event skies on the original stone trophy pedestal. */
@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class CollapseCoreRenderer implements BlockEntityRenderer<StormCore.Pedestal> {
    private static final RenderType WHITE=material("relic/white");
    private static final RenderType HORIZON=material("environment/horizon");
    private static final RenderType COLLAPSE=material("relic/collapse_core");

    private static RenderType material(String id) {
        return RenderType.entityCutoutNoCull(ResourceLocation.parse("hc5core:textures/"+id+".png"));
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
        boolean still=BlastPreferences.EVENTS.stillSky.get();
        float ticks=still ? 0 : be.getLevel().getGameTime()%100+partial;
        boolean soft=still || BlastPreferences.EVENTS.softerFlashes.get();
        var eye=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        var offset=eye.subtract(be.getBlockPos().getCenter());
        pose.pushPose();
        pose.translate(.5,0,.5);
        pose.mulPose(Axis.YP.rotationDegrees(180-be.facing));
        pose.pushPose();
        // Retain the stone steps and gold plate. The longer event titles need
        // slightly more height than the single-word names of creeper variants.
        pose.scale(1.05f,1.125f,1);
        pose.translate(-.5,0,-.5);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(Trophies.pedestal(),pose,buffers,light,overlay, ModelData.EMPTY, null);
        pose.popPose();
        if (offset.lengthSqr()<16*16) {
            inscription(pose,buffers,event,be.info.getString("name"),be.info.getInt("day"),light);
        }
        pose.translate(0,1/16f,0);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.scale(1/32f,1/32f,1/32f);
        float bearing=(float)Math.atan2(offset.x,offset.z)+(float)Math.toRadians(be.facing);
        float lift=.48f*(float)Math.sin(ticks*Math.PI/50);
        var particles=Minecraft.getInstance().options.particles().get();
        if(!still && particles!=ParticleStatus.MINIMAL) {
            int tint=event==WorldEvent.HORIZON ? 0xffce9bff : event==WorldEvent.STORM ? 0xff9cffff : 0xff38d4ff;
            float amount=event==WorldEvent.HORIZON ? BlastPreferences.EVENTS.horizon.particles()
                : event==WorldEvent.COLLAPSE ? BlastPreferences.EVENTS.collapse.particles() : 1;
            int count=Math.round(amount*(particles==ParticleStatus.DECREASED ? 4 : 9));
            var glow=buffers.getBuffer(WHITE);
            for(int i=0;i<count;i++){
                double angle=(ticks/100.+i/(double)count)*Math.TAU;
                float h=(ticks*2+i*37)%100/100;
                float r=5+4*h, size=.53f*(float)Math.sin(h*Math.PI);
                pose.pushPose();
                pose.translate(r*Math.cos(angle),16+12*h,r*Math.sin(angle));
                pose.mulPose(Axis.YP.rotation(bearing));
                panel(pose,glow,overlay,size,-size,size,0,0,1,1,0,i%3==1?0xffffffff:tint);
                pose.popPose();
            }
        }
        if(event==WorldEvent.STORM) {
            storm(pose,buffers.getBuffer(WHITE),ticks,bearing,lift,soft,overlay);
        } else {
            pose.translate(0,24.8+lift,0);
            pose.mulPose(Axis.YP.rotation(bearing-.24f*(float)Math.sin(bearing)));
            int frame=(int)(ticks*1.6f)%160;
            float u=(frame%16)/16f,v=(frame/16)/10f;
            boolean blue=event==WorldEvent.COLLAPSE;
            float r=blue ? 16 : 17;
            panel(pose,buffers.getBuffer(blue?COLLAPSE:HORIZON),overlay,r,-r*2/3,r*2/3,0,
                u,u+1/16f,v+1/10f,v,blue?0xffffffff:0xffe6e5ff);
            if(blue && !soft) {
                float age=ticks%50;
                if(age<11) {
                    var spark=buffers.getBuffer(WHITE);
                    int side=ticks<50 ? 1 : -1;
                    bolt(pose,spark,overlay,side*13,7,side*5,1,age);
                    if(age>2) bolt(pose,spark,overlay,-side*14,-5,-side*4,-2,age-2);
                }
            }
        }
        pose.popPose();
    }

    // Each bank has its own height and depth. The shafts of rain stop at the stone.
    private static void storm(PoseStack p,VertexConsumer out,float ticks,float bearing,float lift,boolean soft,int overlay) {
        float age=ticks%50, shift=(float)Math.sin(ticks*Math.PI/50);
        boolean lit=!soft && age<9;
        p.pushPose();
        p.translate(0,27.7+lift,0);
        cloud(p,out,overlay,0,0,0,20,3,12,lit?0x609be4:0x263559);
        cloud(p,out,overlay,-7+shift,1,-1,10,4,8,lit?0x87b8ff:0x496084);
        cloud(p,out,overlay,7+shift,1.5f,1,11,4,9,lit?0x6fa9f4:0x384e73);
        cloud(p,out,overlay,-1,3.4f,0,12,5,10,lit?0x99d7ff:0x5b7396);
        cloud(p,out,overlay,1-shift,6,0,8,2,6,0x8caac7);
        cloud(p,out,overlay,-3,1,5,9,3,4,lit?0xc9faff:0x3e5373);
        cloud(p,out,overlay,3,0,-5,8,2,4,lit?0x97dbff:0x24385c);
        p.popPose();
        p.mulPose(Axis.YP.rotation(bearing));
        var particles=Minecraft.getInstance().options.particles().get();
        if(particles!=ParticleStatus.MINIMAL) {
            for(int i=0;i<(particles==ParticleStatus.DECREASED?8:17);i++){
                float y=16.2f+((ticks*4+i*37)%100)*.082f;
                p.pushPose();
                p.translate((i*7%17)-8,y,(i*3%11)-5);
                panel(p,out,overlay,.13f,0,1.3f,0,0,1,1,0,i%3==0?0xff8defff:0xff438eed);
                p.popPose();
            }
        }
        if(soft || age<14) {
            int side=ticks<50 ? 1 : -1;
            bolt(p,out,overlay,side*2,27+lift,-side*3,16.2f,soft?6:age);
        }
    }

    private static void cloud(PoseStack p,VertexConsumer out,int overlay,float x,float y,float z,
                              float w,float h,float d,int rgb) {
        p.pushPose();
        p.translate(x,y,z);
        int side=0xff000000|rgb;
        int dark=0xff000000|((rgb&0xfefefe)>>1);
        int top=0xff000000|(((rgb&0xfefefe)>>1)+0x6c7880);
        for(int i=0;i<4;i++){
            float r=(i%2==0?w:d)/2,depth=(i%2==0?d:w)/2;
            panel(p,out,overlay,r,-h/2,h/2,depth,0,1,1,0,i%2==0?side:dark);
            p.mulPose(Axis.YP.rotationDegrees(90));
        }
        p.mulPose(Axis.XP.rotationDegrees(90));
        panel(p,out,overlay,w/2,-d/2,d/2,-h/2,0,1,1,0,top);
        panel(p,out,overlay,w/2,-d/2,d/2,h/2,0,1,1,0,dark);
        p.popPose();
    }

    private static void bolt(PoseStack p,VertexConsumer out,int overlay,float x,float y,float endX,float endY,float age) {
        float dx=endX-x,dy=endY-y;
        float sign=dx>0?1:-1;
        float a=x,b=y;
        for(int i=1;i<=8 && i<=age*3+1;i++){
            float u=i/8f;
            float offset=switch(i){case 1,3,6 -> .95f; case 4 -> -1.6f; case 5 -> -.75f; default -> 0;};
            float c=x+u*dx+sign*offset,d=y+u*dy;
            stroke(p,out,overlay,a,b,c,d,.5f,.12f,0xff2478ff);
            stroke(p,out,overlay,a,b,c,d,.21f,.16f,age<9?0xffffffff:0xff69caff);
            if(i==3)stroke(p,out,overlay,c,d,c-3*sign,d-2,.15f,.13f,0xffa4efff);
            a=c; b=d;
        }
    }

    private static void stroke(PoseStack p,VertexConsumer out,int overlay,float x,float y,
                               float u,float v,float w,float depth,int color) {
        p.pushPose();
        p.translate(x,y,depth);
        p.mulPose(Axis.ZP.rotation((float)Math.atan2(x-u,v-y)));
        panel(p,out,overlay,w,-w/2,(float)Math.hypot(u-x,v-y)+w/2,0,0,1,1,0,color);
        p.popPose();
    }

    private static void inscription(PoseStack p,MultiBufferSource buffers,WorldEvent event,String name,int day,int light) {
        var title=Component.translatable("hc5core.events."+event.id()).getString();
        var font=Minecraft.getInstance().font;
        // Balance the two halves, keeping whole words and the full localized name.
        int split=-1, max=font.width(title);
        if(max>75) for(int i=title.indexOf(' ');i>=0;i=title.indexOf(' ',i+1)) {
            int widest=Math.max(font.width(title.substring(0,i)),font.width(title.substring(i+1)));
            if(widest<max) { max=widest; split=i; }
        }
        String date=Component.translatable("hc5core.events.plaque",day).getString();
        String signature=name+" · "+date;
        boolean separate=font.width(signature)>88;
        int rows=(split<0?1:2)+(name.isBlank()?0:separate?2:1);
        float gap=rows==4?1.45f:rows==3?1.88f:2.46f;
        float y=4.47f+(rows-1)*gap/2;
        // Leave a clear inset inside the four rivets, including on oblique views.
        float size=Math.min(.015f,Math.min(gap/158,.646f/Math.max(1,max)));
        if(split>=0) {
            line(p,buffers,title.substring(0,split),y,size,light);
            title=title.substring(split+1);
            y-=gap;
        }
        line(p,buffers,title,y,size,light);
        if(name.isBlank())return;
        float small=Math.min(.010f,gap/170);
        if(separate) {
            line(p,buffers,name,y-gap,small,light);
            line(p,buffers,date,y-2*gap,small,light);
        } else line(p,buffers,signature,y-gap,small,light);
    }

    private static void line(PoseStack p,MultiBufferSource buffers,String text,float y,float size,int light) {
        var font=Minecraft.getInstance().font;
        int width=font.width(text);
        float scale=Math.min(size,.646f/Math.max(1,width));
        p.pushPose();
        p.translate(0,y/16,-.431);
        p.scale(-scale,-scale,scale);
        font.drawInBatch(text,-width/2f,-3.5f,0xff1b0d04,false,p.last().pose(),buffers,Font.DisplayMode.NORMAL,0,light);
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
