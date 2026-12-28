package ar.hardcorecreepers.core;

import java.util.Locale;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.lwjgl.glfw.GLFW;
import static ar.hardcorecreepers.core.SandLab.command;

/** Disposable integrated-server range. The same player, equipment, explosion and shield hooks as survival. */
@EventBusSubscriber(modid="hc5core",value=Dist.CLIENT)
public final class BlastLab {
    private static final boolean CHECK=Boolean.getBoolean("hc5core.blastCheck");
    private static final int Y=125;
    private static final KeyMapping MENU=key("Configurar prueba",GLFW.GLFW_KEY_J),
        FIRE=key("Detonar ahora",GLFW.GLFW_KEY_K), RESET=key("Volver a la marca",GLFW.GLFW_KEY_R);
    private static KeyMapping key(String name,int code) { return new KeyMapping(name,code,"Laboratorio orbital"); }
    static void keys(RegisterKeyMappingsEvent e) { e.register(MENU); e.register(FIRE); e.register(RESET); }
    private record Target(String label,CreeperBlast.Variant variant,WorldEvent event,boolean charged) {
        static Target of(String name,WorldEvent event,String title) {
            return new Target(name+" · "+title,CreeperBlast.Variant.valueOf(name.toUpperCase(Locale.ROOT)),event,false);
        }
        static Target ordinary(String name) { return of(name,null,"Sin evento"); }
        @Override public String toString() { return label; }
    }
    private static final Target[] TARGETS={
        Target.of("Singularidad",WorldEvent.HORIZON,"Horizonte"),
        Target.of("Singularidad",WorldEvent.COLLAPSE,"El Colapso"),
        new Target("Singularidad cargado · El Colapso",CreeperBlast.Variant.SINGULARIDAD,WorldEvent.COLLAPSE,true),
        Target.of("Tempestad",WorldEvent.STORM,"Tormenta eterna"),
        Target.of("Tempestad",WorldEvent.COLLAPSE,"El Colapso"),
        Target.ordinary("Demoledor"),Target.ordinary("Acechador"),
        Target.of("Demoledor",WorldEvent.SAND,"Tormenta de arena"),
        Target.of("Kamikaze",WorldEvent.SAND,"Tormenta de arena"),
        Target.of("Acechador",WorldEvent.FOREST,"Bosque de sombras"),
        Target.of("Emboscador",WorldEvent.FOREST,"Bosque de sombras"),
        Target.of("Corruptor",WorldEvent.MIST,"Niebla tóxica"),
        Target.of("Cazador",WorldEvent.MIST,"Niebla tóxica"),
        Target.of("Fantasma",WorldEvent.VISITORS,"Visitantes"),
        Target.of("Fantasma",WorldEvent.DEPTHS,"Oscuridad profunda"),
        Target.of("Flashbang",WorldEvent.DEPTHS,"Oscuridad profunda"),
        Target.ordinary("Normal"),Target.ordinary("Emboscador"),Target.ordinary("Kamikaze"),
        Target.ordinary("Cazador"),Target.ordinary("Corruptor"),Target.ordinary("Fantasma"),
        Target.ordinary("Flashbang"),Target.ordinary("Tempestad"),Target.ordinary("Singularidad")};
    private static final String[] KITS={"Protección IV × 4","Protección IV + pantalón antiexplosiones IV","Protección contra explosiones IV × 4",
        "Antiexplosiones IV × 2 + Protección IV × 2","Antiexplosiones IV × 3 + Protección IV × 1"};
    private static final int[] PIECES={0,1,4,2,3};
    private static final Balance[] PROFILES={Balance.HARDCORE,Balance.ADVANCED,Balance.VANILLA};
    private static final String[] NAMES={"Hardcore","Avanzado","Vanilla"};
    private static final String[] SHIELDS={"Sin escudo","Escudo común","Escudo con Baluarte V"};
    private record Setup(int target,int kit,int shield,int distance,int profile,int day) {
        Setup(int target,int kit,int shield,int distance) { this(target,kit,shield,distance,0,50); }
    }
    private static volatile Setup current=new Setup(2,2,2,1);
    private static volatile MinecraftServer server;
    private static volatile boolean ready,done;
    private static volatile String result="Mantené clic derecho mirando al blanco para bloquear.";
    private static boolean shown;
    private static int countdown,age;
    private static boolean respawn,lethal;
    private static Creeper firing;
    private static float damage,blocked;

    static void client(Minecraft mc,MinecraftServer s,int ticks) {
        if (ticks==20) s.execute(()->prepare(s));
        if (!ready || s!=server) return;
        if (CHECK) {
            if (ticks==50) mc.setScreen(new Panel());
            if (ticks==56) SandLab.capture(mc,"panel");
            if (ticks==60 && mc.screen instanceof Panel) mc.setScreen(null);
            if (ticks==72) SandLab.capture(mc,"range");
            mc.options.keyUse.setDown(hold);
            if (done) mc.stop();
            return;
        }
        if (mc.screen!=null || mc.getOverlay()!=null) return;
        if (!shown || MENU.consumeClick()) {
            shown=true;
            mc.getWindow().setTitle("Laboratorio orbital · Daño por distancia · J Equipo · R Reiniciar · K Detonar");
            mc.setScreen(new Panel());
        } else if (RESET.consumeClick()) s.execute(()->reset(s,current,false));
        else if (FIRE.consumeClick()) s.execute(()->fire(s));
    }

    private static final class Panel extends Screen {
        int target=current.target,kit=current.kit,shield=current.shield,distance=current.distance;
        int profile=current.profile,day=current.day;
        Panel() { super(Component.literal("LABORATORIO ORBITAL")); }
        private void button(int x,int y,int w,String name,Runnable click) {
            addRenderableWidget(Button.builder(Component.literal(name),b->click.run())
                .bounds(width/2+x,height/2+y,w,20).build());
        }
        private void start(boolean timer) {
            var plan=new Setup(target,kit,shield,distance,profile,day);
            var s=minecraft.getSingleplayerServer();
            minecraft.setScreen(null);
            if (s!=null) s.execute(()->reset(s,plan,timer));
        }
        @Override protected void init() {
            System.out.println("BLAST panel "+target+" "+kit+" "+shield+" "+distance);
            button(-151,-101,95,NAMES[profile]+" ›",()->{profile=(profile+1)%3;rebuildWidgets();});
            button(-52,-101,76,"Día "+day+" ›",()->{day=day==150?50:day+25;rebuildWidgets();});
            button(-151,-77,23,"‹",()->{target=Math.floorMod(target-1,TARGETS.length);rebuildWidgets();});
            button(-126,-77,277,TARGETS[target]+"  ›",()->{target=(target+1)%TARGETS.length;rebuildWidgets();});
            button(-151,-53,302,KITS[kit]+"  ›",()->{kit=(kit+1)%KITS.length;rebuildWidgets();});
            button(-151,-29,302,SHIELDS[shield]+"  ›",()->{shield=(shield+1)%SHIELDS.length;rebuildWidgets();});
            for (int delta:new int[]{-5,-1,1,5})
                button(switch(delta){case -5->-151;case -1->-110;case 1->72;default->113;},0,38,
                    (delta>0?"+":"")+delta,()->distance=Math.clamp(distance+delta,1,50));
            int i=0;
            for (int d:new int[]{1,5,10,15,20,25,30,40,48,50})
                button(-150+i++*30,24,28,""+d,()->distance=d);
            button(-151,51,148,"Preparar  ·  K detona",()->start(false));
            button(3,51,148,"Detonar en 3 s",()->start(true));
        }
        @Override public void render(GuiGraphics g,int x,int y,float dt) {
            super.render(g,x,y,dt);
            int cx=width/2,cy=height/2;
            if(height>=240) g.drawCenteredString(font,title,cx,cy-115,0xff78eaff);
            g.drawCenteredString(font,"Antiexplosiones "+PIECES[kit]*16+" %",cx+89,cy-95,0xffeeeeff);
            g.drawCenteredString(font,distance+(distance==1?" bloque":" bloques"),cx,cy+6,0xffffcf79);
            g.drawCenteredString(font,result,cx,cy+81,0xff8de5ff);
            g.drawCenteredString(font,"J Configurar     R Restaurar equipo y vida     K Detonar",cx,cy+96,0xffeeeeff);
        }
    }

    private static void prepare(MinecraftServer s) {
        server=s;
        var l=s.overworld();
        for (String cmd:new String[]{"hc5_profile hardcore","gamerule doMobSpawning false","gamerule doDaylightCycle false",
                "gamerule doWeatherCycle false","gamerule keepInventory true","gamerule doImmediateRespawn true",
                "gamerule naturalRegeneration false","gamerule mobGriefing false","weather clear","time set 18000"})
            command(s,cmd);
        // Progression adds the solar clock delta next tick. Supply the 49 completed days only here.
        Core.write(s.getScoreboard(),"#calendar_day",50);
        Core.write(s.getScoreboard(),"#progress_ticks",49*WorldDays.LENGTH);
        // A raised open deck. All markings are flush so even the nearest trial has full exposure.
        var pos=new BlockPos.MutableBlockPos();
        // A river can belong to all three surface events. Put three solid blocks
        // over the source for the cave test, well above every horizontal sightline.
        command(s,"fillbiome -4 120 -4 4 132 4 minecraft:river");
        for(int i=27;i<=29;i++) l.setBlockAndUpdate(new BlockPos(0,Y+i,0),Blocks.STONE.defaultBlockState());
        for (int z=-63;z<=14;z++) for (int x=-18;x<=18;x++) {
            int a=Math.abs(x);
            if (a>12 && (z<-56 || z>9)) continue;
            var block=a==18 || a==12 || z==-63 || z==14 ? Blocks.POLISHED_BLACKSTONE :
                a==11 && z%3!=0 ? Blocks.SEA_LANTERN :
                a==10 || a==4 ? Blocks.CYAN_CONCRETE :
                a==3 && (z%5==0 || z==0) ? Blocks.OCHRE_FROGLIGHT :
                z<=0 && z>=-50 && a<=2 && z%5==0 ? Blocks.SMOOTH_QUARTZ :
                a==3 ? Blocks.LIGHT_GRAY_CONCRETE : a<3 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES;
            if (Math.abs(z)<=2 && a<=2) block=a==2 || Math.abs(z)==2 ? Blocks.SHROOMLIGHT : Blocks.RED_CONCRETE;
            l.setBlock(pos.set(x,Y-1,z),block.defaultBlockState(),3);
        }
        for (int z=-55;z<=5;z+=10) for (int side:new int[]{-1,1}) {
            for(int y=0;y<6;y++) {
                int x=side*(12-Math.max(0,y-3));
                l.setBlock(pos.set(x,Y+y,z),(y==4?Blocks.SEA_LANTERN:Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState(),3);
                l.setBlock(pos.set(x+side,Y+y,z),Blocks.CUT_COPPER.defaultBlockState(),3);
            }
        }
        // Concentric illuminated rings behind the impact point.
        for (int x=-10;x<=10;x++) for(int y=0;y<=18;y++) {
            double r=Math.hypot(x,y-8);
            var block=r<2.4 ? Blocks.OCHRE_FROGLIGHT : r<3.6 ? Blocks.RED_CONCRETE :
                r<6 ? Blocks.BLACK_CONCRETE : r<7 ? Blocks.SEA_LANTERN : r<8.4 ? Blocks.CYAN_CONCRETE : null;
            if(block!=null) l.setBlock(pos.set(x,Y+y,9),block.defaultBlockState(),3);
        }
        for (int d=0;d<=50;d+=5) {
            command(s,"summon minecraft:text_display 5.5 "+(Y+1)+" "+(.5-d)
                +" {billboard:\"center\",alignment:\"center\",text:'{\"text\":\""+(d==0?"IMPACTO":d+" m")+"\",\"color\":\"aqua\",\"bold\":true}',brightness:{sky:15,block:15}}");
        }
        reset(s,current,false);
        ready=true;
        System.out.println("BLAST ready "+Balance.load(s)+" day="+Progression.day(s.getScoreboard()));
    }

    private static void reset(MinecraftServer s,Setup plan,boolean timer) {
        var p=s.overworld().players().getFirst();
        if (!p.isAlive()) return;
        current=plan;
        if (Balance.load(s)!=PROFILES[plan.profile]) command(s,"hc5_profile "+PROFILES[plan.profile].id());
        Core.write(s.getScoreboard(),"#calendar_day",plan.day);
        Core.write(s.getScoreboard(),"#progress_ticks",(plan.day-1)*WorldDays.LENGTH);
        countdown=timer?60:0;
        p.setGameMode(GameType.SURVIVAL);
        p.stopUsingItem();
        p.removeAllEffects();
        p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(CHECK && !lethal && age>=85 &&
            (plan.kit!=2 || plan.target==5 || plan.target==2 && plan.shield!=2)?1024:60);
        p.setHealth(p.getMaxHealth());
        p.getFoodData().setFoodLevel(20);
        p.getInventory().clearContent();
        var ench=s.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var gear=new Item[]{Items.NETHERITE_BOOTS,Items.NETHERITE_LEGGINGS,Items.NETHERITE_CHESTPLATE,Items.NETHERITE_HELMET};
        for (int i=0;i<gear.length;i++) {
            boolean blast=PIECES[plan.kit]>=new int[]{4,1,2,3}[i];
            var piece=new ItemStack(gear[i]);
            piece.enchant(ench.getOrThrow(blast?Enchantments.BLAST_PROTECTION:Enchantments.PROTECTION),4);
            piece.enchant(ench.getOrThrow(Enchantments.UNBREAKING),3);
            if (i==0) piece.enchant(ench.getOrThrow(Enchantments.FEATHER_FALLING),4);
            p.getInventory().setItem(36+i,piece);
        }
        if (plan.shield>0) {
            var shield=new ItemStack(Items.SHIELD);
            shield.enchant(ench.getOrThrow(Enchantments.UNBREAKING),3);
            if (plan.shield==2) shield.enchant(ench.getOrThrow(Bulwark.KEY),5);
            p.getInventory().setItem(40,shield);
        }
        p.inventoryMenu.broadcastChanges();
        p.connection.teleport(.5,Y,.5-plan.distance,0,0);
        p.setRespawnPosition(Level.OVERWORLD,new BlockPos(0,Y,-plan.distance),0,true,false);
        p.setDeltaMovement(Vec3.ZERO);
        p.hurtMarked=true;
        p.fallDistance=0;
        p.invulnerableTime=0;
        if (!CHECK) p.sendSystemMessage(Component.literal("§b"+TARGETS[plan.target]+"  §f"+plan.distance+" bloques · "+KITS[plan.kit]+" · "+SHIELDS[plan.shield]));
    }

    @SubscribeEvent public static void hit(LivingDamageEvent.Post event) {
        if (firing!=null && event.getEntity() instanceof ServerPlayer && event.getSource().getEntity()==firing) {
            damage=event.getNewDamage();
            blocked=event.getBlockedDamage();
        }
    }

    @SubscribeEvent public static void respawn(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent e) {
        if (ready && e.getEntity() instanceof ServerPlayer p && p.server==server) respawn=true;
    }

    private static void fire(MinecraftServer s) {
        countdown=0;
        var l=s.overworld();
        var p=l.players().getFirst();
        if (!p.isAlive() || p.isSpectator()) return;
        if (p.invulnerableTime>0 || p.tickCount<61) {
            p.displayClientMessage(Component.literal("Esperá a que termine la inmunidad."),true);
            return;
        }
        int type=current.target;
        var mode=PROFILES[current.profile];
        if (Balance.load(s)!=mode || Progression.day(s.getScoreboard())!=current.day ||
                Core.read(s.getScoreboard(),"#d",-1)!=Growth.points(current.day,mode.rate,mode.cap)) {
            if (CHECK) throw new AssertionError("Incorrect progression at detonation");
            p.sendSystemMessage(Component.literal("§cPrueba cancelada. Esperá a que se aplique el perfil."));
            return;
        }
        var target=TARGETS[type];
        var event=target.event;
        var variant=target.variant;
        boolean storm=variant==CreeperBlast.Variant.TEMPESTAD, charged=target.charged, collapse=event==WorldEvent.COLLAPSE;
        var c=new Creeper(EntityType.CREEPER,l);
        c.moveTo(.5,Y,.5,180,0);
        c.setNoAi(true);
        l.addFreshEntity(c);
        var data=WorldEvents.get(s).data;
        var previous=data.get("episode");
        // Only the synchronous explosion sees the event. No extra spawns, arcs or gravity.
        if (event==null) data.remove("episode");
        else {
            var ep=new CompoundTag();
            ep.putString("type",event.id());
            if (event.global()) ep.putBoolean("globalCombat",true);
            else {
                ep.putInt("y",Y);
                ep.putBoolean(switch(event) {
                    case SAND -> "sandstorm";
                    case FOREST -> "shadowForest";
                    case MIST -> "toxicMist";
                    case VISITORS -> "haunted";
                    case DEPTHS -> "depths";
                    default -> throw new AssertionError(event);
                },true);
            }
            ep.putBoolean("manualEncounter",true);
            ep.putInt("duration",600);
            data.put("episode",ep);
        }
        damage=blocked=0;
        try {
            if (event!=null && !event.global() && WorldEvents.localAt(l,c.blockPosition())!=event)
                throw new AssertionError("Missing regional event "+event);
            s.getCommands().performPrefixedCommand(c.createCommandSourceStack().withPermission(2).withSuppressedOutput(),
                "function hc4:variant/"+variant.getSerializedName());
            var nbt=new CompoundTag();
            c.saveWithoutId(nbt);
            float base=nbt.getByte("ExplosionRadius")*(c.isPowered()?2:1);
            if(!c.getTags().contains("hc5_ready") || base<=0) throw new AssertionError("Missing creeper profile");
            float power=collapse?GlobalCombat.power(base,!storm,charged):event==WorldEvent.STORM?base*1.10f:base;
            var effect=new CreeperBlast(variant,power,charged?CreeperBlast.ELECTRIC_BURST:
                collapse && !storm?CreeperBlast.BLUE_BURST:CreeperBlast.NORMAL_BURST);
            double distance=p.distanceTo(c);
            float before=p.getHealth();
            firing=c;
            l.explode(c,Explosion.getDefaultDamageSource(l,c),collapse?GlobalCombat.collapseBlast(c,base):null,
                c.getX(),c.getY(),c.getZ(),power,false,Level.ExplosionInteraction.NONE,effect,effect,
                variant==CreeperBlast.Variant.SINGULARIDAD?Singularity.IMPACT:SoundEvents.GENERIC_EXPLODE);
            int penetration=blocked>0 ? 100-Bulwark.percent(Core.shieldBlock(c),Bulwark.level(p.getUseItem(),l)) : 100;
            result=String.format(Locale.ROOT,"%.1f bloques  ·  %.2f ♥  ·  %s",distance,damage/2,
                blocked>0?"Penetración "+penetration+" %":damage>0?"Sin bloqueo":"Sin impacto");
            p.sendSystemMessage(Component.literal(String.format(Locale.ROOT,"§b%s §7· Potencia %.1f · Vida perdida %.2f ♥",result,power,(before-p.getHealth())/2)));
            System.out.println("BLAST HIT "+current+" power="+power+" rawBlocked="+blocked+" damage="+damage+" "+result);
        } finally {
            firing=null;
            c.discard();
            if(previous==null) data.remove("episode"); else data.put("episode",previous);
        }
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        var s=event.getServer();
        if (!ready || server!=s || s.overworld().players().isEmpty()) return;
        var p=s.overworld().players().getFirst();
        if (respawn) {
            respawn=false;
            reset(s,current,false);
            p.sendSystemMessage(Component.literal("§cImpacto letal · "+result+" §7· Equipo restaurado"));
            System.out.println("BLAST respawn "+p.position()+" health="+p.getHealth());
        }
        if (CHECK && !done) check(s,p,++age);
        if (countdown>0) {
            if (countdown%20==0) p.displayClientMessage(Component.literal("§6Impacto en "+countdown/20+" s"),true);
            if (--countdown==0) fire(s);
        }
    }

    private static final int[] SHIELD_TARGETS={2,1,4,5,6};
    private static final java.util.List<Setup> TRIALS=trials();
    private static java.util.List<Setup> trials() {
        var list=new java.util.ArrayList<Setup>();
        for(int type:SHIELD_TARGETS)
            for(int kit=0;kit<3;kit++)
                for(int shield=0;shield<3;shield++)
                    list.add(new Setup(type,kit,shield,switch(type) {
                        case 2 -> 20;
                        case 5 -> 5;
                        case 6 -> 3;
                        default -> 10;
                    }));
        for(int type:new int[]{0,3})
            for(int kit:new int[]{1,2}) list.add(new Setup(type,kit,2,10));
        for(int type:new int[]{1,2,4}) list.add(new Setup(type,2,0,1));
        for(int distance:new int[]{1,3,5,10,15,25,30,40,50}) list.add(new Setup(2,2,2,distance));
        for(int type:new int[]{5,1,2,4}) {
            for(int distance:new int[]{1,5,10,15,20,25}) {
                var trial=new Setup(type,2,0,distance);
                if (!list.contains(trial)) list.add(trial);
            }
            for(int distance:new int[]{10,20}) {
                for (var trial:java.util.List.of(new Setup(type,2,2,distance),new Setup(type,0,0,distance),new Setup(type,1,0,distance)))
                    if (!list.contains(trial)) list.add(trial);
            }
        }
        for(int i=7;i<TARGETS.length;i++) list.add(new Setup(i,0,0,1,i%3,150));
        list.add(new Setup(2,2,2,1,0,150));
        return list;
    }
    private static final float[][] losses=new float[3][3];
    private static float armored,ordinary;
    private static volatile boolean hold;
    private static void check(MinecraftServer s,ServerPlayer p,int t) {
        if (t==60) {
            if (p.getArmorValue()!=20 || Balance.load(s)!=Balance.HARDCORE || !p.onGround())
                throw new AssertionError("Incorrect starting conditions");
            var w=WorldEvents.get(s).horizon.wells;
            var l=s.overworld();
            for (int n=0;n<15;n++) w.open(l,1+n%3);
            var sites=w.positions();
            if (sites.size()<2) throw new AssertionError("Too few wells");
            for (int i=0;i<sites.size();i++) for (int j=0;j<i;j++)
                if(sites.get(i).subtract(sites.get(j)).horizontalDistanceSqr()<144) throw new AssertionError("Overlapping fields");
            Vec3 center=sites.getFirst();
            double y=Math.floor(center.y);
            p.setPos(center.x+2,y,center.z);
            p.setDeltaMovement(Vec3.ZERO);
            w.tick(l,l.getGameTime()+150);
            if(!p.hasEffect(GForce.EFFECT) || w.escape(p)) throw new AssertionError("Rim jump");
            p.removeEffect(GForce.EFFECT);
            p.setPos(center.x,y,center.z);
            for (int n=0;n<19;n++) w.tick(l,l.getGameTime()+151+n);
            if(p.hasEffect(GForce.EFFECT) || p.getHealth()!=p.getMaxHealth()) throw new AssertionError("Core grace");
            w.tick(l,l.getGameTime()+170);
            if(p.getHealth()>=p.getMaxHealth()) throw new AssertionError("No core damage");
            p.setOnGround(true);
            p.setDeltaMovement(Vec3.ZERO);
            p.jumpFromGround();
            if(p.getDeltaMovement().horizontalDistance()<1 || w.escape(p)) throw new AssertionError("Core launch");
            System.out.println("BLAST wells separated="+sites.size()+" jump="+p.getDeltaMovement());
            w.clear();
            reset(s,current,false);
        }
        if(t<90) return;
        int sample=(t-90)/17,step=(t-90)%17;
        if (sample==TRIALS.size()) {
            if (step==0) { lethal=true; reset(s,new Setup(2,0,0,5),false); }
            if (step==12) fire(s);
            return;
        }
        if (sample>TRIALS.size()) {
            if (sample>TRIALS.size()+2) throw new AssertionError("Failed to respawn");
            if (p.isAlive() && p.getHealth()==60 && p.getArmorValue()==20 && p.getZ()==-4.5
                && p.getOffhandItem().isEmpty() && damage>60) {
                done=true;
                System.out.println("BLAST PASS");
            }
            return;
        }
        if(step==0) {
            reset(s,TRIALS.get(sample),false);
            hold=current.shield!=0;
        }
        if(step==13) {
            fire(s);
            hold=false;
            if (current.distance==50 || current.distance==25 && (current.target==5 || current.target==1)) {
                if (damage!=0 || blocked!=0) throw new AssertionError("Hit beyond blast radius");
                return;
            }
            if(damage<=0 || (blocked>0)!=(current.shield!=0)) throw new AssertionError("No hit or shield "+current);
            int kit=current.kit,shield=current.shield;
            if (current.target==2 && kit==2 && shield==2) {
                double expected=switch(current.distance) {
                    case 1->26; case 3->23; case 5->19; case 10->11; case 15->6; case 20->4.5; default->damage/2;
                };
                if(current.day==150) expected*=.30+.70*350/294.;
                if(Math.abs(expected-damage/2)>.002) throw new AssertionError("Charged curve "+current+" "+damage/2);
            }
            if(current.target==2 && kit==2 && shield==0 && current.distance==1 && damage<=60)
                throw new AssertionError("Survived unblocked charged hit");
            if(kit==2 && current.target!=5 && (current.target!=2 || shield==2) && (p.getMaxHealth()!=60 || !p.isAlive() || damage>=60))
                throw new AssertionError("Blast armor failed to survive "+current);
            if(current.target==0 || current.target==3) {
                if(kit==1) ordinary=damage;
                else if(Math.abs(ordinary*.36/.84-damage)>.001) throw new AssertionError("Universal armor bonus "+current);
            } else if(sample<SHIELD_TARGETS.length*3*3) {
                losses[kit][shield]=damage;
                if(kit>0 && damage>=losses[kit-1][shield]) throw new AssertionError("Armor "+current);
                if(shield>0 && damage>=losses[kit][shield-1]) throw new AssertionError("Shield "+current);
                if(shield==1) armored=blocked;
                double ratio=switch(current.target) {
                    case 4,5 -> .10/.35;
                    case 6 -> .50/.75;
                    default -> .15/.40;
                };
                if(shield==2 && Math.abs(armored/blocked-ratio)>.001) throw new AssertionError("Bulwark "+current);
            }
        }
    }
}
