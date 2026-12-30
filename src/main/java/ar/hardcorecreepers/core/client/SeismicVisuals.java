package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.Seismic;
import java.util.ArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class SeismicVisuals {
    private static int cm=1600,hits,flash;
    private static final ArrayList<SeismicWave> waves=new ArrayList<>();

    static void reset() {
        waves.clear();
        cm=1600;
        hits=flash=0;
    }
    static void progress(int distance,int count,boolean ready) {
        cm=distance;
        hits=count;
        if (ready) flash=12;
    }

    @SubscribeEvent public static void tooltip(ItemTooltipEvent e) {
        var p=Minecraft.getInstance().player;
        if (p==null || Seismic.rank(p,e.getItemStack())==0) return;
        e.getToolTip().add(Component.translatable("hc5core.seismic.hint").withStyle(ChatFormatting.GRAY));
        e.getToolTip().add(cm>=1600 ? Component.translatable("hc5core.seismic.ready").withStyle(ChatFormatting.AQUA)
            : Component.translatable("hc5core.seismic.charge",cm/100,hits).withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    @SubscribeEvent public static void bar(RenderGuiLayerEvent.Post e) {
        if (!e.getName().equals(VanillaGuiLayers.HOTBAR)) return;
        var mc=Minecraft.getInstance();
        var p=mc.player;
        if (p==null || mc.options.hideGui || p.isSpectator() || Seismic.rank(p,p.getItemBySlot(EquipmentSlot.FEET))==0) return;
        var g=e.getGuiGraphics();
        int x=g.guiWidth()/2+(p.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT ? 118 : -140);
        int y=g.guiHeight()-20;
        g.fill(x-2,y-2,x+24,y+19,flash>0?0xffedffff:0xbb08091c);
        g.renderFakeItem(p.getItemBySlot(EquipmentSlot.FEET),x+3,y-2);
        g.fill(x,y+13,x+22,y+15,0xff31324b);
        g.fill(x,y+13,x+22*cm/1600,y+15,0xff75eaff);
        for (int i=0;i<3;i++) g.fill(x+i*8,y+16,x+i*8+6,y+18,cm>=1600 || i<hits?0xffce97ff:0xff31324b);
    }

    static void shock(Vec3 pos,int value) {
        var mc=Minecraft.getInstance();
        if (value==0) {
            var p=mc.player;
            if (p!=null && mc.options.particles().get()!=net.minecraft.client.ParticleStatus.MINIMAL)
                mc.level.addParticle(ParticleTypes.SMALL_GUST,p.getX(),p.getY()+.1,p.getZ(),0,0,0);
            return;
        }
        if (mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(pos)>64*64) return;
        if (waves.size()>=8) waves.removeFirst();
        waves.add(new SeismicWave(mc.level,pos,value/100.0));
    }

    static void tick(ClientLevel level) {
        if (flash>0) flash--;
        waves.removeIf(w->w.finished(level));
    }

    @SubscribeEvent public static void render(net.neoforged.neoforge.client.event.RenderLevelStageEvent e) {
        if (!waves.isEmpty()) SeismicWave.render(e,waves);
    }
}
