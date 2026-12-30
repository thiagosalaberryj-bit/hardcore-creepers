package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.SpectralVeil;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui.HeartType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class VeilHearts {
    private static int capacity, start;
    private static float points, previous;
    private record Heart(TextureAtlasSprite source,ResourceLocation texture) {}
    private static final Map<ResourceLocation,Heart> tinted=new HashMap<>();

    // Reuse the equipped resource pack's normal hearts, including half and hardcore variants.
    private static ResourceLocation sprite(Minecraft mc,boolean hardcore,boolean half) {
        var id=HeartType.NORMAL.getSprite(hardcore,half,false);
        var source=mc.getGuiSprites().getSprite(id);
        var cached=tinted.get(id);
        if (cached!=null && cached.source()==source) return cached.texture();
        var texture=ResourceLocation.fromNamespaceAndPath("hc5core","veil/"+id.getPath());
        var pixels=source.contents().getOriginalImage().mappedCopy(VeilHearts::cyan);
        mc.getTextureManager().register(texture,new DynamicTexture(pixels));
        tinted.put(id,new Heart(source,texture));
        return texture;
    }

    private static int cyan(int abgr) {
        int red=FastColor.ABGR32.red(abgr);
        int light=Math.min(FastColor.ABGR32.green(abgr),FastColor.ABGR32.blue(abgr));
        if (red<=light) return abgr;
        int shade=red-light;
        return FastColor.ABGR32.color(FastColor.ABGR32.alpha(abgr),
            light+shade*93/100,light+shade*81/100,light+shade*13/100);
    }

    static void receive(int rank,float hp) {
        previous=points;
        points=hp;
        capacity=SpectralVeil.hearts(rank);
        start=Minecraft.getInstance().player.tickCount;
    }

    @SubscribeEvent public static void clear(ClientPlayerNetworkEvent.LoggingOut e) { capacity=0; points=0; }

    @SubscribeEvent public static void render(RenderGuiLayerEvent.Post e) {
        if (capacity==0 || !e.getName().equals(VanillaGuiLayers.PLAYER_HEALTH)) return;
        var mc=Minecraft.getInstance();
        if (mc.options.hideGui || mc.player==null || mc.gameMode==null || !mc.gameMode.canHurtPlayer()
            || mc.getCameraEntity()!=mc.player) return;
        GuiGraphics g=e.getGuiGraphics();
        int age=mc.player.tickCount-start;
        int y=g.guiHeight()-mc.gui.leftHeight;
        mc.gui.leftHeight+=10;
        boolean hardcore=mc.level.getLevelData().isHardcore();
        for (int i=capacity-1;i>=0;i--) {
            int fill=Mth.ceil(Mth.clamp(points-2*i,0,2));
            boolean pulse=age>=0 && age<10 && fill!=Mth.ceil(Mth.clamp(previous-2*i,0,2));
            int x=g.guiWidth()/2-91+i*8;
            int top=y-(pulse ? Math.round(2*Mth.sin(age*.314f)) : 0);
            g.blitSprite(HeartType.CONTAINER.getSprite(hardcore,false,pulse),x,top,9,9);
            if (fill>0) g.blit(sprite(mc,hardcore,fill==1),x,top,0f,0f,9,9,9,9);
        }
    }
}
