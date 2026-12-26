package ar.hardcorecreepers.core;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EquipmentSlot;
import static ar.hardcorecreepers.core.SandLab.*;

/** Compare two settled sprints on the same level surface, then check the HUD and a half-heart hit. */
final class GearSmoke {
    private static double start, base;
    private static int ticksBeforeDeath;

    private static int shownHearts() {
        try {
            var field=ar.hardcorecreepers.core.client.VeilHearts.class.getDeclaredField("capacity");
            field.setAccessible(true);
            return field.getInt(null);
        } catch (ReflectiveOperationException error) { throw new AssertionError(error); }
    }

    static void tick(Minecraft mc,MinecraftServer s,int t) {
        var p=mc.player;
        mc.gui.getChat().clearMessages(false);
        switch (t) {
            case 5 -> s.execute(()->{
                command(s,"effect clear @p");
                command(s,"tp @p 0.5 -60 -9.5 0 0");
                var player=s.getPlayerList().getPlayers().getFirst();
                var data=WorldEvents.get(s).natural.player(player.getUUID());
                data.putInt("veilRank",3);
                data.putFloat("veilHealth",8);
                EventFilm.power(player,WorldEvent.VISITORS,EquipmentSlot.CHEST);
            });
            case 30,85 -> {
                mc.options.keyUp.setDown(true);
                mc.options.keySprint.setDown(true);
            }
            case 48,103 -> start=p.getZ();
            case 68,123 -> {
                double speed=p.getZ()-start;
                if (t==68) base=speed;
                if (!p.isSprinting() || !p.onGround() || !(base>0) || t==123 && Math.abs(speed/base-1.2)>.002)
                    throw new AssertionError("Unexpected sprint speed "+speed+" vs "+base);
                System.out.println("GEAR rank="+Stride.rank(p)+" sprint="+p.isSprinting()+" grounded="+p.onGround()
                    +" speed="+speed+" ratio="+speed/base);
                mc.options.keyUp.setDown(false);
                mc.options.keySprint.setDown(false);
                if (t==68) s.execute(()->{
                    command(s,"tp @p 0.5 -60 -9.5 0 0");
                    EventFilm.power(s.getPlayerList().getPlayers().getFirst(),WorldEvent.FOREST,EquipmentSlot.LEGS);
                });
            }
            case 136 -> capture(mc,"veil-full");
            case 142 -> s.execute(()->{
                var player=s.getPlayerList().getPlayers().getFirst();
                float hp=SpectralVeil.health(player,3);
                player.hurt(player.damageSources().magic(),1);
                System.out.println("GEAR pool="+hp+" remaining="+SpectralVeil.health(player,3)+" life="+player.getHealth());
                if (hp!=10 || SpectralVeil.health(player,3)!=9 || player.getHealth()!=20)
                    throw new AssertionError("Spectral Veil migration or absorption failed");
            });
            case 163 -> capture(mc,"veil-half");
            case 174 -> {
                if (shownHearts()!=5) throw new AssertionError("Missing Veil before death");
                ticksBeforeDeath=p.tickCount;
                s.execute(()->{
                    command(s,"gamerule doImmediateRespawn true");
                    command(s,"gamerule keepInventory false");
                    command(s,"kill @p");
                });
            }
            case 234 -> {
                System.out.println("GEAR respawn alive="+p.isAlive()+" chestEmpty="+p.getItemBySlot(EquipmentSlot.CHEST).isEmpty()
                    +" displayed="+shownHearts());
                if (!p.isAlive() || p.tickCount>=ticksBeforeDeath || !p.getItemBySlot(EquipmentSlot.CHEST).isEmpty()
                        || shownHearts()!=0) throw new AssertionError("Stale veil after respawn");
                mc.stop();
            }
        }
    }
}
