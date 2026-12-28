package ar.hardcorecreepers.core;

import com.mojang.blaze3d.systems.RenderSystem;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;
import static ar.hardcorecreepers.core.WorldEvent.*;
import static ar.hardcorecreepers.core.SandLab.*;

/** Optional guided playthrough in the disposable event lab. Record the game framebuffer
 * and, if an OpenAL wave output is configured, log sample offsets for synchronization. */
@EventBusSubscriber(modid="hc5core", value=Dist.CLIENT)
public final class EventFilm {
    private static final String encoder=System.getProperty("hc5core.filmEncoder");
    private static volatile int frame=-1;
    private static volatile Path work;
    private static Process movie;
    private static OutputStream stream;
    private static ByteBuffer pixels;
    private static byte[] bytes;
    private static Husk target;
    private static BlockPos trunk;

    static boolean enabled() { return encoder!=null; }

    @SubscribeEvent public static void sound(PlaySoundSourceEvent e) {
        if (!enabled() || HorizonFilm.enabled() || Boolean.getBoolean("hc5core.cloudStudy") || frame<0 || work==null) return;
        var sound=e.getSound();
        if (sound.getSound()==null) return;
        var id=sound.getSound().getPath();
        if (id.getPath().startsWith("sounds/music")) return;
        String file=id.toString().replace(':','_').replace('/','_');
        try {
            var dest=work.resolve(file);
            if (!Files.exists(dest)) {
                try (var data=Minecraft.getInstance().getResourceManager().open(id)) { Files.copy(data,dest); }
            }
            System.out.println("FILM sound "+frame+" "+file+" "+sound.getPitch()+" "+sound.getVolume());
        } catch (Exception ex) { System.out.println("FILM audio "+ex); }
    }

    private static void captureFrame(Minecraft mc,int t) throws Exception {
        captureFrame(mc,t,storm ? "storm.mkv" : depths ? "depths.mkv" : visit ? "visitors.mkv" : "regional.mkv");
    }

    static void captureFrame(Minecraft mc,int t,String file) throws Exception {
        var image=mc.getMainRenderTarget();
        if (t==0) {
            work=mc.gameDirectory.toPath().resolve("footage").toAbsolutePath();
            Files.createDirectories(work);
            movie=new ProcessBuilder(encoder,"-hide_banner","-loglevel","warning","-y","-f","rawvideo",
                "-pixel_format","rgba","-video_size",image.width+"x"+image.height,"-framerate","20","-i","pipe:0",
                "-vf","vflip","-c:v","libx264","-threads","4","-preset","ultrafast","-crf","14","-pix_fmt","yuv420p",
                work.resolve(file).toString()).redirectError(work.resolve("encoder.log").toFile()).start();
            stream=movie.getOutputStream();
            bytes=new byte[image.width*image.height*4];
            pixels=BufferUtils.createByteBuffer(bytes.length);
            System.out.println("FILM viewport "+image.width+"x"+image.height);
        }
        if (image.width*image.height*4!=bytes.length || !movie.isAlive()) throw new IllegalStateException("Recording interrupted");
        RenderSystem.bindTexture(image.getColorTextureId());
        GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH,0);
        GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixels.clear());
        pixels.get(bytes);
        stream.write(bytes);
        frame=t;
        if ((storm || depths) && t%10==0) {
            var wave=work.resolve(storm?"storm.wav":"depths.wav");
            System.out.println("CAVE sync "+t+" "+(Files.exists(wave)?Files.size(wave):0));
        }
        if (t%100==0) System.out.println("FILM frame "+t);
    }

    static int finishRecording() throws Exception {
        stream.close();
        return movie.waitFor();
    }

    private static void look(Minecraft mc,float yaw,float pitch) {
        mc.player.setYRot(yaw);
        mc.player.setXRot(pitch);
    }

    private static float ease(int t,int start,int end) {
        float f=Math.clamp((float)(t-start)/(end-start),0,1);
        return f*f*(3-2*f);
    }

    private static final boolean visit=Boolean.getBoolean("hc5core.visitorsFirst");
    private static final boolean depths=Boolean.getBoolean("hc5core.depthsFirst");
    private static final boolean storm=Boolean.getBoolean("hc5core.stormFirst");

    static void frame(Minecraft mc,MinecraftServer s,int index) {
        int t=index;
        if (t==1424 || t==1457) System.out.println("FILM stride "+t+" ground="+mc.player.onGround()+" sprint="+mc.player.isSprinting());
        try {
            if (t==(storm ? 1640 : depths ? 1410 : visit ? 1020 : 1498)) {
                System.out.println("FILM exit "+finishRecording());
                mc.stop();
                return;
            }
            captureFrame(mc,index);
        } catch (Exception e) {
            e.printStackTrace();
            if (movie!=null) movie.destroy();
            mc.stop();
            return;
        }
        var o=mc.options;
        mc.getToasts().clear();
        if(storm){ stormFrame(mc,s,t); return; }
        if (depths) {
            depthsFrame(mc,s,t);
            return;
        }
        if (visit) {
            visitFrame(mc,s,t);
            return;
        }
        o.hideGui=t<330 || t>529;
        if (t<529) mc.gui.getChat().clearMessages(false);
        if (t>=40 && t<=145) {
            float f=ease(t,42,100), g=ease(t,96,145);
            look(mc,-17+25*f-8*g,-5-26*f+23*g);
        }
        if (t>=195 && t<270) look(mc,-77*ease(t,222,244),-8+12*ease(t,195,208)+20*ease(t,222,244));
        if (t>=1240 && t<=1260) look(mc,0,-25+29*ease(t,1240,1260));
        switch(t) {
            case 234 -> o.keyUp.setDown(true);
            case 262 -> o.keyUp.setDown(false);
            case 343 -> press(mc,"hc5core.book.events");
            case 365,370,375 -> { if (mc.screen!=null) mc.screen.keyPressed(GLFW.GLFW_KEY_RIGHT,0,0); }
            case 430 -> press(mc,"hc5core.book.event.gear");
            case 446 -> press(mc,"hc5core.book.event.gratis");
            case 458,486,511 -> press(mc,"hc5core.book.event.confirm");
            case 476,501 -> press(mc,"hc5core.book.event.upgrade",Component.translatable("enchantment.level."+(t==476?2:3)));
            case 530 -> {
                mc.setScreen(null);
                mc.player.getInventory().selected=1;
            }
            case 565 -> {
                if (target!=null && mc.level.getEntity(target.getId())!=null) {
                    mc.gameMode.attack(mc.player,mc.level.getEntity(target.getId()));
                    mc.player.swing(InteractionHand.MAIN_HAND);
                }
            }
            case 568 -> o.keyDown.setDown(true);
            case 615 -> o.keyDown.setDown(false);
            case 710 -> mc.player.getInventory().selected=7;
            case 822 -> look(mc,0,-6);
            case 890 -> look(mc,0,0);
            case 955,1392 -> o.setCameraType(CameraType.THIRD_PERSON_BACK);
            case 965,1016,1081 -> o.keyJump.setDown(true);
            case 967,983,1018,1023,1083,1088 -> o.keyJump.setDown(false);
            case 971,1022,1087 -> o.keyJump.setDown(true);
            case 1005,1070,1399 -> o.keyUp.setDown(true);
            case 1024,1089,1480 -> { o.keyUp.setDown(false); o.keySprint.setDown(false); }
            case 1071,1436 -> o.keySprint.setDown(true);
            case 1135 -> o.setCameraType(CameraType.FIRST_PERSON);
            case 1210 -> look(mc,0,-25);
            case 1288 -> look(mc,0,0);
        }
        if (t>=575 && t<=655) look(mc,0,15+8*ease(t,575,610));
        s.execute(()->scene(s,t));
    }

    private static Creeper guest;

    private static void stormFrame(Minecraft mc,MinecraftServer s,int t) {
        var o=mc.options;
        o.hideGui=t<925 || t>=1188 && t<1290 || t>=1450;
        mc.gui.getChat().clearMessages(false);
        if(t<220) look(mc,-38+69*ease(t,8,184)-31*ease(t,184,220),
            -7-36*ease(t,28,119)+12*ease(t,145,200));
        else if(t<330) look(mc,0,-31+62*ease(t,220,266)-24*ease(t,288,310));
        else if(t<525) look(mc,14*ease(t,347,405),7-14*ease(t,333,355)+12*ease(t,391,459));
        else if(t<665) look(mc,14-14*ease(t,525,570)+10*ease(t,590,635),5+5*ease(t,550,621));
        else if(t<920) look(mc,10-10*ease(t,665,705),10-44*ease(t,665,715)+64*ease(t,720,765)
            -41*ease(t,773,815)-15*ease(t,835,882));
        else if(t>=1188 && t<1440) look(mc,0,1);
        else if(t>=1520) look(mc,0,1);
        else if(t>=1440) look(mc,-18+36*ease(t,1441,1515),8);
        switch(t){
            case 275,444,777 -> o.keyDown.setDown(true);
            case 301,466,809 -> o.keyDown.setDown(false);
            case 944 -> press(mc,"hc5core.book.events");
            case 955,959,963,967,971,975 -> { if(mc.screen!=null) mc.screen.keyPressed(GLFW.GLFW_KEY_RIGHT,0,0); }
            case 1010 -> press(mc,"hc5core.book.event.core");
            case 1030 -> Bestiary.eventAction(STORM,-1,0,0);
            case 1045 -> press(mc,"hc5core.book.event.gear");
            case 1070 -> press(mc,"hc5core.book.event.gratis");
            case 1083,1125,1164 -> press(mc,"hc5core.book.event.confirm");
            case 1112,1150 -> press(mc,"hc5core.book.event.upgrade",
                Component.translatable("enchantment.level."+(t==1112?2:3)));
            case 1188 -> { mc.setScreen(null);mc.player.getInventory().selected=2; }
            case 1211,1310 -> o.keyUse.setDown(true);
            case 1245,1344 -> o.keyUse.setDown(false);
            case 1390 -> mc.player.getInventory().selected=0;
            case 1522 -> mc.player.getInventory().selected=6;
        }
        s.execute(()->stormScene(s,t));
    }

    private static final java.util.List<Husk> testGroup=new java.util.ArrayList<>();
    private static void stormScene(MinecraftServer s,int t){
        var w=s.overworld();
        var state=WorldEvents.get(s);
        var p=w.players().getFirst();
        var inv=p.getInventory();
        int y=w.getMinBuildHeight()+4;
        var h=state.natural.player(p.getUUID());
        p.resetLastActionTime();
        if(t%40==0) System.out.println("TEMPEST "+t+" phase="+state.natural.stormPhase()+" left="+state.natural.remaining()+" pos="+p.position());
        switch(t){
            case 8 -> start(s,40,-2);
            case 338,669 -> p.connection.teleport(.5,y,.5,0,0);
            case 361 -> {
                guest=fixed(s,"tempestad",-1,2,false);
                guest.setTarget(null);
            }
            case 493 -> {
                System.out.println("TEMPEST charged="+EternalStorm.overloaded(guest)+" range="+guest.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE));
                var other=fixed(s,"tempestad",3,3,false);
                other.setTarget(null);
            }
            case 508 -> guest.ignite();
            case 661 -> EventLab.cleanup(s);
            case 926 -> {
                System.out.println("TEMPEST win="+h.getInt("learned_storm"));
                Bestiary.BOOK.get().use(w,p,InteractionHand.MAIN_HAND);
            }
            case 1182 -> {
                System.out.println("TEMPEST equipment="+inv.getItem(2).getEnchantments()+" xp="+p.experienceLevel
                    +" lapis="+inv.countItem(net.minecraft.world.item.Items.LAPIS_LAZULI)+" core="+h.getInt("coreEdition"));
            }
            case 1190,1285,1521 -> {
                EventLab.cleanup(s);
                if(t==1521){
                    var site=new BlockPos(0,y+1,2);
                    System.out.println("TEMPEST blocked replacement="+!StormCore.claim(p,h,1,STORM));
                    w.destroyBlock(site,true);
                    System.out.println("TEMPEST core pickup="+!h.contains("coreSite"));
                }
                testGroup.clear();
                p.connection.teleport(.5,y,.5,0,1);
                for(int i=0;i<(t==1285?1:5);i++) {
                    var mob=new Husk(EntityType.HUSK,w);
                    mob.setNoAi(true);
                    mob.moveTo(.5+new double[]{0,-1.7,-3.6,1.7,3.6}[i],y,10+new int[]{0,1,0,1,0}[i],180,0);
                    w.addFreshEntity(mob);
                    testGroup.add(mob);
                }
            }
            case 1262,1362,1562,1586,1627 -> System.out.println("TEMPEST hits="+testGroup.stream().map(Husk::getHealth).toList()+" mastery="+(EventGoal.CHAIN.day(h)>0)+" cooldown="+h.getLong("chainAt"));
            case 1540,1568,1602 -> {
                var cross=inv.getItem(6);
                if(t==1540) power(p,STORM,EquipmentSlot.MAINHAND);
                cross.set(net.minecraft.core.component.DataComponents.CHARGED_PROJECTILES,
                    net.minecraft.world.item.component.ChargedProjectiles.of(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW)));
                ((net.minecraft.world.item.CrossbowItem)cross.getItem()).performShooting(w,p,InteractionHand.MAIN_HAND,cross,3.15f,0,null);
            }
            case 1401 -> {
                EventLab.cleanup(s);
                for(var stray:w.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,p.getBoundingBox().inflate(20))) stray.discard();
                var site=new BlockPos(0,y,2);
                w.setBlock(site,Blocks.POLISHED_DEEPSLATE.defaultBlockState(),3);
                p.connection.teleport(.5,y,.5,0,8);
                for(int i=0;i<inv.getContainerSize();i++) if(inv.getItem(i).is(StormCore.CORE.get().asItem())){
                    var item=inv.getItem(i);
                    var old=inv.getItem(0);
                    inv.setItem(0,item);
                    inv.setItem(i,old);
                    var hit=new net.minecraft.world.phys.BlockHitResult(site.getCenter().add(0,.5,0),net.minecraft.core.Direction.UP,site,false);
                    item.useOn(new net.minecraft.world.item.context.UseOnContext(p,InteractionHand.MAIN_HAND,hit));
                    break;
                }
                System.out.println("TEMPEST relic="+h.getString("coreSite"));
            }
        }
    }

    private static void depthsFrame(Minecraft mc,MinecraftServer server,int t) {
        var o=mc.options;
        o.hideGui=t<133 || t>=240 && t<547 || t>=809;
        mc.gui.getChat().clearMessages(false);
        if (t<128) look(mc,-37+65*ease(t,12,120),-15+22*ease(t,15,114));
        if (t>=128 && t<234) look(mc,28+62*ease(t,128,152),7-4*ease(t,128,156));
        if (t>=234 && t<298) look(mc,90-88*ease(t,234,281),3+2*ease(t,234,281));
        if (t>=298 && t<500) look(mc,2-14*ease(t,301,353)+23*ease(t,367,412),5+6*ease(t,330,378));
        if (t>=500 && t<540) look(mc,11-15*ease(t,500,540),11-13*ease(t,500,540));
        if (t>=813 && t<=938) look(mc,0,8+5*ease(t,817,909));
        if (t>=939 && t<=1104) look(mc,180*ease(t,939,1000),13+9*ease(t,958,1016));
        if (t>=1105 && t<1170) look(mc,180,22-6*ease(t,1105,1167));
        if (t>=1212) look(mc,-10+21*ease(t,1246,1340),6);
        switch(t) {
            case 131 -> mc.player.getInventory().selected=8;
            case 155 -> o.keyAttack.setDown(true);
            case 228 -> o.keyAttack.setDown(false);
            case 241 -> mc.player.getInventory().selected=0;
            case 570 -> press(mc,"hc5core.book.events");
            case 583,587,591,595,599 -> { if (mc.screen!=null) mc.screen.keyPressed(GLFW.GLFW_KEY_RIGHT,0,0); }
            case 655 -> press(mc,"hc5core.book.event.painting",1);
            case 694 -> press(mc,"hc5core.book.event.gear");
            case 727 -> press(mc,"hc5core.book.event.gratis");
            case 753 -> press(mc,"hc5core.book.event.confirm");
            case 799 -> { mc.setScreen(null); mc.player.getInventory().selected=8; }
            case 823,1004,1143 -> threadKey(mc,true);
            case 825,1006,1172 -> threadKey(mc,false);
            case 868,1051 -> o.keyUp.setDown(true);
            case 928,1113 -> o.keyUp.setDown(false);
            case 1200 -> mc.setScreen(null);
        }
        server.execute(()->depthsScene(server,t));
    }

    private static void threadKey(Minecraft mc,boolean down) {
        for (var key:mc.options.keyMappings) if (key.getName().equals("key.hc5core.thread")) key.setDown(down);
    }

    private static Creeper flash;
    private static void depthsScene(MinecraftServer s,int t) {
        var l=s.overworld();
        int y=l.getMinBuildHeight()+4;
        var p=s.getPlayerList().getPlayers().getFirst();
        p.resetLastActionTime();
        switch(t) {
            case 6 -> {
                start(s,25,-1);
                p.getInventory().setItem(8,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE));
                for(int x=-6;x<=-3;x++) for(int z=-1;z<=1;z++) for(int h=0;h<=3;h++)
                    l.setBlock(new BlockPos(Cavern.X+x,y+h,z),
                        (h==1 && z==0 && x==-3 ? Blocks.DEEPSLATE_IRON_ORE : Blocks.DEEPSLATE).defaultBlockState(),2);
                for(int[] a:new int[][]{{-3,2},{3,8},{-4,16},{9,4},{-7,12},{-12,14},{5,17},{-6,-3}})
                    l.setBlock(new BlockPos(Cavern.X+a[0],y,a[1]),(a[0]==3 || a[0]==-6 ? Blocks.TORCH : Blocks.SOUL_TORCH).defaultBlockState(),2);
            }
            case 266 -> guest=fixed(s,"fantasma",-1,7,false);
            case 298 -> flash=fixed(s,"flashbang",2,13,false);
            case 341 -> { if (flash!=null) flash.setNoAi(false); }
            case 393 -> { if (guest!=null) guest.setNoAi(false); }
            case 427 -> EventLab.cleanup(s);
            case 551 -> Bestiary.BOOK.get().use(l,p,InteractionHand.MAIN_HAND);
            case 811 -> {
                p.connection.teleport(Cavern.X+.5,y,.5,0,8);
                System.out.println("CAVE rewarded "+p.getInventory().countItem(net.minecraft.world.item.Items.PAINTING));
            }
            case 1208 -> {
                p.connection.teleport(Cavern.X+.5,y,.5,0,6);
                fixed(s,"demoledor",3,8,false);
                fixed(s,"fantasma",-2,5,false);
                fixed(s,"normal",0,9,false);
                System.out.println("CAVE thread level "+SoulThread.rank(p)+" event="+WorldEvents.get(s).natural.current());
            }
            case 1220 -> flash=fixed(s,"flashbang",1,3,false);
            case 1268 -> { if (flash!=null) flash.ignite(); }
            case 1395 -> EventLab.cleanup(s);
        }
    }

    private static void visitFrame(Minecraft mc,MinecraftServer s,int t) {
        mc.options.hideGui=t<570;
        mc.gui.getChat().clearMessages(false);
        if (t<40) look(mc,-22+22*ease(t,4,39),-6);
        if (t>=40 && t<=240) look(mc,0,-6+9*ease(t,108,143)+10*ease(t,181,209));
        if (t>=248 && t<=405) look(mc,-90*ease(t,248,288),13-10*ease(t,248,288)+10*ease(t,342,370));
        if (t>=435 && t<=536) look(mc,174+13*ease(t,435,536),-10+8*ease(t,442,526));
        switch(t) {
            case 583 -> press(mc,"hc5core.book.events");
            case 596,602,608,614 -> { if (mc.screen!=null) mc.screen.keyPressed(GLFW.GLFW_KEY_RIGHT,0,0); }
            case 642 -> press(mc,"hc5core.book.event.gear");
            case 660 -> press(mc,"hc5core.book.event.gratis");
            case 673,701,728 -> press(mc,"hc5core.book.event.confirm");
            case 690,716 -> press(mc,"hc5core.book.event.upgrade",Component.translatable("enchantment.level."+(t==690?2:3)));
            case 749 -> {
                mc.setScreen(null);
                mc.player.getInventory().selected=1;
                look(mc,0,10);
            }
            case 847,876,952 -> {
                if (target!=null && mc.level.getEntity(target.getId())!=null) {
                    mc.gameMode.attack(mc.player,mc.level.getEntity(target.getId()));
                    mc.player.swing(InteractionHand.MAIN_HAND);
                }
            }
        }
        s.execute(()->visitScene(s,t));
    }

    private static void visitScene(MinecraftServer s,int t) {
        var l=s.overworld();
        var p=s.getPlayerList().getPlayers().getFirst();
        p.resetLastActionTime();
        var data=WorldEvents.get(s).natural.player(p.getUUID());
        int y=l.getMinBuildHeight()+4;
        if (guest!=null && t%10==0 && t<415)
            System.out.println("VISIT ghost "+t+" "+guest.position()+" alive="+guest.isAlive()+" phase="+
                guest.goalSelector.getAvailableGoals().stream().anyMatch(g->g.getGoal() instanceof Visitors && g.isRunning())+
                " safe="+guest.getPersistentData().contains("hc5core:visitor_safe"));
        switch (t) {
            case 12 -> {
                start(s,25,-1);
                command(s,"gamerule mobGriefing true");
            }
            case 125,290 -> guest=EventLab.example(s,"fantasma",t==125?0:9,0,t==125?9:0);
            case 242,410 -> {
                EventLab.cleanup(s);
                command(s,"effect clear @a minecraft:darkness");
                command(s,"effect clear @a minecraft:blindness");
                p.connection.teleport(Refuge.X+.5,y,.5,t==242?0:-90,13);
            }
            case 425 -> p.connection.teleport(Refuge.X+.5,y,18.5,174,-10);
            case 552 -> {
                System.out.println("VISIT learned "+data.getInt("learned_visitors")+" window="+l.getBlockState(new BlockPos(Refuge.X,y+1,5))
                    +" door="+l.getBlockState(new BlockPos(Refuge.X+5,y,0)));
                p.connection.teleport(Refuge.X+.5,y,.5,0,0);
            }
            case 573 -> Bestiary.BOOK.get().use(l,p,InteractionHand.MAIN_HAND);
            case 760 -> {
                command(s,"effect clear @a minecraft:resistance");
                command(s,"effect clear @a minecraft:regeneration");
                System.out.println("VISIT armor "+p.getItemBySlot(EquipmentSlot.CHEST).getEnchantments());
            }
            case 792 -> p.hurt(p.damageSources().magic(),6);
            case 823,861,920 -> {
                target=new Husk(EntityType.HUSK,l);
                target.setNoAi(true);
                target.setHealth(1);
                target.moveTo(Refuge.X+.5,y,2.7,180,0);
                l.addFreshEntity(target);
            }
            case 777,805,855,887,970,987,1007 -> System.out.println("VISIT veil "+t+" hp="+data.getFloat("veilHealth")+" life="+p.getHealth());
            case 980,995 -> {
                var inv=p.getInventory();
                var stack=inv.getItem(38);
                inv.setItem(38,inv.getItem(29));
                inv.setItem(29,stack);
            }
        }
    }

    private static void start(MinecraftServer s,int duration,int elapsed) {
        EventLab.begin(s);
        var ep=WorldEvents.get(s).data.getCompound("episode");
        ep.putInt("duration",duration);
        ep.putInt("elapsed",elapsed);
        command(s,"effect give @a minecraft:resistance infinite 4 true");
    }

    static void power(ServerPlayer p,WorldEvent event,EquipmentSlot slot) {
        var ench=p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(
            ResourceKey.create(Registries.ENCHANTMENT,ResourceLocation.parse("hc5core:"+event.power())));
        p.getItemBySlot(slot).enchant(ench,3);
    }

    private static Creeper fixed(MinecraftServer s,String id,int x,int z,boolean ignite) {
        var mob=EventLab.example(s,id,x,0,z);
        if (mob!=null) {
            mob.setNoAi(true);
            if (ignite) mob.ignite();
        }
        return mob;
    }

    private static void scene(MinecraftServer s,int t) {
        var p=s.getPlayerList().getPlayers().getFirst();
        var l=s.overworld();
        int y=l.getMinBuildHeight()+4;
        p.resetLastActionTime();
        switch(t) {
            case 30 -> start(s,13,-1);
            case 145 -> {
                command(s,"effect clear @a minecraft:resistance");
                command(s,"effect give @a minecraft:resistance infinite 3 true");
                fixed(s,"corruptor",0,7,true);
                EventLab.example(s,"cazador",2,0,21);
            }
            case 207 -> {
                command(s,"effect give @a minecraft:resistance infinite 4 true");
                for (var mob:l.getEntitiesOfClass(Creeper.class,p.getBoundingBox().inflate(30))) mob.discard();
            }
            case 304 -> {
                EventLab.cleanup(s);
                p.connection.teleport(MistMarsh.X+.5,y,.5,0,0);
                System.out.println("FILM learned "+WorldEvents.get(s).natural.player(p.getUUID()).getInt("learned_mist"));
            }
            case 331 -> Bestiary.BOOK.get().use(l,p,InteractionHand.MAIN_HAND);
            case 540 -> {
                p.connection.teleport(MistMarsh.X+.5,y,.5,0,15);
                System.out.println("FILM sword "+p.getMainHandItem().getEnchantments());
                for(int i=0;i<2;i++) {
                    var m=new Husk(EntityType.HUSK,l);
                    m.moveTo(MistMarsh.X+.5,y,3.0+i*1.65,180,0);
                    m.setNoAi(true);
                    l.addFreshEntity(m);
                    if (i==0) target=m;
                }
            }
            case 570 -> {
                System.out.println("FILM trail "+(p.getPersistentData().getLong("hc5core:trailReady")-l.getGameTime()));
                for(var m:l.getEntitiesOfClass(Husk.class,p.getBoundingBox().inflate(20))) { m.setNoAi(false); m.setTarget(p); }
            }
            case 710 -> EventLab.enter(s,SAND);
            case 740 -> start(s,10,-1);
            case 823 -> EventLab.example(s,"kamikaze",0,0,13);
            case 880 -> fixed(s,"demoledor",-2,9,true);
            case 950 -> {
                EventLab.cleanup(s);
                p.connection.teleport(.5,y,.5,0,22);
                power(p,SAND,EquipmentSlot.FEET);
            }
            case 1135 -> EventLab.enter(s,FOREST);
            case 1160 -> start(s,10,-1);
            case 1220 -> EventLab.example(s,"emboscador",0,5,7);
            case 1280 -> {
                EventLab.cleanup(s);
                p.connection.teleport(ForestGrove.X+.5,y,.5,0,0);
                EventLab.example(s,"acechador",0,0,17);
            }
            case 1290 -> {
                trunk=new BlockPos(ForestGrove.X,y,9);
                for(int h=0;h<3;h++) l.setBlock(trunk.above(h),Blocks.OAK_LOG.defaultBlockState(),2);
            }
            case 1380 -> {
                for(int h=0;h<3;h++) l.removeBlock(trunk.above(h),false);
                EventLab.cleanup(s);
                p.connection.teleport(ForestGrove.X+.5,y,-2.5,180,18);
                power(p,FOREST,EquipmentSlot.LEGS);
            }
        }
    }
}
