package ar.hardcorecreepers.core.client;

import ar.hardcorecreepers.core.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Regional clocks use one line, global phases two. Keep the action bar free for escape prompts. */
@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class PhaseClock {
    private static ClientLevel world;
    private static WorldEvent event;
    private static Component name,timer;
    private static long updated;
    private static int seconds;

    @SubscribeEvent public static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload e) {
        EventTitle.unload(e.getLevel());
        if(e.getLevel()==world) clear(event);
    }

    public static void clear(WorldEvent owner) {
        if(event==owner) { world=null; event=null; }
    }

    private static Component text(String key,Object... args) {
        return Component.translatable("hc5core.events."+key,args);
    }

    private static boolean update(WorldEvent owner,int left) {
        var level=Minecraft.getInstance().level;
        if(level==null || left<1) { clear(owner); return false; }
        world=level;
        event=owner;
        updated=level.getGameTime();
        seconds=left;
        return true;
    }

    private static Component countdown(String key,int left) {
        return text(key,left/60,(left%60<10?"0":"")+left%60);
    }

    static Component regionalTime(WorldEvent owner,int left) {
        return countdown(owner.id()+"Clock",left);
    }

    static void regional(WorldEvent owner,int left) {
        if(!update(owner,left)) return;
        name=null;
        timer=regionalTime(owner,left);
    }

    static void show(WorldEvent owner,int phase,int count,Component title,int left,int pulse) {
        if(!update(owner,left)) return;
        name=phase==0 ? title : text("phaseTitle",phase,count,title);
        String key=phase==0?"dangerIn":phase==count?"stormEnd":"stormNext";
        var line=countdown(key,left).copy();
        if(pulse>=0) line.append("   ·   ").append(pulse==0?text("pulseNow"):text("pulseIn",pulse));
        timer=line;
    }

    public static void collapse(int elapsed,int warning,int left) {
        if(elapsed<0) {
            show(WorldEvent.COLLAPSE,0,4,text("collapseOmen"),-elapsed,-1);
            return;
        }
        // Align the four combat labels with the score, even on a shortened night.
        int duration=elapsed+left;
        int stage=1, end=duration;
        for(int next=2;next<=4;next++) {
            int boundary=CollapseSky.phaseStart(next,duration,warning);
            if(elapsed<boundary) { end=boundary; break; }
            stage++;
        }
        show(WorldEvent.COLLAPSE,stage,4,text("collapsePhase"+stage),end-elapsed,
            left>=30 && left%30<=5 ? left%30 : -1);
    }

    @SubscribeEvent public static void draw(RenderGuiEvent.Post e) {
        var mc=Minecraft.getInstance();
        if(mc.player==null || !mc.player.isAlive() || mc.options.hideGui) return;
        var g=e.getGuiGraphics();
        EventTitle.draw(mc,g,e.getPartialTick().getGameTimeDeltaPartialTick(false));
        if(world==null || mc.level!=world || !BlastPreferences.EVENTS.timers.get()
            || world.getGameTime()-updated>=40) return;
        int x=g.guiWidth()/2;
        int w=Math.max(name==null?0:mc.font.width(name),mc.font.width(timer))/2+7;
        var chat=mc.gui.getChat();
        int y;
        if(name==null) {
            int height=(int)Math.ceil(chat.getHeight()*chat.getScale());
            y=EventTitle.regionalTimerY(g.guiHeight(),x-w,chat.getWidth(),height);
            if(y<36) x=w+4; // Leave the top right free for advancement toasts.
            g.fill(x-w,y-4,x+w,y+11,0x9009111d);
        } else {
            y=EventTitle.clockY(g.guiHeight(),x-w,chat.getWidth());
            g.fill(x-w,y-4,x+w,y+23,0x9009111d);
            g.drawCenteredString(mc.font,name,x,y,0xffa7efff);
            y+=12;
        }
        g.drawCenteredString(mc.font,timer,x,y,seconds<=10?0xffffcc63:0xffffffff);
    }
}
