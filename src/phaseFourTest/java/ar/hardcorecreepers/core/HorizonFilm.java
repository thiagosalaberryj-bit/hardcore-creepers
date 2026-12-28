package ar.hardcorecreepers.core;

import com.mojang.blaze3d.systems.RenderSystem;
import java.io.OutputStream;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/** Standalone camera for the test client. One continuous, full duration run of the production calendar. */
@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class HorizonFilm {
    private static final String encoder=System.getProperty("hc5core.filmEncoder");
    static boolean enabled() { return encoder!=null && Boolean.getBoolean("hc5core.horizonSurvival"); }
    private static volatile boolean ready;
    private static volatile int age=-1;
    private static volatile long start;
    private static Vec3 base;
    private static volatile Vec3 well,gate;
    private static volatile ArmorStand dolly;
    private static volatile int frame;
    private static int pending=-1;
    private static final int FPS=30;
    private static final boolean DETAILS=Boolean.getBoolean("hc5core.wellShots");
    private static final boolean PULSES=Boolean.getBoolean("hc5core.pulseShots");
    private static final boolean TRIAL=Boolean.getBoolean("hc5core.wellTrial");
    private static final int LENGTH=TRIAL ? 34 : PULSES ? 36 : DETAILS ? 90 : 604;

    private static int offset(double second) {
        if (TRIAL) return 338;
        if (PULSES) return second<17 ? 231 : 321;
        if (!DETAILS) return 0;
        return second<30 ? 330 : second<60 ? 380 : 440;
    }
    private static Process movie;
    private static OutputStream out;
    private static ByteBuffer pixels;
    private static byte[] bytes;

    static void tick(Minecraft mc,MinecraftServer server,int ticks) {
        mc.options.hideGui=true;
        mc.getToasts().clear();
        if (ticks==70) {
            mc.getWindow().setTitle("Horizonte · Grabación automática · No minimizar");
            server.execute(()->{
                SandLab.command(server,"gamerule doMobSpawning false");
                SandLab.command(server,"gamerule mobGriefing false");
                SandLab.command(server,"effect give @a resistance infinite 4 true");
                var level=server.overworld();
                var player=level.players().getFirst();
                var site=groundAt(level,-436,14);
                player.connection.teleport(site.getX()+.5,site.getY(),site.getZ()+.5,0,0);
                base=player.position();
                // A few torches give scale to the landscape and make the returning blocks readable.
                for (int[] offset:new int[][]{{-5,-3},{5,-3},{-7,7},{7,7},{-10,14},{10,14},{-18,-8},{18,-8}}) {
                    var at=ground(level,offset[0],offset[1]);
                    if (level.isEmptyBlock(at) && level.getBlockState(at.below()).isSolid())
                        level.setBlock(at,Blocks.TORCH.defaultBlockState(),3);
                }
                ready=true;
            });
        }
        if (ticks>92 && ready && dolly==null) {
            dolly=new ArmorStand(EntityType.ARMOR_STAND,mc.level);
            dolly.setInvisible(true);
            mc.setCameraEntity(dolly);
        }
    }

    private static BlockPos groundAt(ServerLevel level,int x,int z) {
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,new BlockPos(x,0,z));
    }

    private static BlockPos ground(ServerLevel level,int x,int z) {
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,BlockPos.containing(base).offset(x,0,z));
    }

    private static final List<Creeper> actors=new ArrayList<>();
    private static void actors(ServerLevel level,int[][] places) {
        actors.forEach(Entity::discard);
        actors.clear();
        for (var p:places) {
            var mob=new Creeper(EntityType.CREEPER,level);
            var pos=ground(level,p[0],p[1]);
            if (!level.getFluidState(pos.below()).isEmpty()) continue;
            mob.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,180,0);
            if (!level.addFreshEntity(mob)) continue;
            level.getServer().getCommands().performPrefixedCommand(mob.createCommandSourceStack()
                .withPermission(2).withSuppressedOutput(),"function hc4:variant/singularidad");
            if (PULSES || TRIAL) {
                // Keep AI and vanilla travel running, but stop the subjects walking out of shot.
                mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0);
                mob.setTarget(level.players().getFirst());
            } else mob.setNoAi(true);
            mob.setPersistenceRequired();
            actors.add(mob);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void action(ServerTickEvent.Post e) {
        if (!enabled() || !ready || dolly==null) return;
        var server=e.getServer();
        if (server.overworld().players().isEmpty()) return;
        if (age<0) {
            if (server.getTickCount()%20!=0) return;
            HorizonSurvival.start(server);
            start=System.nanoTime();
            System.out.println("FILM start "+base);
        }
        int t=++age;
        var level=server.overworld();
        var state=WorldEvents.get(server);
        var player=level.players().getFirst();
        // The camera moves independently, so the demo actor would otherwise go AFK at 90 s.
        if (t%100==0) player.resetLastActionTime();
        player.setYRot(0);
        player.setXRot(0);
        if (TRIAL || PULSES && t<17*20) for (var mob:actors) {
            // Isolate the activation threshold from air strafing. Leave vertical travel to the game.
            mob.getNavigation().stop();
            mob.setDeltaMovement(0,mob.getDeltaMovement().y,0);
        }
        if (t%20!=0) return;
        int sec=t/20;
        if (TRIAL || DETAILS || PULSES) {
            if (sec==0 || (PULSES ? sec==17 : sec==30 || sec==60)) {
                int jump=sec+offset(sec);
                var episode=state.data.getCompound("episode");
                var dusk=26L*WorldDays.LENGTH+12000;
                level.setDayTime(dusk+jump*20L);
                episode.putLong("clock",level.getDayTime());
                episode.putInt("elapsed",jump-episode.getInt("warning"));
                well=null;
            }
            sec+=offset(sec);
            if (sec==500) actors(level,new int[][]{{-4,10},{5,9},{-1,15},{8,16},{-8,17}});
        }
        if (TRIAL && sec==338) {
            // Keep passive mobs out of the close-up in this isolated camera world.
            for (var animal:level.getEntitiesOfClass(net.minecraft.world.entity.animal.Animal.class,
                player.getBoundingBox().inflate(18))) {
                var patch=ground(level,18,16);
                animal.teleportTo(patch.getX()+.5,patch.getY(),patch.getZ()+.5);
            }
            actors(level,new int[][]{{8,14},{3,16}});
            SandLab.command(server,"effect clear @a minecraft:resistance");
            SandLab.command(server,"effect clear @a minecraft:regeneration");
        }
        if (PULSES && sec==231) actors(level,new int[][]{{-3,10}});
        if (PULSES && sec==338) {
            actors(level,new int[0][]);
            // Place a few loose items inside the well's reach.
            for (int dx=-2;dx<=2;dx++) {
                var pos=ground(level,dx,6);
                var gem=new ItemEntity(level,pos.getX()+.5,pos.getY()+.2,pos.getZ()+.5,new ItemStack(Items.EMERALD));
                gem.setDeltaMovement(Vec3.ZERO);
                level.addFreshEntity(gem);
            }
        }
        if (PULSES && sec<=247) {
            var items=level.getEntitiesOfClass(ItemEntity.class,player.getBoundingBox().inflate(15));
            int blocks=level.getEntitiesOfClass(RisingBlock.class,player.getBoundingBox().inflate(40)).size();
            var mob=actors.getFirst();
            System.out.println("PULSE "+sec+" player="+player.getY()+" mob="+mob.getY()
                +" item="+(items.isEmpty() ? "-" : items.getFirst().getY())+" rocks="+blocks
                +" trigger="+Core.combat(mob).triggerDistance.get()+" fuse="+mob.getSwellDir()+" distance="+mob.distanceTo(player));
        }
        var wells=state.horizon.activeWells();
        if (!wells.isEmpty() && (!TRIAL || well==null)) well=wells.getFirst();
        if (TRIAL) {
            if (sec==342 && wells.size()>1) gate=wells.get(1);
            if (sec>=364) {
                impactCheck(level,player,state,sec-364);
                return;
            }
            if (sec==350 && well!=null) {
                player.connection.teleport(well.x,well.y-.12,well.z,0,0);
                player.setDeltaMovement(Vec3.ZERO);
            }
            if (sec==359) {
                // The cast only lasts eight ticks. Intervene before the next one-second sample.
                player.connection.teleport(base.x,base.y,base.z,0,0);
                state.horizon.wells.clear();
                actors(level,new int[][]{{8,14},{3,16},{-3,15}});
                state.horizon.wells.open(level,2);
                var caster=actors.stream().filter(state.horizon.wells::channeling).findFirst().orElseThrow();
                caster.hurt(level.damageSources().playerAttack(player),2);
                if (state.horizon.wells.channeling(caster)) throw new AssertionError("Cast survived hit");
                System.out.println("WELL TEST interrupted=true");
            }
            System.out.println("WELL TEST "+sec+" wells="+wells+" hp="+player.getHealth()+" pos="+player.position()
                +" actors="+actors.stream().map(Entity::position).toList());
        }
        if (sec%10==0 || sec%5==1) {
            int rocks=level.getEntitiesOfClass(RisingBlock.class,player.getBoundingBox().inflate(45)).size();
            System.out.println("FILM "+sec+" frame="+frame+" left="+state.natural.remaining()+" phase="+state.natural.horizonPhase()
                +" rocks="+rocks+" wells="+wells+" actors="+actors.size()+" player="+player.position());
        }
        switch(sec) {
            case 55,86,250,335,415,455,545,582 -> {
                for(int i=0;i<6;i++) {
                    var pos=ground(level,-3+i,4+i%2);
                    var item=new ItemEntity(level,pos.getX()+.5,pos.getY()+.2,pos.getZ()+.5,
                        new ItemStack(i%2==0 ? Items.AMETHYST_SHARD : Items.EMERALD));
                    item.setDefaultPickUpDelay();
                    level.addFreshEntity(item);
                }
            }
            case 121,301,487,537 -> actors(level,new int[][]{{-4,10},{5,9},{-1,15},{8,16},{-8,17}});
            case 196 -> actors(level,new int[][]{{-3,8},{3,9}});
            case 323,394,575 -> actors(level,new int[0][]);
            case 362,443 -> actors(level,new int[][]{{-5,9},{3,9},{6,14}});
        }
    }

    // Time, local camera coordinates, yaw and pitch. Negative pitch looks up.
    private static final double[][] SHOTS={
        {0,-.8,2.2,-3,0,-13},{4,0,2.5,-2,0,-28},{13,0,2.9,-1,0,-31},
        {22,0,3,-2,0,-29},{32,3,6,-6,42,-24},{44,6,8,-5,140,-23},
        {49,6,9,-3,175,-18},{58,3,7,-7,360,12},{64,-3,6,-8,351,12},
        {75,-8,7,-9,327,-16},{82,-5,9,-9,347,-25},{89,-5,5,-5,328,12},
        {94,1,4,-5,365,9},{106,1,3,-5,365,-29},{116,1,2,-6,360,-16},
        {119,1,3,-7,360,-8},{123,-1,4,-8,353,1},{130,-5,5,-7,341,7},
        {143,-8,6,2,310,12},{156,2,9,10,185,28},{164,6,12,3,112,48},
        {169,7,11,1,96,42},{181,8,6,-6,36,4},{192,2,3,-7,0,-23},
        {202,-2,2.4,2,-7,3},{208,-2,2.2,3,-8,5},{214,-4.5,2,3,-16,4},
        {220,-5,2.4,4,-23,8},{226,-7,3,1,-31,-8},{239,-3,3,-4,-5,-32},
        {251,3,4,-5,19,9},{255,4,3,-6,20,8},{261,0,5,-7,0,9},
        {270,-5,6,-5,-26,10},{285,-9,8,-1,-64,-29},{298,-1,3,-5,0,-24},
        {302,0,3,-6,0,-8},{310,-6,6,-7,-27,9},{323,-7,10,1,-88,-18},
        {332,-2,6,-5,-6,6},{339,0,4,-3,0,17},{359,0,6,-6,0,14},
        {369,5,6,-6,17,-14},{378,6,9,-6,32,21},{384,3,8,-8,15,20},
        {395,-1,4,-4,0,-31},{407,-4,6,-3,-35,-40},{418,0,8,-4,0,29},
        {425,0,10,-5,0,33},{433,1,14,1,7,60},{439,0,8,-4,0,28},
        {450,-4,5,-6,-15,5},{458,-3,11,-7,-12,34},{466,4,13,-8,14,39},
        {477,7,9,-5,49,-11},{487,2,4,-5,0,-32},{495,0,3,-7,0,-18},
        {500,0,2.2,-6,0,-17},{505,-1,3,-7,-3,-11},{510,0,4,-4,0,13},
        {529,0,6,-5,0,15},{537,-2,4,-7,-5,-24},{541,0,3,-7,0,-11},
        {545,-1,3,-3,-5,7},{553,3,4,-6,12,-22},{559,1,5,-9,1,9},
        {564,-3,6,-8,-16,14},{571,-6,5,-8,-23,-16},{575,-3,5,-8,-10,6},
        {579,0,5,-9,0,5},{584,3,3,-7,10,-15},{587,0,4,-9,0,1},
        {590,0,3,-8,0,-8},{593,0,3,-7,0,-24},{595,0,3,-6,0,-29},
        {600,0,4,-8,0,-6},{605,0,5,-10,0,5}
    };

    // Measure real health loss with the Hardcore kit in the isolated world, after filming.
    private static void impactCheck(ServerLevel level,net.minecraft.server.level.ServerPlayer p,WorldEvents state,int step) {
        if (step==0) {
            state.horizon.wells.clear();
            actors(level,new int[0][]);
            var storm=new Creeper(EntityType.CREEPER,level);
            storm.moveTo(p.getX()+10,p.getY(),p.getZ(),90,0);
            level.addFreshEntity(storm);
            p.server.getCommands().performPrefixedCommand(storm.createCommandSourceStack().withPermission(2)
                .withSuppressedOutput(),"function hc4:variant/tempestad");
            storm.setNoAi(true);
            actors.add(storm);
        }
        p.invulnerableTime=0;
        p.setHealth(p.getMaxHealth());
        float before=p.getHealth();
        float expected;
        if (step==0) {
            GravityWells.crushHit(p);
            expected=6;
        } else {
            var ep=state.data.getCompound("episode");
            ep.putString("type",WorldEvent.STORM.id());
            ep.putInt("duration",500);
            int phase=Math.min(step,5);
            ep.putInt("elapsed",(phase-1)*100);
            if (step==6) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE,12,0));
            if (step==7) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.ABSORPTION,12,0));
            if (step==2 || step==4) Bestiary.stormHit(p,actors.getFirst(),step==4);
            else state.storm.skyHit(p,phase);
            // A second flash in the same tick should not compound the first strike.
            Bestiary.stormHit(p,actors.getFirst(),false);
            expected=switch (step) { case 1,2 -> 4; case 6 -> 4.8f; case 7 -> 2; default -> 6; };
        }
        float loss=before-p.getHealth();
        System.out.println("IMPACT CHECK step="+step+" armor="+p.getArmorValue()+" HP lost="+loss+" expected="+expected);
        if (p.getArmorValue()!=20 || Math.abs(loss-expected)>.01)
            throw new AssertionError("Event impact "+step+" expected "+expected+" lost "+loss);
    }

    private static void view(double s) {
        int k=1;
        while(k<SHOTS.length-1 && SHOTS[k][0]<s) k++;
        var a=SHOTS[k-1]; var b=SHOTS[k];
        double u=Math.clamp((s-a[0])/(b[0]-a[0]),0,1);
        u=u*u*(3-2*u);
        var v=new double[6];
        for(int i=1;i<6;i++) v[i]=a[i]+(b[i]-a[i])*u;
        var eye=base.add(v[1],v[2],v[3]);
        double yaw=v[4],pitch=v[5];
        if (PULSES && s<248) {
            eye=base.add(-2+(s-231)*.22,6.3,-5);
            yaw=-(2-(s-231)*.22)*5;
            pitch=19;
        }
        if (TRIAL) {
            Vec3 target=base.add(0,.45,2);
            eye=base.add(-2,15,-15);
            if (gate!=null && s>=342 && s<347) {
                double zoom=Math.clamp((s-342)/1.8,0,1);
                zoom=zoom*zoom*(3-2*zoom);
                target=target.lerp(gate.add(0,.52,0),zoom);
                eye=eye.lerp(gate.add(-4,4.3,3),zoom);
            }
            if (well!=null && s>=347) {
                double pan=Math.clamp((s-352.5)/2.5,0,1);
                target=well.add(0,.58,pan*2.5);
                eye=well.add(-5-pan*3,3.6+pan*3,-3);
            }
            var delta=target.subtract(eye);
            yaw=Math.toDegrees(Math.atan2(-delta.x,delta.z));
            pitch=Math.toDegrees(Math.atan2(-delta.y,delta.horizontalDistance()));
        } else if (s>=340 && s<358 || s>=510 && s<528) {
            double t=s>=510 ? s-510 : s-340;
            if (well!=null) {
                double w=Math.min(1,Math.min(t,18-t)/2.3);
                w=w*w*(3-2*w);
                var target=well.add(3*Math.sin(t*.27),4+4*Math.sin(t*.17),-7+2*Math.sin(t*.17));
                var d=well.subtract(target);
                eye=eye.lerp(target,w);
                yaw+=w*(Math.toDegrees(Math.atan2(-d.x,d.z))-yaw);
                pitch+=w*(Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance()))-pitch);
            }
        }
        dolly.setPos(eye.x,eye.y-dolly.getEyeHeight(),eye.z);
        dolly.xo=dolly.getX(); dolly.yo=dolly.getY(); dolly.zo=dolly.getZ();
        dolly.setYRot((float)yaw);
        dolly.yRotO=dolly.yHeadRotO=dolly.yHeadRot=(float)yaw;
        dolly.setXRot((float)pitch);
        dolly.xRotO=(float)pitch;
    }

    @SubscribeEvent public static void pre(RenderFrameEvent.Pre e) {
        if (!enabled() || dolly==null || start==0) return;
        var mc=Minecraft.getInstance();
        if (mc.getCameraEntity()!=dolly) mc.setCameraEntity(dolly);
        double seconds=Math.min((System.nanoTime()-start)*1.e-9,age*.05+.085);
        if (TRIAL) mc.options.keyJump.setDown(seconds>=15 && seconds<15.2);
        pending=Math.min(LENGTH*FPS-1,(int)(seconds*FPS));
        view(seconds+offset(seconds));
    }

    @SubscribeEvent public static void post(RenderFrameEvent.Post e) {
        // LocalPlayer only sends movement when it owns the camera during the game tick.
        if (enabled() && dolly!=null && Minecraft.getInstance().getCameraEntity()==dolly)
            Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player);
        if (!enabled() || pending<frame || dolly==null) return;
        var mc=Minecraft.getInstance();
        try {
            var image=mc.getMainRenderTarget();
            if (movie==null) {
                var folder=mc.gameDirectory.toPath().resolve("footage").toAbsolutePath();
                Files.createDirectories(folder);
                movie=new ProcessBuilder(encoder,"-hide_banner","-loglevel","error","-y","-f","rawvideo",
                    "-pixel_format","rgba","-video_size",image.width+"x"+image.height,"-framerate",""+FPS,"-i","pipe:0",
                    "-vf","vflip","-an","-c:v","libx264","-threads","5","-preset","veryfast","-crf","16",
                    "-g","60","-pix_fmt","yuv420p",folder.resolve(TRIAL ? "Paso.mkv" : PULSES ? "Pulso.mkv" : DETAILS ? "Pozos.mkv" : "Horizonte.mkv").toString())
                    .redirectError(folder.resolve("encoder.log").toFile()).start();
                out=movie.getOutputStream();
                bytes=new byte[image.width*image.height*4];
                pixels=BufferUtils.createByteBuffer(bytes.length);
                System.out.println("FILM viewport "+image.width+"x"+image.height);
            }
            if (image.width*image.height*4!=bytes.length || !movie.isAlive()) throw new IllegalStateException("Lost video surface");
            RenderSystem.bindTexture(image.getColorTextureId());
            GL11.glPixelStorei(GL11.GL_PACK_ROW_LENGTH,0);
            GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixels.clear());
            pixels.get(bytes);
            while (frame<=pending) {
                out.write(bytes);
                frame++;
            }
            if (frame==LENGTH*FPS) {
                ready=false;
                start=0;
                out.close();
                System.out.println("FILM finished "+frame+" exit="+movie.waitFor());
                mc.stop();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            if (movie!=null) movie.destroy();
            mc.stop();
        }
    }
}
