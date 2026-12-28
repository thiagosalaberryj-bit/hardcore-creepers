package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.client.StormSky;
import ar.hardcorecreepers.core.client.CloudWalkCheck;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;

/** Matched legacy and volumetric shots in a disposable world. With -PfilmEncoder,
 * condense each phase to five seconds and let the normal client update wind and color. */
final class CloudStudy {
    private static double lastWind;
    private static void film(Minecraft mc,MinecraftServer s,int t) throws Exception {
        if(t<80) return;
        int index=t-80;
        var events=BlastPreferences.EVENTS;
        if(index>0) {
            int frame=index-1;
            boolean depth=frame>=500;
            int f=depth ? frame-500 : frame;
            String style=depth ? "volumen" : "original";
            var wind=StormSky.class.getDeclaredField("windTime");
            wind.setAccessible(true);
            double now=wind.getDouble(null);
            if(f>0 && now<=lastWind) throw new AssertionError("Wind stalled at "+frame);
            lastWind=now;
            EventFilm.captureFrame(mc,f,style+".mkv");
            if(f<500 && f%100==70) {
                var intensity=StormSky.class.getDeclaredField("intensity");
                intensity.setAccessible(true);
                if(Math.abs(intensity.getFloat(null)-(1+f/100)*.2)>.01) throw new AssertionError("Phase "+f);
                SandLab.capture(mc,"fase"+(1+f/100)+"-"+style);
            }
            if(f==384) SandLab.capture(mc,"descarga-"+style);
            if(f==545 || f==595) SandLab.capture(mc,f==545?"cenit-dia":"cenit-noche");
            if(f==(depth?599:499) && EventFilm.finishRecording()!=0) throw new AssertionError("Video encoder");
        }
        if(index==1100) {
            System.out.println("CLOUD PASS wind, color and 1100 frames");
            mc.stop();
            return;
        }
        int i=index>=500 ? index-500 : index;
        if(i==0) {
            events.stillSky.set(false);
            events.stormCloudDepth.set(index>=500);
            set("windTime",31.);
            set("intensity",.2f);
            set("opacity",1f);
        }
        if(i==550) s.execute(()->s.overworld().setDayTime(18000));
        int stage=Math.min(5,i/100+1);
        set("phase",stage);
        set("ttl",40);
        set("seed",1215);
        set("boltAge",i<500 && i%100>=80 ? i%100-80 : 20);
        set("flashOrigin",mc.player.position());
        mc.player.setYRot(0);
        mc.player.setXRot(i<500?-29:-29-60*Math.min((i-500)/35f,1));
    }
    private static void set(String key,Object value) {
        try {
            var f=StormSky.class.getDeclaredField(key);
            f.setAccessible(true);
            f.set(null,value);
        } catch(ReflectiveOperationException e) { throw new AssertionError(e); }
    }

    static void tick(Minecraft mc,MinecraftServer s,int t) {
        mc.options.hideGui=true;
        if(t==15) s.execute(()->{
            var l=s.overworld();
            for(String cmd:new String[]{"hc5_profile hardcore","gamerule doDaylightCycle false",
                "gamerule doWeatherCycle false","gamerule doMobSpawning false","weather clear","time set 6000"})
                s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(),cmd);
            l.players().getFirst().connection.teleport(StormLab.X+.5,l.getMinBuildHeight()+4,.5,0,-22);
            StormLab.build(l);
        });
        if(t<40) return;
        if(Boolean.getBoolean("hc5core.cloudWalk")) {
            if (!EventFilm.enabled()) {
                CloudWalkCheck.cycle(mc,s,t-40,StormLab.X);
                return;
            }
            try { walk(mc,t); }
            catch(Exception e) { throw new AssertionError(e); }
            return;
        }
        if(EventFilm.enabled()) {
            try { film(mc,s,t); }
            catch(Exception e) { throw new AssertionError(e); }
            return;
        }
        var events=BlastPreferences.EVENTS;
        if(t==40) events.stillSky.set(true);
        if(t==195) s.execute(()->s.overworld().setDayTime(18000));
        if(t==260) {
            events.stillSky.set(false);
            events.stormCloudDepth.set(true);
            mc.stop();
            return;
        }
        int stage=t<120?2:t<160?4:5;
        boolean depth=t%40>=20;
        if(events.stormCloudDepth.get()!=depth) events.stormCloudDepth.set(depth);
        set("phase",stage);
        set("intensity",stage*.2f);
        set("opacity",1f);
        set("windTime",31.0);
        set("ttl",40);
        set("seed",1215);
        set("boltAge",stage==4?5:60);
        set("flashOrigin",mc.player.position());
        mc.player.setYRot(0);
        mc.player.setXRot(t>=160?-88:t>=120?-30:-20);
        if(t>=80 && t<240 && t%20==14) {
            var label=switch(t/40) {case 2->"frente";case 3->"rayos";case 4->"sol";default->"luna";};
            SandLab.capture(mc,label+(depth?"-volumen":"-original"));
        }
    }

    private static void walk(Minecraft mc,int t) throws Exception {
        if(t==40) {
            mc.options.bobView().set(true);
            BlastPreferences.EVENTS.stillSky.set(false);
            BlastPreferences.EVENTS.stormCloudDepth.set(true);
            set("opacity",1f);
            set("intensity",.6f);
            set("windTime",31.);
        }
        set("phase",3);
        set("ttl",40);
        mc.player.setYRot(0);
        mc.player.setXRot(-27);
        if(t==94) mc.options.keyUp.setDown(true);
        if(t==148) mc.options.keySprint.setDown(true);
        if(t==204) {
            mc.options.keyUp.setDown(false);
            mc.options.keySprint.setDown(false);
        }
        if(t>=220) mc.player.setYRot(Math.min(36,t-220));
        if(t>=80 && t<260 && EventFilm.enabled()) EventFilm.captureFrame(mc,t-80,"pasos.mkv");
        if(t==260) {
            if(EventFilm.enabled() && EventFilm.finishRecording()!=0) throw new AssertionError("Video encoder");
            mc.options.bobView().set(false);
        }
        if(t==280) {
            mc.options.bobView().set(true);
            CloudWalkCheck.verify();
            mc.stop();
        }
    }
}
