package ar.hardcorecreepers.core;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;
import static ar.hardcorecreepers.core.SandLab.*;

final class ForestSmoke {
    private static double baseY, startZ;
    private static volatile int revision;

    static void test(Minecraft mc,MinecraftServer s,int t) {
        var p=mc.player;
        switch(t) {
            case 8 -> capture(mc,"grove");
            case 150 -> capture(mc,"branch");
            case 162 -> capture(mc,"leap");
            case 260 -> capture(mc,"flank");
            case 470 -> s.execute(()->{
                var player=s.getPlayerList().getPlayers().getFirst();
                revision=Bestiary.snapshot(player).getCompound("events").getInt("revision");
                Bestiary.BOOK.get().use(player.serverLevel(),player,InteractionHand.MAIN_HAND);
            });
            case 482 -> press(mc,"hc5core.book.events");
            case 488,493 -> { if (mc.screen!=null) mc.screen.keyPressed(GLFW.GLFW_KEY_RIGHT,0,0); }
            case 497 -> {
                capture(mc,"forestBook");
                Bestiary.eventAction(WorldEvent.FOREST,37,revision,2);
            }
            case 504 -> {
                System.out.println("FORESTLAB skip rejected="+(Stride.rank(p)==0 && p.experienceLevel==40 && p.getInventory().countItem(Items.LAPIS_LAZULI)==128));
                press(mc,"hc5core.book.event.gear");
            }
            case 513 -> press(mc,"hc5core.book.event.gratis");
            case 519,541,561 -> press(mc,"hc5core.book.event.confirm");
            case 528 -> capture(mc,"stride");
            case 534 -> press(mc,"hc5core.book.event.upgrade",Component.translatable("enchantment.level.2"));
            case 554 -> press(mc,"hc5core.book.event.upgrade",Component.translatable("enchantment.level.3"));
            case 568 -> {
                mc.setScreen(null);
                s.execute(()-> {
                    var player=s.getPlayerList().getPlayers().getFirst();
                    System.out.println("FORESTLAB rank="+Stride.rank(player)+" levels="+player.experienceLevel+" lapis="+player.getInventory().countItem(Items.LAPIS_LAZULI));
                    player.connection.teleport(ForestGrove.X+.5,s.overworld().getMinBuildHeight()+4,-3.5,180,0);
                });
            }
            case 575 -> {
                baseY=p.getY();
                mc.options.keyShift.setDown(true);
                mc.options.keyUp.setDown(true);
            }
            case 597 -> {
                System.out.println("FORESTLAB sneak height="+(p.getY()-baseY)+" z="+p.getZ()+" step="+p.maxUpStep());
                mc.options.keyShift.setDown(false);
            }
            case 602 -> System.out.println("FORESTLAB step="+p.maxUpStep()+" height="+(p.getY()-baseY));
            case 605 -> {
                capture(mc,"strideWalk");
                mc.options.keyUp.setDown(false);
                s.execute(()->s.getPlayerList().getPlayers().getFirst().connection.teleport(ForestGrove.X+.5,s.overworld().getMinBuildHeight()+4,.5,0,0));
            }
            case 620 -> {
                mc.options.keyUp.setDown(true);
                mc.options.keySprint.setDown(true);
            }
            case 634 -> startZ=p.getZ();
            case 654 -> {
                System.out.println("FORESTLAB sprint="+p.isSprinting()+" blocks/s="+(p.getZ()-startZ));
                mc.options.keyUp.setDown(false);
                mc.options.keySprint.setDown(false);
            }
            case 670 -> capture(mc,"eventSelector");
            case 675 -> {
                if (mc.screen!=null) for (var child : mc.screen.children()) {
                    if (child instanceof net.minecraft.client.gui.components.Button b && b.getMessage().getString().equals(
                        Component.translatable("hc5core.events.sand").getString())) {
                        b.onPress();
                        break;
                    }
                }
            }
            case 820 -> s.execute(()->{
                var player=s.getPlayerList().getPlayers().getFirst();
                System.out.println("FORESTLAB switch="+WorldEvents.localAt(s.overworld(),player.blockPosition())+
                    " stride="+Stride.rank(player));
            });
            case 830 -> mc.stop();
        }
    }
}
