package ar.hardcorecreepers.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import static ar.hardcorecreepers.core.EventGoal.CHAIN;
import static ar.hardcorecreepers.core.WorldEvent.STORM;

/** Real releases, collisions and damage. The client reopens only its newly created test world. */
final class StormGoalsLab {
    private enum Trial { PARTIAL, PAIR, SECOND_PAIR, SOLO, WALL, FAR, ALLY, ABSORB_FIRST, ABSORB_JUMP,
        EXACT, CROSSBOW, PARTIAL_ABSORPTION, RANK_II, RANK_III, VOLLEY }
    private static final int FIRST=180, STEP=62, END=FIRST+STEP*Trial.values().length;
    private static final List<Husk> mobs=new ArrayList<>();
    private static int errors;
    private static volatile boolean done;
    private static int y;
    private static long last;
    private static float direct;
    private static AbstractArrow delayed;
    private static final int X=StormLab.X;

    static void tick(Minecraft mc,MinecraftServer s,int t) {
        if (done || t>END+100) { mc.stop(); return; }
        if (t==END+10) {
            var world=s.getWorldPath(LevelResource.ROOT).normalize().getFileName().toString();
            mc.level.disconnect();
            mc.disconnect();
            mc.setScreen(new net.minecraft.client.gui.screens.TitleScreen());
            mc.createWorldOpenFlows().openWorld(world,mc::stop);
            return;
        }
        s.execute(()->{
            if (done) return;
            try {
                run(s.getPlayerList().getPlayers().getFirst(),t);
            } catch(Exception ex) {
                System.out.println("CHAIN FAILED tick="+t+" "+ex);
                ex.printStackTrace();
                done=true;
            }
        });
    }

    private static void check(boolean ok,String label) {
        if (!ok) errors++;
        System.out.println("CHAIN "+(ok?"OK ":"FAILED ")+label);
    }

    private static void clear(ServerPlayer p) {
        for(var mob:mobs) mob.discard();
        mobs.clear();
        for(var arrow:p.serverLevel().getEntitiesOfClass(AbstractArrow.class,p.getBoundingBox().inflate(55))) arrow.discard();
        for(int i=0;i<3;i++) p.serverLevel().setBlock(new BlockPos(X+6,y+i,8),Blocks.AIR.defaultBlockState(),3);
    }

    private static Husk target(ServerPlayer p,double x) {
        var mob=new Husk(EntityType.HUSK,p.serverLevel());
        mob.setNoAi(true);
        mob.moveTo(X+.5+x,y,8.5,180,0);
        p.serverLevel().addFreshEntity(mob);
        mobs.add(mob);
        return mob;
    }

    private static void group(ServerPlayer p,Trial trial) {
        clear(p);
        target(p,0);
        int count=switch(trial) {
            case SOLO -> 1;
            case PAIR,SECOND_PAIR -> 2;
            case RANK_II,RANK_III -> 6;
            default -> 3;
        };
        for(int i=1;i<count;i++) target(p,trial==Trial.EXACT?6*i:trial==Trial.FAR && i==2?10.25:4*i);
        if(trial==Trial.WALL) for(int i=0;i<3;i++)
            p.serverLevel().setBlock(new BlockPos(X+6,y+i,8),Blocks.STONE.defaultBlockState(),3);
        if(trial==Trial.ALLY) {
            var board=p.server.getScoreboard();
            var team=board.addPlayerTeam("chain_test");
            board.addPlayerToTeam(p.getScoreboardName(),team);
            board.addPlayerToTeam(mobs.get(2).getScoreboardName(),team);
        }
        if(trial==Trial.ABSORB_FIRST || trial==Trial.ABSORB_JUMP)
            mobs.get(trial==Trial.ABSORB_FIRST?0:2).addEffect(new MobEffectInstance(MobEffects.ABSORPTION,100,6));
        if(trial==Trial.PARTIAL_ABSORPTION)
            mobs.getFirst().addEffect(new MobEffectInstance(MobEffects.ABSORPTION,100,0));
    }

    private static void fire(ServerPlayer p,boolean cross,boolean partial) {
        var inv=p.getInventory();
        inv.selected=cross?6:2;
        var weapon=p.getMainHandItem();
        if(cross) {
            weapon.set(DataComponents.CHARGED_PROJECTILES,ChargedProjectiles.of(new ItemStack(Items.ARROW)));
            ((CrossbowItem)weapon.getItem()).performShooting(p.serverLevel(),p,InteractionHand.MAIN_HAND,weapon,3.15f,0,null);
        } else {
            var bow=(BowItem)weapon.getItem();
            bow.releaseUsing(weapon,p.serverLevel(),p,bow.getUseDuration(weapon,p)-(partial?14:20));
        }
        // Zero horizontal spread while retaining the weapon's speed, charge and enchantments.
        var arrows=p.serverLevel().getEntitiesOfClass(AbstractArrow.class,p.getBoundingBox().inflate(2));
        check(arrows.size()==1,"release "+(cross?"crossbow":partial?"partial":"bow"));
        for(var a:arrows) a.setDeltaMovement(0,0,a.getDeltaMovement().length());
        inv.selected=0;
    }

    private static void enchant(ServerPlayer p,int slot,int rank) {
        int revision=Bestiary.snapshot(p).getCompound("events").getInt("revision");
        check(EventBook.submit(p,BestiaryGoals.settings(),STORM.ordinal(),slot,revision,rank),
            "book slot="+slot+" rank="+(rank+1));
    }

    private static void inspect(ServerPlayer p,Trial trial) {
        var h=WorldEvents.get(p.server).natural.player(p.getUUID());
        int count=switch(trial) {
            case PARTIAL,SOLO -> 1;
            case ABSORB_FIRST -> 0;
            case EXACT,CROSSBOW,PARTIAL_ABSORPTION,VOLLEY -> 3;
            case RANK_II -> 4;
            case RANK_III -> 5;
            default -> 2;
        };
        var damage=mobs.stream().map(m->m.getMaxHealth()-m.getHealth()).toList();
        check(damage.stream().filter(v->v>0).count()==count,trial+" losses="+damage);
        check((CHAIN.day(h)>0)==(trial.ordinal()>=Trial.EXACT.ordinal()),trial+" goal day="+CHAIN.day(h));
        if(trial==Trial.PAIR) direct=damage.getFirst();
        if(trial==Trial.SOLO) check(Math.abs(damage.getFirst()-direct-2)<.001 && h.getLong("chainAt")>last,
            "isolated bonus and cooldown");
        if(trial==Trial.EXACT || trial==Trial.RANK_III || trial==Trial.PARTIAL_ABSORPTION) {
            float expected=Math.min(6,damage.getFirst()/2);
            check(expected>0 && damage.subList(1,count).stream().allMatch(v->Math.abs(v-expected)<.001),
                "half damage capped at 6");
        }
        if(trial==Trial.PARTIAL || trial==Trial.ABSORB_FIRST)
            check(h.getLong("chainAt")==last,"no activation "+trial);
        if(trial==Trial.ALLY) p.server.getScoreboard().removePlayerTeam(p.getTeam());
        if(trial!=Trial.VOLLEY) clear(p);
    }

    private static void run(ServerPlayer p,int t) throws Exception {
        var s=p.server;
        var inv=p.getInventory();
        var state=WorldEvents.get(s);
        var h=state.natural.player(p.getUUID());
        p.resetLastActionTime();
        if(t==0) {
            y=p.serverLevel().getMinBuildHeight()+4;
            inv.setItem(2,new ItemStack(Items.BOW));
            inv.setItem(6,new ItemStack(Items.CROSSBOW));
            inv.setItem(8,new ItemStack(Items.ARROW,64));
            var registry=p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            inv.getItem(2).enchant(registry.getOrThrow(ResourceKey.create(Registries.ENCHANTMENT,
                ResourceLocation.parse("hc5core:"+STORM.power()))),1);
            p.connection.teleport(X+.5,y,.5,0,0);
        }
        if(t==5) {
            group(p,Trial.PAIR);
            target(p,8);
            fire(p,false,false);
        }
        if(t==15) {
            check(mobs.stream().allMatch(m->m.getHealth()<m.getMaxHealth()) && CHAIN.day(h)==0,
                "borrowed bow works without awarding mastery "+mobs.stream().map(Husk::getHealth).toList());
            clear(p);
            EventLab.begin(s);
            var ep=state.data.getCompound("episode");
            ep.putInt("duration",5);
            ep.putInt("elapsed",-1);
        }
        if(t==75) {
            check(!EventGoal.learned(p,STORM),"shot before learning");
            fire(p,false,false);
            delayed=p.serverLevel().getEntitiesOfClass(AbstractArrow.class,p.getBoundingBox().inflate(2)).getFirst();
            delayed.setNoGravity(true);
            delayed.setDeltaMovement(0,0,0);
            inv.setItem(2,new ItemStack(Items.BOW));
        }
        if(t==155) {
            check(state.natural.current()==null && EventGoal.learned(p,STORM),"learned through storm victory");
            EventLab.cleanup(s);
            p.connection.teleport(X+.5,y,.5,0,0);
            SandLab.command(s,"weather clear");
            p.giveExperienceLevels(50);
            inv.add(new ItemStack(Items.LAPIS_LAZULI,64));
            enchant(p,2,0);
            enchant(p,6,0);
            target(p,0);
            target(p,4);
            target(p,8);
            delayed.setPos(X+.5,y+1,.5);
            delayed.setDeltaMovement(0,0,3);
        }
        if(t==170) {
            check(mobs.stream().allMatch(m->m.getHealth()<m.getMaxHealth()) && CHAIN.day(h)==0,
                "learning during flight does not qualify the previous shot "+mobs.stream().map(Husk::getHealth).toList());
            clear(p);
        }
        if(t>=FIRST && t<END) {
            int age=(t-FIRST)%STEP;
            Trial trial=Trial.values()[(t-FIRST)/STEP];
            if(age==0) {
                if(trial==Trial.RANK_II) enchant(p,2,1);
                if(trial==Trial.RANK_III) {
                    enchant(p,2,2);
                    inv.getItem(2).enchant(p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.POWER),5);
                }
                group(p,trial);
                last=h.getLong("chainAt");
                if(trial==Trial.VOLLEY) {
                    var cross=inv.getItem(6);
                    inv.selected=6;
                    cross.enchant(p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.MULTISHOT),1);
                    cross.set(DataComponents.CHARGED_PROJECTILES,ChargedProjectiles.of(
                        java.util.Collections.nCopies(3,new ItemStack(Items.ARROW))));
                    ((CrossbowItem)cross.getItem()).performShooting(p.serverLevel(),p,InteractionHand.MAIN_HAND,cross,3.15f,0,null);
                    inv.selected=0;
                    var arrows=p.serverLevel().getEntitiesOfClass(AbstractArrow.class,p.getBoundingBox().inflate(2));
                    check(arrows.size()==3,"multishot launched three arrows");
                    arrows.getFirst().setDeltaMovement(0,0,3.15);
                    delayed=arrows.get(1);
                    delayed.setNoGravity(true);
                    delayed.setDeltaMovement(0,0,0);
                    arrows.get(2).discard();
                } else {
                    fire(p,trial==Trial.CROSSBOW,trial==Trial.PARTIAL);
                    // Match the base damage of two already released arrows without random critical bonuses.
                    if(trial==Trial.PAIR || trial==Trial.SOLO)
                        for(var a:p.serverLevel().getEntitiesOfClass(AbstractArrow.class,p.getBoundingBox().inflate(2)))
                            a.setCritArrow(false);
                }
            }
            if(age==14) inspect(p,trial);
            if(trial==Trial.VOLLEY && age==52) {
                for(var mob:mobs) mob.discard();
                mobs.clear();
                target(p,0);
                target(p,4);
                last=h.getLong("chainAt");
                delayed.setDeltaMovement(0,0,3.15);
            }
            if(trial==Trial.VOLLEY && age==60) {
                check(p.level().getGameTime()-last>=50 && mobs.getFirst().getHealth()<20
                    && mobs.get(1).getHealth()==20 && h.getLong("chainAt")==last,"no second chain for delayed multishot");
                clear(p);
            }
            if(trial==Trial.EXACT && age==21) {
                group(p,trial);
                last=h.getLong("chainAt");
                fire(p,true,false);
            }
            if(trial==Trial.EXACT && age==36) {
                check(h.getLong("chainAt")==last && mobs.getFirst().getHealth()<20 && mobs.get(1).getHealth()==20,
                    "shared cooldown after switching weapons");
                clear(p);
            }
        }
        if(t==END) {
            int xp=p.experienceLevel, lapis=inv.countItem(Items.LAPIS_LAZULI);
            check(BestiaryGoals.claim(p,55,false) && !BestiaryGoals.claim(p,55,false)
                && p.experienceLevel==xp+6 && inv.countItem(Items.LAPIS_LAZULI)==lapis+24,"55 paid once");
        }
        if(t==END+50) {
            var entry=BestiaryGoals.snapshot(p).getCompound("55");
            var adv=s.getAdvancements().get(ResourceLocation.parse("hc5core:events/three_targets"));
            check(entry.getBoolean("paid") && entry.getInt("day")==61 && !BestiaryGoals.claim(p,55,false),
                "book and payment after reconnect");
            check(adv!=null && p.getAdvancements().getOrStartProgress(adv).isDone(),"advancement after reconnect");
            System.out.println("CHAIN FINISHED errors="+errors);
            Files.writeString(Path.of("storm-goals.result"),Integer.toString(errors));
            done=true;
        }
    }
}
