package ar.hardcorecreepers.core;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.AreaEffectCloud;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Compare actual terrain fog with server-side gas exposure at a fixed point in the marsh. */
@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class GasCheck {
    private static float far;
    private static AreaEffectCloud cloud;
    private static CameraType original;

    @SubscribeEvent public static void terrain(RenderLevelStageEvent e) {
        if (Boolean.getBoolean("hc5core.gasCheck") && e.getStage()==RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS)
            far=RenderSystem.getShaderFogEnd();
    }

    static void tick(Minecraft mc,MinecraftServer s,int t) {
        if (t==0) {
            original=mc.options.getCameraType();
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            s.execute(()->{
                EventLab.begin(s);
                var ep=WorldEvents.get(s).data.getCompound("episode");
                ep.putInt("elapsed",-1);
                ep.putInt("duration",180);
                SandLab.command(s,"attribute @p minecraft:generic.max_health base set 200");
                s.overworld().players().getFirst().setHealth(200);
            });
        }
        if (t==45) s.execute(()->{
            var l=s.overworld();
            cloud=new AreaEffectCloud(l,MistMarsh.X+.5,l.getMinBuildHeight()+4,2.5);
            l.addFreshEntity(cloud);
            s.getCommands().performPrefixedCommand(cloud.createCommandSourceStack().withPermission(2).withSuppressedOutput(),
                "function hc4:cloud/convert with storage hc4:variant_profiles abilities.corruptor");
            cloud.setDuration(320);
        });
        if (t==145 || t==175) s.execute(()->s.overworld().players().getFirst().connection.teleport(
            MistMarsh.X+.5,s.overworld().getMinBuildHeight()+4,t==145 ? 54.5 : .5,0,0));
        if (t==199) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        if (t==218) mc.options.setCameraType(CameraType.FIRST_PERSON);
        if (t==240) s.execute(()->cloud.discard());
        // Same fuse leak, first three blocks away and then directly under the player.
        if (t==275 || t==320) s.execute(()->{
            var level=s.overworld();
            var p=level.players().getFirst();
            var source=new net.minecraft.world.entity.monster.Creeper(net.minecraft.world.entity.EntityType.CREEPER,level);
            source.setPos(p.position().add(0,0,t==275 ? 3 : 0));
            CorruptorGas.fuse(level,source,1);
        });
        if (t>=65 && t<145) {
            mc.player.setYRot((t-65)/20*90);
            mc.player.setXRot(0);
        }
        if (t==32 || t==80 || t==100 || t==120 || t==140 || t==166 || t==190 || t==212 || t==233 || t==265
                || t==294 || t==339 || t==370) {
            var name="gas-"+t;
            var plane=far;
            var yaw=mc.player.getYRot();
            var hidden=ar.hardcorecreepers.core.client.GasMist.hidesSky(mc.gameRenderer.getMainCamera());
            SandLab.capture(mc,name);
            s.execute(()->{
                var p=s.overworld().players().getFirst();
                boolean inside=CorruptorGas.contains(p);
                System.out.println("GAS "+name+" yaw="+yaw+" inside="+inside+" fogEnd="+plane
                    +" skyHidden="+hidden+" wither="+p.hasEffect(net.minecraft.world.effect.MobEffects.WITHER)+" hp="+p.getHealth());
                boolean expected=t>=80 && t<=233 && t!=166 || t==339;
                if (inside!=expected || hidden!=inside || (inside ? Math.abs(plane-4.8f)>.01f : plane<10))
                    throw new AssertionError("Gas visibility mismatch at "+name);
            });
        }
        if (t==380) { mc.options.setCameraType(original); mc.stop(); }
    }
}
