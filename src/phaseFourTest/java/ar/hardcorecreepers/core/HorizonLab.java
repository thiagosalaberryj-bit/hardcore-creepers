package ar.hardcorecreepers.core;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.block.Blocks;
import static ar.hardcorecreepers.core.WorldEvent.HORIZON;

final class HorizonLab {
    static final int X = -512;
    static final boolean check = Boolean.getBoolean("hc5core.horizonCheck");
    private static boolean built;
    private static BlockPos recovery;
    private static final int FORCED_X = 96;
    private static BlockPos border;
    private static boolean moved,restored,small;
    private static int phases, spawns;
    private static double attack, reach, initialY, highestY;

    static void build(ServerLevel level) {
        if (built) return;
        built = true;
        var base = new BlockPos(X,level.getMinBuildHeight()+4,0);
        // Staggered cover and a covered gallery behind the starting position.
        for (int side : new int[]{-1,1}) {
            for (int z : new int[]{6,19,32}) {
                for (int x=3; x<9; x++) {
                    int height = x==8 ? 5 : x==3 ? 4 : 2;
                    for (int h=0; h<height; h++) level.setBlock(base.offset(x*side,h,z),
                        (h==height-1 ? Blocks.CHISELED_STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS).defaultBlockState(),2);
                }
                level.setBlock(base.offset(8*side,5,z),Blocks.LANTERN.defaultBlockState(),2);
            }
        }
        for (int x=-6;x<=6;x++) for (int z=-16; z<=-7; z++) for (int h=0;h<=5;h++) {
            if (Math.abs(x)==6 || z==-16 || h>=3)
                level.setBlock(base.offset(x,h,z), (h==5 ? Blocks.GRASS_BLOCK : Blocks.STONE).defaultBlockState(),2);
        }
        level.setBlock(base.offset(0,0,-15),Blocks.LANTERN.defaultBlockState(),2);
    }

    static void verify(MinecraftServer s, int t) {
        var p = s.overworld().players().getFirst();
        var clock = WorldEvents.get(s).natural;
        if (t == 24) {
            // The ring around a forced chunk ticks blocks but leaves entities paused.
            s.overworld().setChunkForced(FORCED_X,0,true);
            recovery=new BlockPos(X+10,s.overworld().getMinBuildHeight()+3,0);
            var level=s.overworld();
            level.setBlock(recovery,Blocks.STONE.defaultBlockState(),3);
            if (!RisingBlock.raise(level,recovery,2,clock.serial(),HorizonTimeline.LONG_HOLD) || level.getBlockState(recovery).is(Blocks.STONE))
                throw new AssertionError("Terrain did not lift");
            attack=p.entityInteractionRange();
            reach=p.blockInteractionRange();
            highestY=initialY=p.getY();
        }
        if (t==54) {
            var level=s.overworld();
            border=new BlockPos(16*(FORCED_X+1)+8,level.getMinBuildHeight()+3,8);
            level.setBlockAndUpdate(border,Blocks.ANDESITE.defaultBlockState());
            if (!RisingBlock.raise(level,border,2,clock.serial(),HorizonTimeline.LONG_HOLD))
                throw new AssertionError("Could not lift border block");
            var rocks=s.overworld().getEntitiesOfClass(RisingBlock.class,new net.minecraft.world.phys.AABB(recovery).inflate(.1,6,.1));
            moved=rocks.stream().anyMatch(r -> r.getY()>recovery.getY()+.8 && r.material().is(Blocks.STONE));
            rocks.forEach(net.minecraft.world.entity.Entity::discard); // simulate losing the moving entity
        }
        if (t==124) {
            restored=s.overworld().getBlockState(recovery).is(Blocks.STONE);
            System.out.println("HORIZON CHECK terrain moved="+moved+" recovered="+restored);
        }
        if (t==354) {
            var level=s.overworld();
            boolean ticking=level.getChunkSource().isPositionTicking(new net.minecraft.world.level.ChunkPos(border).toLong());
            boolean paused=!level.isPositionEntityTicking(border);
            var rocks=level.getEntitiesOfClass(RisingBlock.class,new net.minecraft.world.phys.AABB(border).expandTowards(0,10,0));
            System.out.println("HORIZON CHECK edge ticking="+ticking+" paused="+paused+" state="+level.getBlockState(border)
                +" carriers="+rocks.stream().map(e->e.tickCount).toList());
            level.setChunkForced(FORCED_X,0,false);
            if (!ticking || !paused || !rocks.isEmpty() || !level.getBlockState(border).is(Blocks.ANDESITE))
                throw new AssertionError("Terrain left reserved at simulation border");
        }
        if (clock.horizonPhase()==2 && !small) {
            var islands=s.overworld().getEntitiesOfClass(PulseIsland.class,p.getBoundingBox().inflate(38));
            if (!islands.isEmpty()) {
                if (islands.stream().anyMatch(i->i.height>9 || i.hold>160 ||
                    i.originals().keySet().stream().anyMatch(cell->!RisingBlock.reserved(s.overworld(),cell))))
                    throw new AssertionError("Invalid small island");
                small=true;
                System.out.println("HORIZON small islands="+islands.size());
            }
        }
        if (clock.horizonPhase()==2) highestY=Math.max(highestY,p.getY());
        if (clock.horizonPhase() > 0) {
            phases |= 1 << clock.horizonPhase();
            if (t%10==0) spawns = Math.max(spawns, p.serverLevel().getEntitiesOfClass(Creeper.class,
                p.getBoundingBox().inflate(96), c -> c.getPersistentData().contains("hc5core:horizon") &&
                c.getTags().contains("hc4_singularidad")).size());
        }
        if (t == 460) {
            // Return to a clear lane so the last well or pull cannot place the pickup behind a wall.
            p.connection.teleport(X+.5,s.overworld().getMinBuildHeight()+4,.5,0,0);
            p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            var history = clock.player(p.getUUID());
            System.out.println("HORIZON CHECK lift="+(highestY-initialY)+" phases="+phases+" wavesMax="+spawns+" won="+history.getInt("learned_horizon")
                +" sleep="+clock.blocksSleep(0,0,0)+" painting="+EventBook.pictures(history,HORIZON));
            System.out.println("HORIZON CHECK relic="+StormCore.claim(p,history,0,HORIZON)+" duplicate="+StormCore.claim(p,history,0,HORIZON));
            var chest = p.getInventory().getItem(38).copy();
            var registry = p.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
            var enchantment = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENCHANTMENT,
                net.minecraft.resources.ResourceLocation.parse("hc5core:dominio_gravitatorio"));
            chest.enchant(registry.getOrThrow(enchantment),3);
            chest.enchant(registry.getOrThrow(net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.ENCHANTMENT,
                net.minecraft.resources.ResourceLocation.parse("hc5core:velo_espectral"))),3);
            p.getInventory().setItem(38,chest);
        }
        if (t == 467) {
            var goals = BestiaryGoals.snapshot(p);
            var advancement = s.getAdvancements().get(net.minecraft.resources.ResourceLocation.parse("hc5core:events/horizon"));
            if (!goals.getCompound("50").contains("day") || goals.getCompound("50").getBoolean("paid")
                || goals.contains("58") || goals.contains("59") || goals.contains("60")
                || Integer.bitCount(goals.getInt("eventMask")) != EventGoal.values().length
                || advancement == null || !p.getAdvancements().getOrStartProgress(advancement).isDone())
                throw new AssertionError("Missing event goals or secret disclosure");
            Bestiary.BOOK.get().use(p.serverLevel(),p,net.minecraft.world.InteractionHand.MAIN_HAND);
        }
        if (t == 529) {
            var profiles = BestiaryGoals.settings();
            var history = clock.player(p.getUUID());
            var pages = Bestiary.snapshot(p);
            int id = HORIZON.ordinal();
            boolean paid = pages.getCompound("goals").getCompound("50").getBoolean("paid")
                && pages.getCompound("events").getCompound("horizon").getBoolean("claimed");
            boolean duplicate = EventBook.submit(p, profiles, id, -1, 0, 0) || BestiaryGoals.claim(p, 50, false);
            boolean picture = EventBook.submit(p, profiles, id, -2, 0, 0);
            boolean early = EventBook.submit(p, profiles, id, -5, 0, 0);
            history.putLong("pictureAfter_horizon", s.overworld().getDayTime());
            boolean carried = EventBook.submit(p, profiles, id, -5, 0, 0);
            int slot = p.getInventory().findSlotMatchingItem(Collectibles.landscape(HORIZON));
            if (slot >= 0) p.getInventory().removeItem(slot, 1);
            boolean replaced = EventBook.submit(p, profiles, id, -5, 0, 0);
            System.out.println("EVENT GOALS paid="+paid+" duplicate="+duplicate+" painting="+picture
                +" early="+early+" carried="+carried+" replaced="+replaced);
            if (!paid || duplicate || !picture || early || carried || !replaced) throw new AssertionError("Event book");
        }
        if (t == 490) {
            var loot = new net.minecraft.world.entity.item.ItemEntity(p.serverLevel(), p.getX()+5, p.getY(),p.getZ(),
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD));
            loot.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            p.serverLevel().addFreshEntity(loot);
            System.out.println("HORIZON CHECK reach="+(p.blockInteractionRange()-reach)+" attack="+(p.entityInteractionRange()-attack));
        }
        if (t == 540) {
            // Same tick, flat lane, same target. No walking or other pulls between samples.
            var probe=new Creeper(net.minecraft.world.entity.EntityType.CREEPER,p.serverLevel());
            probe.moveTo(p.getX()+8.1,p.getY(),p.getZ(),90,0);
            p.serverLevel().addFreshEntity(probe);
            s.getCommands().performPrefixedCommand(probe.createCommandSourceStack().withPermission(2)
                .withSuppressedOutput(),"function hc4:variant/singularidad");
            probe.setTarget(p);
            Singularity.tick(probe,p.serverLevel(),0,100);
            boolean outside=probe.getSwellDir()>0;
            probe.moveTo(p.getX()+8,p.getY(),p.getZ(),90,0);
            Singularity.tick(probe,p.serverLevel(),0,100);
            boolean inside=probe.getSwellDir()>0;
            System.out.println("HORIZON CHECK proximity 8.1="+outside+" 8="+inside+" event="+clock.current());
            if (!small) throw new AssertionError("Missing Horizon islands");
            if (!p.hasEffect(GForce.EFFECT)) throw new AssertionError("No G-force");
            p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            p.jumpFromGround();
            if (p.getDeltaMovement().y>0) throw new AssertionError("Jump during G-force");
            var wall=p.blockPosition().offset(2,1,0);
            var original=p.serverLevel().getBlockState(wall);
            p.serverLevel().setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
            probe.moveTo(p.getX()+4,p.getY()+.5,p.getZ(),90,0);
            probe.ignite();
            if (probe.hasLineOfSight(p)) throw new AssertionError("Invalid cover fixture");
            Singularity.tick(probe,p.serverLevel(),40,100);
            if (p.getDeltaMovement().x<=0) throw new AssertionError("No force through cover");
            p.serverLevel().setBlockAndUpdate(wall,original);
            probe.moveTo(p.getX(),p.getY()+4,p.getZ(),90,0);
            Singularity.tick(probe,p.serverLevel(),41,100);
            if (p.getDeltaMovement().y<=0) throw new AssertionError("No vertical attraction");
            p.removeEffect(GForce.EFFECT);
            p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            p.jumpFromGround();
            if (p.getDeltaMovement().y<=0) throw new AssertionError("Jump not restored");
            System.out.println("HORIZON G-force, wall and vertical attraction OK");
            probe.discard();
            if (outside || !inside) throw new AssertionError("Singularidad proximity threshold");
            boolean collected = p.getInventory().countItem(net.minecraft.world.item.Items.EMERALD) == 1;
            float veil=clock.player(p.getUUID()).getFloat("veilHealth");
            System.out.println("HORIZON CHECK magnet="+collected+" veil="+veil+" sky="+ar.hardcorecreepers.core.client.HorizonSky.opacity());
            if (veil!=10) throw new AssertionError("Veil and Gravity Mastery on same chestplate");
            if (!moved || !restored || !collected || highestY-initialY<.5 || phases != 30 || spawns < 1 || spawns > 8 || clock.current() != null
                    || p.entityInteractionRange() != attack || p.blockInteractionRange() != reach+3
                    || clock.player(p.getUUID()).getInt("learned_horizon") != 1)
                throw new AssertionError("Horizon lift="+(highestY-initialY)+" phases="+phases+" spawns="+spawns+" current="+clock.current()
                    +" attack="+(p.entityInteractionRange()-attack)+" reach="+(p.blockInteractionRange()-reach)
                    +" learned="+clock.player(p.getUUID()).getInt("learned_horizon")+" magnet="+collected+" pos="+p.position());
        }
    }
}
