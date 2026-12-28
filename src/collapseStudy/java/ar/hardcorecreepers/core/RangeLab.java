package ar.hardcorecreepers.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;

/** Same direct explosion as CreeperMixin in an isolated empty space. No lightning or fall. */
final class RangeLab {
    static volatile boolean done;
    static final java.util.List<String> results=new java.util.ArrayList<>(java.util.List.of(
        "Variante,Potencia,Bloques,Daño bruto,Vida perdida,Corazones perdidos"));
    static void prepare(MinecraftServer s) {
        var p=s.overworld().players().getFirst();
        s.setDifficulty(Difficulty.HARD,true);
        Core.write(s.getScoreboard(),"#calendar_day",50);
        Core.write(s.getScoreboard(),"#progress_ticks",49*WorldDays.LENGTH);
        s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(),"hc5_profile hardcore");
        p.setGameMode(GameType.SURVIVAL);
        p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1024);
        p.setNoGravity(true);
        p.connection.teleport(.5,180,.5,0,0);
        var ench=s.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var pieces=new Item[]{Items.NETHERITE_BOOTS,Items.NETHERITE_LEGGINGS,Items.NETHERITE_CHESTPLATE,Items.NETHERITE_HELMET};
        for(int i=0;i<4;i++) {
            var item=new ItemStack(pieces[i]);
            item.enchant(ench.getOrThrow(Enchantments.PROTECTION),4);
            item.enchant(ench.getOrThrow(Enchantments.UNBREAKING),3);
            p.getInventory().armor.set(i,item);
        }
    }

    static void measure(MinecraftServer s) {
        var l=s.overworld();
        var p=l.players().getFirst();
        if(p.getArmorValue()!=20 || l.getDifficulty()!=Difficulty.HARD || p.isCreative()) throw new AssertionError("gear");
        if(Balance.load(s)!=Balance.HARDCORE) throw new AssertionError("profile");
        TempestLab.episode(l);
        for(String variant:new String[]{"Singularidad","Singularidad + Tempestad","Tempestad"}) {
            var source=new Creeper(EntityType.CREEPER,l);
            source.setPos(p.position().add(1,0,0));
            l.addFreshEntity(source);
            boolean storm=variant.equals("Tempestad");
            s.getCommands().performPrefixedCommand(source.createCommandSourceStack().withPermission(2).withSuppressedOutput(),
                "function hc4:variant/"+(storm?"tempestad":"singularidad"));
            var nbt=new net.minecraft.nbt.CompoundTag();
            source.saveWithoutId(nbt);
            float base=nbt.getByte("ExplosionRadius")*(source.isPowered()?2:1);
            if(base!=(storm?10:8)) throw new AssertionError("profile power "+base);
            System.out.println("RANGE "+variant+" day="+Progression.day(s.getScoreboard())+" multiplier="+
                s.getScoreboard().getPlayerScoreInfo(source,s.getScoreboard().getObjective("hc5.base")).value()+"% event="+GlobalCombat.event(source));
            float power=GlobalCombat.power(base,!storm,variant.contains("+"));
            float last=Float.POSITIVE_INFINITY;
            for(int d=1;d<=49;d++) {
                Vec3 c=p.position().add(d,0,0);
                source.setPos(c);
                p.invulnerableTime=0;
                p.setHealth(p.getMaxHealth());
                for(var piece:p.getInventory().armor) piece.setDamageValue(0);
                var calc=GlobalCombat.collapseBlast(source,base);
                var explosion=l.explode(source,Explosion.getDefaultDamageSource(l,source),calc,
                    c.x,c.y,c.z,power,false,Level.ExplosionInteraction.NONE);
                float lost=p.getMaxHealth()-p.getHealth();
                float raw=d>2*power ? 0 : calc.getEntityDamageAmount(explosion,p);
                System.out.println("RANGE power="+power+" d="+d+" raw="+raw+" lost="+lost+" hearts="+lost/2);
                results.add(variant+","+power+","+d+","+raw+","+lost+","+lost/2);
                if(lost>last+.001 || d>power*2 && lost!=0 || d<power*2 && lost==0) throw new AssertionError("damage at "+d);
                last=lost;
                p.setDeltaMovement(Vec3.ZERO);
            }
            source.discard();
        }
        System.out.println("RANGE PASS");
        done=true;
    }
}
