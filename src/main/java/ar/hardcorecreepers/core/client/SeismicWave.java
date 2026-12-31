package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.BlastPreferences;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Client-only ground fractures. Heights, launch times and block samples are fixed at impact. */
final class SeismicWave {
    private record Crack(Vec3 a, Vec3 b, double start, double width) {}
    private record Chip(Vec3 pos, BlockState material, int light, double start, double yaw,
                        float size, double height, double travel, float spin) {}
    private final List<Crack> veins=new ArrayList<>();
    private final List<Chip> chips=new ArrayList<>();
    private final ClientLevel level;
    private final Vec3 origin;
    private final double radius;
    private final Random rng;
    private int age;

    SeismicWave(ClientLevel level,Vec3 origin,double radius) {
        this.level=level;
        this.origin=origin;
        this.radius=radius;
        rng=new Random(BlockPos.containing(origin).asLong()^level.getGameTime());
        int detail=switch(Minecraft.getInstance().options.particles().get()) {
            case MINIMAL -> 0;
            case DECREASED -> 1;
            default -> 2;
        };
        int count=5+detail+(int)radius;
        double offset=rng.nextDouble();
        for (int i=0;i<count;i++) {
            double a=offset+Math.TAU*(i+.68*rng.nextDouble())/count;
            split(origin,a,radius*(.68+.34*rng.nextDouble()),0,false,detail);
        }
        if (detail>0) {
            int rocks=(int)(radius*(detail==1 ? 5 : 10));
            for (int i=0;i<rocks;i++) {
                double a=offset+Math.TAU*(i+rng.nextDouble())/rocks;
                double r=radius*(.19+.7*rng.nextDouble());
                Vec3 at=ground(origin.x+r*Math.cos(a),origin.z+r*Math.sin(a));
                if (at==null) continue;
                var pos=BlockPos.containing(at.add(0,-.06,0));
                var state=level.getBlockState(pos);
                if (!state.isCollisionShapeFullBlock(level,pos) || state.hasBlockEntity()) continue;
                float size=(i%3==0 ? .43f : .15f)+rng.nextFloat()*.24f;
                var light=LevelRenderer.getLightColor(level,pos.above());
                chips.add(new Chip(at,state,light,r/radius*6,a,size,.36+rng.nextDouble()*1.02,
                    .27+rng.nextDouble()*.64,(rng.nextFloat()-.5f)*5));
            }
        }
    }

    private Vec3 ground(double x,double z) {
        var from=new Vec3(x,origin.y+1.05,z);
        if (!level.hasChunkAt(BlockPos.containing(from))) return null;
        var hit=level.clip(new ClipContext(from,from.add(0,-4.45,0),ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,Minecraft.getInstance().player));
        if (hit.getType()==HitResult.Type.MISS || !level.getFluidState(hit.getBlockPos().above()).isEmpty()) return null;
        return hit.getLocation().add(0,.022,0);
    }

    private void split(Vec3 seed,double heading,double length,double delay,boolean branch,int detail) {
        Vec3 prev=ground(seed.x,seed.z);
        int steps=Math.max(2,(int)Math.ceil(length/.39));
        double x=seed.x,z=seed.z;
        for (int i=0;i<steps;i++) {
            double a=heading+(rng.nextDouble()-.5)*1.85;
            x+=length/steps*Math.cos(a);
            z+=length/steps*Math.sin(a);
            Vec3 end=ground(x,z);
            if (end==null || prev==null || Math.abs(end.y-prev.y)>.55) break;
            double t=i/(double)steps;
            double start=delay+6*t*length/radius;
            double width=(branch?.058:.139)*(1-.76*t)*(.67+rng.nextDouble()*.55);
            veins.add(new Crack(prev,end,start,width));
            if (detail>0 && !branch && i>0 && i%4==2)
                split(end,heading+(rng.nextBoolean()?1:-1),length*(1-t)*.48,start+.6,true,detail);
            prev=end;
        }
    }

    boolean finished(ClientLevel world) {
        if (level!=world || ++age>=23) return true;
        for (var chip:chips) {
            if ((int)chip.start!=age-1 || chip.size<.22f) continue;
            var p=chip.pos;
            var dust=Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.POOF,p.x,p.y+.13,p.z,
                .13*Math.cos(chip.yaw),.047,.13*Math.sin(chip.yaw));
            if (dust!=null) {
                dust.setColor(.73f,.64f,.51f);
                dust.scale(1.85f);
                dust.setLifetime(11);
            }
        }
        return false;
    }

    private void rubble(Vec3 eye,float partial) {
        var mc=Minecraft.getInstance();
        var pose=new PoseStack();
        var sink=mc.renderBuffers().bufferSource();
        for (var c:chips) {
            double t=(age+partial-c.start)/12;
            if (t<=0 || t>=1) continue;
            double arc=4*t*(1-t);
            var at=c.pos.subtract(eye);
            double d=c.travel*t;
            pose.pushPose();
            pose.translate(at.x+d*Math.cos(c.yaw),at.y+arc*c.height-.1,at.z+d*Math.sin(c.yaw));
            pose.mulPose(Axis.YP.rotation((float)-c.yaw));
            pose.mulPose(Axis.ZP.rotation((float)t*c.spin));
            float s=c.size*(float)Math.min(1,arc*2.8);
            pose.scale(s,s*.61f,s*.87f);
            pose.translate(-.5,-.5,-.5);
            mc.getBlockRenderer().renderSingleBlock(c.material,pose,sink,c.light,OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
            pose.popPose();
        }
    }

    private void cracks(BufferBuilder b,Vec3 eye,float partial) {
        for (var v:veins) {
            double t=age+partial-v.start;
            if (t<=0) continue;
            var a=v.a.subtract(eye);
            var end=a.lerp(v.b.subtract(eye),Math.min(1,t*1.7));
            double size=v.width*Math.min(1,(23-age-partial)/10);
            strip(b,a,end,size*1.25,0xE91D100D);
            double heat=Math.clamp(1-t/13,0,1)*(BlastPreferences.EVENTS.softerFlashes.get()?.55:1);
            if (heat<=0) continue;
            strip(b,a,end,size*2.2,((int)(60*heat)<<24)|0xff5d0b);
            strip(b,a,end,size*.68,((int)(255*heat)<<24)|0xff660f);
            strip(b,a,end,size*.29,((int)(255*heat)<<24)|0xffef99);
        }
    }

    private static void strip(BufferBuilder b,Vec3 a,Vec3 end,double width,int color) {
        double angle=Math.atan2(end.z-a.z,end.x-a.x);
        float dx=(float)(Math.sin(angle)*width),dz=(float)(Math.cos(angle)*width);
        float x=(float)a.x,y=(float)a.y,z=(float)a.z;
        float u=(float)end.x,h=(float)end.y,v=(float)end.z;
        b.addVertex(x-dx-dz*.3f,y,z+dz-dx*.3f).setColor(color);
        b.addVertex(x+dx-dz*.3f,y,z-dz-dx*.3f).setColor(color);
        b.addVertex(u+dx*.72f+dz*.3f,h,v-dz*.72f+dx*.3f).setColor(color);
        b.addVertex(u-dx*.72f+dz*.3f,h,v+dz*.72f+dx*.3f).setColor(color);
    }

    static void render(RenderLevelStageEvent e,List<SeismicWave> waves) {
        if (e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        var mc=Minecraft.getInstance();
        var eye=e.getCamera().getPosition();
        float partial=e.getPartialTick().getGameTimeDeltaPartialTick(false);
        var previous=RenderSystem.getShader();
        boolean depth=org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_DEPTH_TEST);
        try {
            for (var w:waves) if (w.level==mc.level) w.rubble(eye,partial);
            mc.renderBuffers().bufferSource().endBatch();
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            var b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
            for (var w:waves) if (w.level==mc.level) w.cracks(b,eye,partial);
            var data=b.build();
            if (data!=null) BufferUploader.drawWithShader(data);
        } finally {
            RenderSystem.setShader(()->previous);
            if (!depth) RenderSystem.disableDepthTest();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
        }
    }
}
