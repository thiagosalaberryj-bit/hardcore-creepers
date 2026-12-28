package ar.hardcorecreepers.core;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;
import static ar.hardcorecreepers.core.WorldEvent.*;
import static ar.hardcorecreepers.core.SurvivalSites.Destination.*;

/** Only registered in a development survival world. */
final class SurvivalMenu extends Screen {
    private static final KeyMapping START = key("Iniciar o repetir",GLFW.GLFW_KEY_K);
    private static final KeyMapping MENU = key("Elegir evento",GLFW.GLFW_KEY_J);
    private static final KeyMapping OPTIONS = key("Imagen y sonido de eventos",GLFW.GLFW_KEY_O);
    private static final boolean CHECK = Boolean.getBoolean("hc5core.selectorCheck");
    private static final boolean PICKER = Boolean.getBoolean("hc5core.eventSurvival");
    private static final boolean SAND_FIRST = PICKER && Boolean.getBoolean("hc5core.sandFirst");
    private static final boolean COLLAPSE_FIRST=PICKER && Boolean.getBoolean("hc5core.collapseFirst");
    private static final List<WorldEvent> events=COLLAPSE_FIRST ? List.of(STORM,HORIZON,COLLAPSE) : List.of(WorldEvent.values());
    private static boolean showPicker=PICKER;
    private static volatile WorldEvent selected = COLLAPSE_FIRST ? COLLAPSE : SAND_FIRST ? SAND
        : PICKER || !Boolean.getBoolean("hc5core.horizonSurvival") ? STORM : HORIZON;
    private static volatile boolean waiting = Boolean.getBoolean("hc5core.horizonSurvival");
    private static BlockPos origin;
    private static final java.util.Map<WorldEvent,List<SurvivalSites.Destination>> choices=java.util.Map.of(
        SAND,List.of(DESERT,SAVANNA,BADLANDS), FOREST,List.of(WOODS,TAIGA,CHERRY,WINDSWEPT), MIST,List.of(SWAMP,JUNGLE,MANGROVE));
    private static final java.util.Map<WorldEvent,SurvivalSites.Destination> destinations=new java.util.concurrent.ConcurrentHashMap<>();
    static { choices.forEach((event,list)->destinations.put(event,list.getFirst())); }
    private static boolean manual;
    private static final boolean SCORE=Boolean.getBoolean("hc5core.scoreCheck");
    private static final WorldEvent[] checks=SCORE ? new WorldEvent[]{FOREST,FOREST,SAND,MIST,VISITORS,DEPTHS} : Boolean.getBoolean("hc5core.regionalCheck")
        ? new WorldEvent[]{MIST,DEPTHS} : new WorldEvent[]{SAND,SAND,SAND,FOREST,FOREST,FOREST,FOREST,MIST,MIST,MIST,VISITORS,DEPTHS,
        STORM,HORIZON,COLLAPSE};
    private static volatile int testStep;
    private static int nextCheck;
    private static int leaving;

    private static KeyMapping key(String name,int code) { return new KeyMapping(name,code,"Hardcore Creepers"); }
    static void keys(RegisterKeyMappingsEvent e) { e.register(START); e.register(MENU); e.register(OPTIONS); }
    static boolean staging() { return waiting; }
    static void started() { waiting=false; }
    static void help(ServerPlayer p) {
        origin=p.blockPosition();
        p.sendSystemMessage(Component.literal("§eJ §fElegir y viajar  ·  §eK §fIniciar ").append(label(selected))
            .append("  ·  §eO §fAjustes"));
    }

    static void tick(Minecraft mc,MinecraftServer server,int ticks) {
        if (CHECK) {
            if (ticks==94) mc.setScreen(new SurvivalMenu());
            if (ticks==102) SandLab.capture(mc,"selector-supervivencia");
            if (ticks==108) mc.setScreen(null);
            if (ticks>=120 && ticks%10==0) server.execute(()->verify(server));
            if (testStep>checks.length) {
                if (!SCORE) mc.stop();
                else verifyMusicExit(mc,server);
            }
            return;
        }
        if ((MENU.consumeClick() || showPicker && ticks>=95) && mc.screen==null && mc.getOverlay()==null) {
            showPicker=false;
            mc.setScreen(new SurvivalMenu());
        }
        if (OPTIONS.consumeClick() && mc.screen==null) EventOptionsLab.open(mc);
        if (START.consumeClick() && mc.screen==null) server.execute(()->{
            if (WorldEvents.get(server).natural.current()!=null) return;
            if (manual || PICKER) start(server,selected);
            else if (selected==HORIZON) HorizonSurvival.start(server);
            else StormSurvival.start(server);
        });
    }

    private static void verifyMusicExit(Minecraft mc,MinecraftServer server) {
        if (++leaving==1) {
            server.execute(()->SandLab.command(server,"execute as @a in minecraft:the_nether run tp @s 0 130 0"));
        } else if (mc.level.dimension()==net.minecraft.world.level.Level.NETHER) {
            try {
                var field=ar.hardcorecreepers.core.client.EventMusic.class.getDeclaredField("current");
                field.setAccessible(true);
                if (field.get(null)!=null) throw new AssertionError("Regional music retained the Overworld");
            } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
            System.out.println("SCORE EXIT OK");
            mc.stop();
        } else if (leaving>400) throw new AssertionError("Dimension change timed out");
    }

    private static void start(MinecraftServer server,WorldEvent event) {
        var p=server.getPlayerList().getPlayers().getFirst();
        var level=server.overworld();
        if (!p.isAlive() || p.serverLevel()!=level || !p.gameMode.getGameModeForPlayer().isSurvival()) return;
        if (origin==null) origin=p.blockPosition();
        var anchor=SurvivalSites.find(level,event,origin,destinations.get(event));
        var site=event==VISITORS && anchor!=null ? SurvivalSites.beside(level,anchor) : anchor;
        if (site==null) {
            p.sendSystemMessage(Component.literal("§cNo encontré un destino seguro. Conservás tu ubicación y el evento actual."));
            return;
        }
        var state=WorldEvents.get(server);
        if (state.natural.current()!=null) {
            WorldEvents.send(server,state.natural.cancel(),false);
            state.stopLocal(server);
        }
        selected=event;
        manual=true;
        p.stopRiding();
        p.connection.teleport(site.getX()+.5,site.getY(),site.getZ()+.5,0,event==HORIZON || event==COLLAPSE ? -24 : event==STORM ? -12 : 0);
        p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        p.fallDistance=0;
        p.setRespawnPosition(Level.OVERWORLD,site,0,true,false);
        p.resetLastActionTime();
        long day=switch(event) {
            case COLLAPSE -> 49;
            default -> 26;
        };
        long time=day*WorldDays.LENGTH+(event.nightOnly()?12000:0);
        level.setDayTime(time);
        SandLab.command(server,"gamerule doDaylightCycle true");
        // Keep the clock at the right unlock tier without adding wins to the bestiary.
        int calendar=Math.max((int)day+1,Progression.day(server.getScoreboard()));
        Core.write(server.getScoreboard(),"#calendar_day",calendar);
        Core.write(server.getScoreboard(),"#progress_ticks",Math.max(Core.read(server.getScoreboard(),"#progress_ticks",0),(calendar-1)*WorldDays.LENGTH));
        var host=new EventCalendar.Visitor(p.getUUID(),site.getX(),site.getY(),site.getZ(),event,anchor.getX(),anchor.getY(),anchor.getZ());
        var window=new EventCalendar.Window(calendar,time,true,EnumSet.of(event));
        var notice=state.natural.begin(event,host,window,List.of(host));
        state.data.getCompound("episode").putBoolean("manualEncounter",true);
        WorldEvents.send(server,notice,false);
        started();
        state.setDirty();
        System.out.println("SELECTOR "+event+" "+site+" "+level.getBiome(site).unwrapKey()+" duration="+state.natural.remaining());
    }

    private static void verify(MinecraftServer server) {
        var state=WorldEvents.get(server);
        var events=checks;
        if (testStep>events.length) return;
        if (server.getTickCount()<nextCheck) {
            if (SCORE && testStep==1) testRiver(server,nextCheck-server.getTickCount());
            return;
        }
        if (testStep>0) {
            var last=events[testStep-1];
            if (state.natural.current()!=last || !state.natural.participating(server.overworld().players().getFirst().getUUID()))
                throw new AssertionError("Did not enter "+last);
            var player=server.overworld().players().getFirst();
            if (!last.global()) {
                var nearby=server.overworld().getEntitiesOfClass(net.minecraft.world.entity.monster.Creeper.class,
                    player.getBoundingBox().inflate(50),c->c.getPersistentData().contains("hc5core:"+last.id()));
                System.out.println("REGIONAL "+last+" count="+nearby.size()+" dy="+nearby.stream().map(c->c.getBlockY()-player.getBlockY()).toList());
            }
            System.out.println("SELECTOR OK "+last);
        }
        if (testStep<events.length) {
            SandLab.command(server,"effect give @a resistance 60 4 true");
            var event=events[testStep];
            if (choices.containsKey(event)) {
                int first=testStep;
                while(first>0 && events[first-1]==event) first--;
                destinations.put(event,SCORE && event==FOREST ? (testStep==0 ? CHERRY : WINDSWEPT)
                    : Boolean.getBoolean("hc5core.regionalCheck") ? JUNGLE : choices.get(event).get(testStep-first));
            }
            start(server,event);
            if (state.natural.current()!=events[testStep]) throw new AssertionError("No site for "+events[testStep]);
            var episode=state.data.getCompound("episode");
            episode.putInt("elapsed",-3);
            episode.putInt("warning",3);
            if (events[testStep]==STORM) episode.putInt("duration",15);
            nextCheck=server.getTickCount()+(SCORE ? (testStep==0 ? 245 : 105) : events[testStep]==STORM ? 340 : event.global() ? 90 : Boolean.getBoolean("hc5core.regionalCheck") ? 245 : 145);
        }
        testStep++;
    }

    // Test only. Change the biome around the player in this disposable world, keeping the same episode.
    private static int crossing;
    private static void testRiver(MinecraftServer server,int left) {
        if (left>155 || crossing>=3 || left>155-45*crossing) return;
        var p=server.overworld().players().getFirst();
        var pos=p.blockPosition();
        String biome=List.of("river","frozen_river","cherry_grove").get(crossing++);
        SandLab.command(server,"execute at @p run fillbiome ~-8 ~-8 ~-8 ~8 ~8 ~8 minecraft:"+biome);
        if (!server.overworld().getBiome(pos).unwrapKey().orElseThrow().location().getPath().equals(biome)
            || WorldEvents.localAt(server.overworld(),pos)!=FOREST
            || WorldEvents.get(server).data.getCompound("episode").getInt("empty")!=0)
            throw new AssertionError("Lost the encounter at "+biome);
        System.out.println("RIVER OK "+biome);
    }

    private static Component label(WorldEvent e) { return Component.translatable("hc5core.events."+e.id()); }
    private static String region(WorldEvent e) {
        return switch (e) {
            case SAND, FOREST, MIST -> destinations.get(e).label;
            case VISITORS -> "Aldea de noche";
            case DEPTHS -> "Cueva";
            case STORM -> "Amanecer";
            case HORIZON -> "Atardecer";
            case COLLAPSE -> "Noche · 10 min";
        };
    }

    SurvivalMenu() { super(Component.literal("Fenómenos · Supervivencia")); }
    private int top() { return height/2-events.size()*19/2-5; }
    private int row(WorldEvent event) { return top()+events.indexOf(event)*19; }
    @Override protected void init() {
        System.out.println("Survival selector ready events="+events+" selected="+selected);
        for (var event:events) {
            if (choices.containsKey(event)) {
                var list=choices.get(event);
                addRenderableWidget(Button.builder(Component.literal(region(event)+"  ›"),button->{
                    var next=list.get((list.indexOf(destinations.get(event))+1)%list.size());
                    destinations.put(event,next);
                    button.setMessage(Component.literal(next.label+"  ›"));
                }).bounds(width/2+40,row(event),99,18).build());
            }
            addRenderableWidget(Button.builder(label(event),button->{
                var server=minecraft.getSingleplayerServer();
                minecraft.setScreen(null);
                if (server!=null) server.execute(()->start(server,event));
            }).bounds(width/2-141,row(event),177,18).build());
        }
    }
    @Override public void render(GuiGraphics g,int x,int y,float delta) {
        super.render(g,x,y,delta);
        int cx=width/2;
        g.drawCenteredString(font,title,cx,top()-30,0xffffca67);
        g.drawCenteredString(font,COLLAPSE_FIRST && waiting ? "Elegí un evento para practicar sin premios." :
            "Elegir cancela el evento actual y te lleva al siguiente.",cx,top()-15,0xffffffff);
        for (var e:events) {
            int row=row(e)+5;
            if (e==selected) g.drawString(font,"▶",cx-153,row,0xffffca67);
            if (!choices.containsKey(e)) g.drawString(font,region(e),cx+43,row,e==COLLAPSE?0xffffca67:0xffa9e4ff);
        }
        g.drawCenteredString(font,COLLAPSE_FIRST ? "J Eventos     K Repetir     O Ajustes     Esc Volver" :
            "› Cambiar bioma     K Repetir     O Ajustes     Esc Volver",cx,top()+events.size()*19+25,0xffeeeeee);
    }
}
