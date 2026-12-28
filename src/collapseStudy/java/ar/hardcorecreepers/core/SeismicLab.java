package ar.hardcorecreepers.core;

import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.living.*;

@EventBusSubscriber(modid="hc5core")
public final class SeismicLab {
    static final int[] FRAMES={86,98,104,140,296,309,315,367,449,641,694,831,1155,1220,1345,1420,1510,1570,1615,1706,1770};
    static final String[] SHOTS={"aire","aterrizaje","onda","despues","aire2","impacto","onda2","despues2","sin-carga","barra","minimo","mazo","tormenta","relampago","horizonte","orbita","nube","rayo","disco","tres","reliquias"};
    private static volatile MinecraftServer server;
    private static int floor,checks,failures,primaryHits;
    private static final ArrayList<Mob> group=new ArrayList<>();
    private static Mob primary;
    private static float unprotected;
    private static boolean hit,gale;
    static void begin(MinecraftServer s) { server=s; }
    public static boolean recording() { return server!=null && IslandLab.age>=0; }
    static void input(Minecraft mc) {
        int t=IslandLab.age;
        mc.options.keyJump.setDown(t>=582 && t<585 || t>=589 && t<599);
        mc.options.keyShift.setDown(t<617 || t>=664 && t<712);
        mc.options.hideGui=!(t>=355 && t<438);
        if (t>=350 && t<365) mc.getToasts().clear();
    }
    public static Vec3 camera() {
        int t=IslandLab.age;
        if(t>=1100) return new Vec3(.5,floor+3.1,-6.16);
        if(t>=728) {
            double a=Math.toRadians(yaw()), b=Math.toRadians(pitch()), r=1.94*Math.cos(b);
            return new Vec3((t<852?-2.5:t<976?3.5:.5)+r*Math.sin(a),
                floor+1.5+1.94*Math.sin(b),.5-r*Math.cos(a));
        }
        return new Vec3(.5,floor+4.6,-10);
    }
    private static double sweep() { return ((IslandLab.age-728)%124)/123.0; }
    public static float yaw() {
        return IslandLab.age>=728 && IslandLab.age<1100 ? (float)(-49*Math.cos(Math.PI*sweep()) - 41*Math.pow(Math.max(0,1-sweep()*4),2)) : 0;
    }
    public static float pitch() {
        if(IslandLab.age>=1100)return 14;
        return IslandLab.age>=728 ? (float)(8+14*Math.pow(Math.sin(Math.PI*sweep()),4)) : 9;
    }
    static int fov() { return IslandLab.age>=728 ? 40 : 59; }
    private static void check(boolean ok,String name) {
        checks++;
        if(!ok) failures++;
        System.out.println("SEISMIC "+(ok?"OK ":"FAIL ")+name);
    }
    private static void clean() {
        for(var mob:group) mob.discard();
        group.clear();
    }
    private static Mob mob(double x,double z,boolean passive) {
        var l=server.overworld();
        Mob m=passive ? EntityType.PIG.create(l) : new Husk(EntityType.HUSK,l);
        m.moveTo(.5+x,floor,.5+z,(float)Math.toDegrees(Math.atan2(x,-z)),0);
        // Disable navigation but keep vanilla physics so knockback actually moves targets.
        m.removeAllGoals(g -> true);
        m.setSilent(true);
        m.setPersistenceRequired();
        l.addFreshEntity(m);
        group.add(m);
        return m;
    }
    private static void crowd() {
        clean();
        mob(-1.7,.4,false);
        mob(1.7,.4,false);
        mob(.8,2.3,false);
        mob(-4.8,.1,false);
        mob(4.8,.1,false);
        mob(2.5,-1,true);
        mob(-6.4,0,false);
    }
    private static void boots(ServerPlayer p,int rank,boolean feather) {
        var stack=new ItemStack(Items.DIAMOND_BOOTS);
        var registry=p.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        stack.enchant(registry.getHolder(ResourceLocation.parse("hc5core:impacto_sismico")).orElseThrow(),rank);
        stack.enchant(registry.getHolder(ResourceLocation.parse("hc5core:vendaval")).orElseThrow(),2);
        if(feather) stack.enchant(registry.getHolderOrThrow(Enchantments.FEATHER_FALLING),4);
        p.setItemSlot(EquipmentSlot.FEET,stack);
    }
    private static void drop(ServerPlayer p,int height) {
        p.setHealth(20);
        p.setDeltaMovement(Vec3.ZERO);
        p.resetFallDistance();
        p.connection.teleport(.5,floor+height,.5,180,0);
    }
    @SubscribeEvent public static void damage(LivingDamageEvent.Post e) {
        if(server!=null && e.getEntity()==primary && e.getNewDamage()>0) primaryHits++;
    }
    @SubscribeEvent public static void landed(LivingFallEvent e) {
        if(server!=null && e.getEntity() instanceof ServerPlayer p && e.getDistance()>1)
            System.out.println("SEISMIC fall t="+IslandLab.age+" d="+e.getDistance()+" ground="+p.onGround()+" shift="+p.isShiftKeyDown());
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e) {
        if(server==null || e.getServer()!=server || IslandLab.age>=1200) return;
        int t=IslandLab.age+1;
        var l=server.overworld();
        var p=l.players().getFirst();
        p.resetLastActionTime();
        var h=WorldEvents.get(server).natural.player(p.getUUID());
        String key=Seismic.RECOVERY;
        if(t==0) {
            floor=l.getMinBuildHeight()+12;
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            l.setDayTime(10200);
            boots(p,1,false);
            crowd();
        }
        if(t==40 || t==180) drop(p,19);
        if(t==85 || t==225) {
            boolean second=t==225;
            check((EventGoal.MAKE_WAY.day(h)>0)==second,"56 requires learned power and one wave "+t);
            System.out.println("SEISMIC health="+p.getHealth()+" group="+group.stream().map(m->m.getHealth()).toList());
            check(p.getHealth()==20 && h.contains(key),"absorbed "+t);
            check(group.subList(0,3).stream().allMatch(m->m.getHealth()<20),"three targets "+t);
            check((group.get(3).getHealth()<20)==second && group.get(6).getHealth()==20,"radius "+t);
            check(group.get(0).getX()<-1.3 && group.get(1).getX()>2.3,"outward push "+t);
            check(group.get(5).getHealth()==group.get(5).getMaxHealth(),"passive safe "+t);
        }
        if(t==107) p.setItemSlot(EquipmentSlot.FEET,ItemStack.EMPTY);
        if(t==113) boots(p,2,false);
        if(t==120) {
            check(h.contains(key),"no reset on swap");
            p.awardStat(Stats.CUSTOM.get(Stats.WALK_ONE_CM),1599);
        }
        if(t==125) {
            check(h.contains(key),"15.99 m");
            p.awardStat(Stats.CUSTOM.get(Stats.CROUCH_ONE_CM),1);
        }
        if(t==136) {
            h.putInt("learned_collapse",1);
            // Four surfaces in one wave. Use the very same client renderer as in play.
            for (int x=-8;x<=8;x++) for (int z=-8;z<=8;z++) {
                var surface = z<0 ? (x<0 ? Blocks.SAND : Blocks.STONE) : (x<0 ? Blocks.SNOW_BLOCK : Blocks.GRASS_BLOCK);
                l.setBlockAndUpdate(new BlockPos(x,floor-2,z),Blocks.STONE.defaultBlockState());
                l.setBlockAndUpdate(new BlockPos(x,floor-1,z),surface.defaultBlockState());
            }
            check(!h.contains(key),"16 m");
            crowd();
        }
        if(t==248) {
            clean();
            for (int x=-8;x<=8;x++) for (int z=-8;z<=8;z++)
                l.setBlockAndUpdate(new BlockPos(x,floor-1,z),Blocks.GRASS_BLOCK.defaultBlockState());
            drop(p,10);
        }
        if(t==287) {
            unprotected=p.getHealth();
            check(unprotected<20 && h.contains(key),"ordinary fall "+unprotected);
            boots(p,2,true);
        }
        if(t==305) drop(p,10);
        if(t==340) {
            check(p.getHealth()>unprotected && p.getHealth()<20,"feather falling "+p.getHealth());
            p.setHealth(20);
            mob(0,-1.5,true);
        }
        if(t==349) p.attack(group.getFirst());
        if(t==359) {
            check(h.getCompound(key).getInt("hits")==0,"passive hit ignored");
            clean(); mob(-1.5,0,false); mob(0,1.5,false); mob(1.5,0,false);
        }
        if(t==368 || t==370 || t==390 || t==411) p.attack(group.get(t==368?0:t==411?2:1));
        if(t==380) check(h.getCompound(key).getInt("hits")==1,"fast hit ignored");
        if(t==403) check(h.getCompound(key).getInt("hits")==2,"two hits");
        if(t==420) check(!h.contains(key),"three full hits");
        if(t==438) { clean(); drop(p,7); }
        if(t==477) {
            check(p.getHealth()==20 && h.contains(key),"seven blocks "+p.getHealth());
            p.awardStat(Stats.CUSTOM.get(Stats.SPRINT_ONE_CM),1600);
            p.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.MACE));
        }
        if(t==516) {
            primary=mob(0,-1,false);
            mob(1.5,0,false);
            drop(p,18);
        }
        if(t>517 && t<554 && p.fallDistance>10 && p.getY()-floor<3 && !hit) {
            hit=true;
            p.attack(primary);
        }
        if(t==575) {
            check(hit && primaryHits==1 && h.contains(key) && group.get(1).getHealth()<20 && p.getHealth()==20,"mace hits primary once");
            clean();
            p.setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
            p.awardStat(Stats.CUSTOM.get(Stats.WALK_ONE_CM),1600);
        }
        var ledge=new BlockPos(0,floor+5,0);
        if(t==577) {
            l.setBlockAndUpdate(ledge,Blocks.STONE.defaultBlockState());
            drop(p,6);
        }
        if(t==596) l.removeBlock(ledge,false);
        if(t>583 && t<618) {
            gale|=Wind.lift(p)>1.8;
            System.out.println("GALE t="+t+" height="+(p.getY()-floor)+" ground="+p.onGround()+
                " distance="+p.fallDistance+" lift="+Wind.lift(p)+" recovery="+h.contains(key));
        }
        if(t==618) check(gale && p.onGround() && !h.contains(key) && p.getHealth()<20,"gale discounts extra lift on 6m drop "+gale+" "+p.getHealth());
        if(t==621) drop(p,11);
        if(t==657) check(p.getHealth()<20 && !h.contains(key),"no sneak");
        if(t==675) drop(p,6);
        if(t==709) check(p.getHealth()<20 && !h.contains(key),"six blocks");
        if(t==718) {
            l.setDayTime(13400);
            for (int x=-4;x<=4;x++) for (int z=-4;z<=4;z++)
                l.setBlockAndUpdate(new BlockPos(x,floor-1,z),Math.abs(x)==4 && Math.abs(z)==3 ? Blocks.SEA_LANTERN.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            p.connection.teleport(.5,floor,-10,0,0);
            var pos=new BlockPos(0,floor+1,0);
            l.setBlockAndUpdate(pos.below(),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
            p.setYRot(0);
            for (int x:new int[]{-3,3}) {
                var at=pos.offset(x,0,0);
                l.setBlockAndUpdate(at.below(),Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                var event=x<0 ? WorldEvent.STORM : WorldEvent.HORIZON;
                var trophy=(x<0 ? StormCore.CORE : StormCore.HORIZON).get();
                EventCalendar.section(h,"firstWin").putInt(event.id(),x<0?26:41);
                check(StormCore.claim(p,h,0,event),"issued "+event);
                l.setBlockAndUpdate(at,trophy.defaultBlockState());
                for(var stack:p.getInventory().items) if(stack.is(trophy.asItem())) {
                    trophy.setPlacedBy(l,at,trophy.defaultBlockState(),p,stack);
                    break;
                }
                check(l.getBlockEntity(at) instanceof StormCore.Pedestal,"shared pedestal "+x);
            }
            var core=StormCore.COLLAPSE.get();
            EventCalendar.section(h,"firstWin").putInt("collapse",54);
            check(StormCore.claim(p,h,0,WorldEvent.COLLAPSE),"core issued");
            var item=ItemStack.EMPTY;
            for(var stack:p.getInventory().items) if(stack.is(core.asItem())) item=stack;
            l.setBlockAndUpdate(pos,core.defaultBlockState());
            core.setPlacedBy(l,pos,core.defaultBlockState(),p,item);
            var placed=(StormCore.Pedestal)l.getBlockEntity(pos);
            var label=placed.getUpdateTag(l.registryAccess()).getCompound("victory");
            check(label.getString("name").equals(p.getGameProfile().getName()) && label.getInt("day")==54 &&
                !label.contains("author") && !label.contains("edition"),"inscription sync");
            var restored=new StormCore.Pedestal(pos,core.defaultBlockState());
            restored.loadAdditional(placed.saveWithoutMetadata(l.registryAccess()),l.registryAccess());
            check(placed.facing==restored.facing && placed.info.equals(restored.info),"inscription saved");
            check(!StormCore.claim(p,h,1,WorldEvent.COLLAPSE) && h.contains("collapseSite"),"placed lock");
            var drops=Block.getDrops(l.getBlockState(pos),l,pos,l.getBlockEntity(pos));
            check(drops.size()==1 && ItemStack.isSameItemSameComponents(item,drops.getFirst()),"owner and day kept");
            l.removeBlock(pos,false);
            check(!h.contains("collapseSite"),"site unlocked after break");
            l.setBlockAndUpdate(pos,core.defaultBlockState());
            core.setPlacedBy(l,pos,core.defaultBlockState(),p,item);
        }
        IslandLab.age=t;
    }

    static void verify() {
        System.out.println("SEISMIC checks="+checks+" failures="+failures);
        if(failures!=0 || checks<20) throw new AssertionError("SEISMIC failures "+failures);
        server=null;
    }
}
