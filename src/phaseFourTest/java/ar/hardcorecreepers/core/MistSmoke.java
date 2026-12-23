package ar.hardcorecreepers.core;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import static ar.hardcorecreepers.core.SandLab.*;

final class MistSmoke {
    private static Creeper first,second;
    private static int leaks;
    static void test(Minecraft mc,MinecraftServer s,int t) {
        if (t==178) capture(mc,"mist");
        if (t==210) capture(mc,"mistLeak");
        if (t==547) capture(mc,"toxicTrail");
        if (t==670) { mc.stop(); return; }
        s.execute(()->{
            var p=s.getPlayerList().getPlayers().getFirst();
            var level=s.overworld();
            if (t>=120 && t<420 && t%5==0) {
                var clouds=level.getEntitiesOfClass(AreaEffectCloud.class,p.getBoundingBox().inflate(32),
                    c->c.getTags().contains("hc5core_leak"));
                leaks=Math.max(leaks,clouds.size());
                if (t==145) System.out.println("MISTLAB natural="+WorldEvents.localAt(level,p.blockPosition())+" reinforcements="+
                    level.getEntitiesOfClass(Creeper.class,p.getBoundingBox().inflate(48),c->c.getPersistentData().contains("hc5core:mist")).size());
                if (t==230) System.out.println("MISTLAB scent="+p.hasEffect(CorruptorGas.SCENT)+" prey="+
                    level.getEntitiesOfClass(Creeper.class,p.getBoundingBox().inflate(48),c->CorruptorGas.prey(c,p)).size());
            }
            if (t==470) {
                p.connection.teleport(MistMarsh.X+.5,level.getMinBuildHeight()+4,.5,0,0);
                command(s,"attribute @p minecraft:generic.max_health base set 20");
                System.out.println("MISTLAB leaks="+leaks+" learned="+WorldEvents.get(s).natural.player(p.getUUID()).getInt("learned_mist"));
                command(s,"effect clear @a");
                var book=Bestiary.snapshot(p).getCompound("events");
                System.out.println("MISTLAB price="+book.getCompound("mist").getCompound("slot1"));
                mc.execute(()->Bestiary.eventAction(WorldEvent.MIST,1,book.getInt("revision"),0));
            }
            if (t==480 || t==490) {
                int rev=Bestiary.snapshot(p).getCompound("events").getInt("revision");
                mc.execute(()->Bestiary.eventAction(WorldEvent.MIST,1,rev,t==480?1:2));
            }
            if (t==500) {
                mc.execute(()->mc.setScreen(null));
                System.out.println("MISTLAB result="+Bestiary.snapshot(p).getCompound("events").getCompound("mist"));
                mc.execute(()->mc.player.getInventory().selected=1);
                first=EventLab.example(s,"corruptor",0,0,2);
                // A Hunter applies Weakness in melee range even with vanilla AI turned off.
                second=EventLab.example(s,"normal",1,0,2);
                if (first==null || second==null) { System.out.println("MISTLAB FAILED targets"); return; }
                first.setNoAi(true); second.setNoAi(true);
            }
            if (first==null || second==null) return;
            if (t==526) {
                System.out.println("MISTLAB attack="+p.getAttackStrengthScale(.5f)+" item="+p.getMainHandItem()+" damage="+p.getAttributeValue(Attributes.ATTACK_DAMAGE)+" hp="+first.getHealth());
                p.attack(first);
                System.out.println("MISTLAB hit="+first.getHealth()+" remaining="+(p.getPersistentData().getLong("hc5core:trailReady")-level.getGameTime()));
                first.setDeltaMovement(0,0,0);
                second.setDeltaMovement(0,0,0);
            }
            if (t==528 || t==555 || t==612 || t==660)
                System.out.println("MISTLAB t="+t+" hp="+first.getHealth()+" neighbor="+second.getHealth()+" slow="+
                    first.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(net.minecraft.resources.ResourceLocation.parse("hc5core:estela_toxica")));
        });
    }
}
