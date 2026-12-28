package ar.hardcorecreepers.core;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Only the new flat SandLab world can start this shortened combat rehearsal. */
@EventBusSubscriber(modid = "hc5core", value = Dist.CLIENT)
public final class GlobalLab {
    private static MinecraftServer server;
    private static int ticks, phases, hits;
    private static boolean pulled, damageChecked;
    private static Creeper field;
    static volatile boolean done;

    static void start(MinecraftServer s) {
        server = s;
        for (String command : new String[]{"time set 1452000", "gamerule doDaylightCycle true",
            "gamerule doMobSpawning false", "effect give @a minecraft:resistance infinite 4 true"})
            s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), command);
    }

    private static void episode(WorldEvent event, int duration) {
        var data = WorldEvents.get(server).data;
        var ep = new CompoundTag();
        ep.putLong("clock",server.overworld().getDayTime());
        ep.putString("type", event.id());
        ep.putInt("duration",duration);
        ep.putBoolean("globalCombat",true);
        ep.putBoolean("manualEncounter",true);
        data.putLong("serial",data.getLong("serial")+1);
        data.put("episode",ep);
    }

    private static Creeper spawn(String variant, double x, double z, boolean ignite) {
        var level = server.overworld();
        var c = new Creeper(EntityType.CREEPER,level);
        c.moveTo(x+.5,level.getMinBuildHeight()+4,z+.5,180,0);
        level.addFreshEntity(c);
        server.getCommands().performPrefixedCommand(c.createCommandSourceStack().withPermission(2).withSuppressedOutput(),
            "function hc4:variant/"+variant);
        if (variant.equals("tempestad")) c.setNoAi(true);
        if (ignite) c.ignite();
        return c;
    }

    @SubscribeEvent public static void hit(ExplosionEvent.Detonate e) {
        if (server == null || e.getLevel() != server.overworld()) return;
        var blast = e.getExplosion();
        if (blast.getDirectSourceEntity() != field) return;
        System.out.println("GLOBALLAB power="+blast.radius()+" charged="+Singularity.charged(field));
        if (blast.radius()==24 && Singularity.charged(field) || blast.radius()==7 && !Singularity.charged(field)) hits++;
    }

    @SubscribeEvent public static void damage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) {
        if (server == null || field == null || e.getSource().getEntity() != field || !Singularity.charged(field)
            || !(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p)) return;
        double exposed = net.minecraft.world.level.Explosion.getSeenPercent(field.position(),p);
        double impact = (1 - p.distanceTo(field)/48.0) * exposed;
        double normal = 1 + (impact*impact+impact)*49;
        System.out.println("GLOBALLAB raw="+e.getAmount()+" expected="+normal*1.5);
        damageChecked = Math.abs(e.getAmount()-normal*1.5)<.01;
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post e) {
        if (server == null || server != e.getServer()) return;
        var clock = WorldEvents.get(server).natural;
        var p = server.getPlayerList().getPlayers().getFirst();
        p.resetLastActionTime();
        switch (++ticks) {
            case 10 -> {
                episode(WorldEvent.COLLAPSE,30);
                field = spawn("singularidad",0,12,true);
            }
            case 20 -> spawn("tempestad",23,12,true);
            case 165 -> {
                episode(WorldEvent.HORIZON,30);
                int y=server.overworld().getMinBuildHeight()+4;
                // The desert fixture generates random cacti beyond block 15.
                for(int z=15;z<=25;z++) for(int dy=0;dy<3;dy++) {
                    var pos=new net.minecraft.core.BlockPos(0,y+dy,z);
                    if(server.overworld().getBlockState(pos).is(net.minecraft.world.level.block.Blocks.CACTUS))
                        server.overworld().removeBlock(pos,false);
                }
                p.connection.teleport(.5,y,.5,0,0);
                field = spawn("singularidad",0,24,true);
            }
            // Radius reaches 24 only at the end of the 100-tick fuse. Sample
            // inside the 38-tick collapse, before the explosion can move us.
            case 285 -> {
                pulled = p.getZ() > 1;
                System.out.println("GLOBALLAB horizon player Z="+p.getZ());
            }
            case 320 -> {
                episode(WorldEvent.STORM,40);
                p.connection.teleport(.5,server.overworld().getMinBuildHeight()+4,.5,0,0);
                spawn("tempestad",-4,0,false);
                spawn("tempestad",4,0,false);
            }
            case 1140 -> {
                boolean pass = phases==31 && hits==2 && pulled && damageChecked && clock.combat()==null;
                System.out.println("GLOBALLAB phases="+phases+" blasts="+hits+" end="+clock.combat()+" pass="+pass);
                if(!pass) throw new AssertionError("Global combat regression");
                done = true;
                server = null;
                return;
            }
        }
        if (clock.stormPhase()!=0) phases |= 1 << (clock.stormPhase()-1);
    }
}
