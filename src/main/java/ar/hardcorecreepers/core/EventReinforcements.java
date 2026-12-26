package ar.hardcorecreepers.core;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

/** Limited surface reinforcements for active encounters only. */
final class EventReinforcements {
    private int nextAttempt;
    private long episode;

    void tick(MinecraftServer server, EventCalendar clock, VariantProfiles profiles, List<EventCalendar.Visitor> visitors) {
        var event = clock.current();
        boolean local = event == WorldEvent.SAND || event == WorldEvent.FOREST || event == WorldEvent.MIST
            || event == WorldEvent.VISITORS || event == WorldEvent.DEPTHS;
        if (!local && clock.combat() == null) return;
        var options = profiles.events.forEvent(event);
        if (!options.reinforcements.get()) return;
        if (local && visitors.stream().noneMatch(v -> clock.localAt(v.x(),v.y(),v.z()) == event)) return;
        if (episode != clock.serial()) {
            episode = clock.serial();
            // Leave time for the first practice circle before the first pursuit.
            nextAttempt = event==WorldEvent.STORM ? Math.min(13,1+clock.stormPhaseRemaining()/4) : 0;
        }
        var level = server.overworld();
        if (visitors.isEmpty() || --nextAttempt>0) return;
        boolean horizon = event == WorldEvent.HORIZON;
        if (horizon && !clock.horizonWave(options.interval.get())) return;
        boolean eternal = event == WorldEvent.STORM;
        nextAttempt = horizon ? 0 : options.intervalSeconds(profiles.balance, clock.stormPhase());
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) || level.getDifficulty() == Difficulty.PEACEFUL) return;
        if (eternal) {
            // Count only surface participants. Keep each player's share stable even
            // though the order of spawn attempts is randomized.
            visitors=visitors.stream().filter(v -> !EventActivity.cave(level,BlockPos.containing(v.x(),v.y(),v.z())))
                .sorted(java.util.Comparator.comparing(EventCalendar.Visitor::id)).toList();
            if(visitors.isEmpty()) return;
        }
        var census = level.getChunkSource().getLastSpawnState();
        // Regional encounters and the storm use a bounded local budget, independent of distant caves.
        if (horizon) {
            if (census==null) return;
            int capacity = MobCategory.MONSTER.getMaxInstancesPerChunk() * census.getSpawnableChunkCount() / 289
                - census.getMobCategoryCounts().getInt(MobCategory.MONSTER);
            if (capacity>0) horizonWave(level, clock, profiles, visitors, options.slots(0, visitors.size(), 0), capacity);
            return;
        }
        int start = level.random.nextInt(visitors.size());
        for (int i = 0; i < visitors.size(); i++) {
            int index=(start+i)%visitors.size();
            var v = visitors.get(index);
            if (local && clock.localAt(v.x(),v.y(),v.z()) != event) continue;
            var p = server.getPlayerList().getPlayer(v.id());
            int slots = options.slots(clock.stormPhase(), visitors.size(), index);
            if (p != null && reinforce(level, p, clock, profiles,slots) && !eternal) return;
        }
        if (local && options.interval.get()==0) nextAttempt=Math.min(3,nextAttempt);
    }

    static boolean allowRegionalSpawn(ServerLevel level,net.minecraft.world.entity.Mob mob,WorldEvent event) {
        if (!(mob instanceof Creeper)) return level.random.nextInt(3)==0;
        var pos=mob.blockPosition();
        if (event!=WorldEvent.DEPTHS && !surface(level,pos,true)) return false;
        for (var player:level.players()) {
            if (!player.isAlive() || player.isSpectator() || player.isCreative()
                || Math.abs(player.getBlockY()-pos.getY())>6 || !pos.closerThan(player.blockPosition(),48)
                || WorldEvents.localAt(level,player.blockPosition())!=event) continue;
            if (player.hasLineOfSight(mob)) return true;
            var path=mob.getNavigation().createPath(player.blockPosition(),1,52);
            if (path!=null && path.canReach()) return true;
        }
        return false;
    }

    static boolean nearSurface(ServerLevel level, BlockPos pos, int depth) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) - pos.getY() <= depth;
    }

    // PositionCheck can veto a natural spawn, never grant one. Leave existing mobs and spawners alone.
    static boolean allowHorizonSpawn(ServerLevel level, net.minecraft.world.entity.Mob mob, boolean combat,
                                    EventSettings.Options options) {
        boolean singularity = combat && mob instanceof Creeper;
        // The datapack may assign the variant after the omen has already turned into combat.
        if (mob instanceof Creeper && !nearSurface(level, mob.blockPosition(), options.maxDepth.get())) return false;
        if (!singularity && level.random.nextInt(4) != 0) return false;
        var player = level.getNearestPlayer(mob.getX(), mob.getY(), mob.getZ(), 132, true);
        if (player == null) return false;
        var box = player.getBoundingBox().inflate(128);
        if (singularity) {
            return level.getEntitiesOfClass(Creeper.class, box, c -> c.isAlive()
                && nearSurface(level,c.blockPosition(),options.maxDepth.get())).size() < options.slots(0,1,0);
        }
        return level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, box,
            other -> other.isAlive() && other.getType().getCategory() == MobCategory.MONSTER
                && !other.getTags().contains("hc4_singularidad")).size() < options.ordinaryLimit.get();
    }

    // Each group shares four attempts. Count a mob once even when several players see it.
    private void horizonWave(ServerLevel level, EventCalendar clock, VariantProfiles profiles,
                             List<EventCalendar.Visitor> visitors, int limit, int capacity) {
        var players = new java.util.ArrayList<ServerPlayer>();
        for (var v : visitors) {
            var p = level.getServer().getPlayerList().getPlayer(v.id());
            if (p != null) players.add(p);
        }
        java.util.Collections.shuffle(players, new java.util.Random(level.random.nextLong()));
        int depth = profiles.events.forEvent(WorldEvent.HORIZON).maxDepth.get();
        var counted = new java.util.HashSet<Creeper>();
        while (!players.isEmpty() && capacity > 0) {
            var group = new java.util.ArrayList<ServerPlayer>();
            group.add(players.removeLast());
            for (int i = 0; i < group.size(); i++) {
                var center = group.get(i);
                for (var it = players.iterator(); it.hasNext();) {
                    var other = it.next();
                    if (center.distanceToSqr(other) > 96 * 96) continue;
                    group.add(other);
                    it.remove();
                }
            }
            int free = limit;
            for (var p : group) {
                for (var c : level.getEntitiesOfClass(Creeper.class, p.getBoundingBox().inflate(96),
                        c -> c.isAlive() && c.getTags().contains("hc4_singularidad") && p.distanceToSqr(c) <= 96*96
                        && nearSurface(level,c.blockPosition(),depth))) {
                    if (counted.add(c)) free--;
                }
            }
            for (int i = 0; i < 4 && free > 0 && capacity > 0; i++) {
                if (reinforce(level, group.get(i % group.size()), clock, profiles, limit)) {
                    free--;
                    capacity--;
                }
            }
        }
    }

    // A nearby group shares terrain, but each Tempest consumes only one player's slot.
    private static boolean countsFor(ServerLevel level,Creeper c,ServerPlayer player) {
        var data=c.getPersistentData();
        if(data.hasUUID("hc5core:storm_owner")) {
            var owner=level.getPlayerByUUID(data.getUUID("hc5core:storm_owner"));
            if(owner!=null && owner.isAlive() && !owner.isCreative() && !owner.isSpectator()
                && owner.getBoundingBox().inflate(48,24,48).intersects(c.getBoundingBox())) return owner==player;
        }
        return level.getNearestPlayer(c.getX(),c.getY(),c.getZ(),74,true)==player;
    }

    private boolean reinforce(ServerLevel level, ServerPlayer player, EventCalendar clock, VariantProfiles profiles,int slots) {
        var box = player.getBoundingBox().inflate(48, 24, 48);
        boolean forest = clock.current() == WorldEvent.FOREST;
        boolean home = clock.current() == WorldEvent.VISITORS;
        boolean horizon = clock.current() == WorldEvent.HORIZON;
        boolean cave = clock.current() == WorldEvent.DEPTHS || horizon && EventActivity.cave(level, player.blockPosition());
        boolean eternal = clock.current() == WorldEvent.STORM;
        boolean regional=!clock.current().global();
        if (regional) box=player.getBoundingBox().inflate(48,6,48);
        if (cave) box = player.getBoundingBox().inflate(28, 7, 28);
        boolean canopy = regional || eternal || horizon;
        BlockPos anchor=player.blockPosition();
        if (home) {
            var ep=WorldEvents.get(level.getServer()).data.getCompound("episode");
            anchor=new BlockPos(ep.getInt("x"),ep.getInt("y"),ep.getInt("z"));
            if (!anchor.closerThan(player.blockPosition(),32) || !level.hasChunkAt(anchor)
                || !(level.getBlockState(anchor).getBlock() instanceof net.minecraft.world.level.block.BedBlock)) return false;
            box=new net.minecraft.world.phys.AABB(anchor).inflate(22,6,22);
            if (level.getEntitiesOfClass(Creeper.class,box,c->c.getTags().contains("hc4_fantasma")).size() >= (profiles.events.forEvent(WorldEvent.VISITORS).limit.get() == 0 ? 3 : slots)) return false;
        } else if (eternal) {
            if (level.getEntitiesOfClass(Creeper.class,box,c->c.isAlive() && c.getTags().contains("hc4_tempestad")
                    && (c.getPersistentData().getLong("hc5core:storm")==clock.serial()
                    || surface(level,c.blockPosition(),true)) && countsFor(level,c,player)).size()>=slots) return false;
        } else if (!cave && !surface(level,player.blockPosition(),canopy)) return false;
        if (regional) {
            int count=0;
            for (var c:level.getEntitiesOfClass(Creeper.class,box)) {
                if (!c.isAlive() || WorldEvents.localAt(level,c.blockPosition())!=clock.current()) continue;
                if ((cave || surface(level,c.blockPosition(),true)) && ++count>=slots) return false;
            }
        } else if (!eternal && !horizon && (level.getEntitiesOfClass(Creeper.class,box).size()>=slots
            || level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class,box).size()>=14)) return false;
        var rng = level.random;
        for (int n=0; n<(eternal?40:regional?48:12); n++) {
            double angle = rng.nextDouble()*Math.TAU;
            int radius = home || cave ? 12+rng.nextInt(10) : 25 + rng.nextInt(10);
            if (regional && !home && !cave) radius=25+rng.nextInt(14);
            if (regional && cave) radius=11+rng.nextInt(8);
            if (horizon) radius = 32 + rng.nextInt(33);
            if (eternal) radius=23+rng.nextInt(16);
            var column = anchor.offset((int)Math.round(radius*Math.cos(angle)), 0, (int)Math.round(radius*Math.sin(angle)));
            if (!level.hasChunkAt(column) || !level.getWorldBorder().isWithinBounds(column)) continue;
            var pos = cave ? caveFloor(level, column) : level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
            if (pos == null || horizon && !nearSurface(level,pos,profiles.events.forEvent(WorldEvent.HORIZON).maxDepth.get())
                || Math.abs(pos.getY()-player.getBlockY()) > (eternal || horizon ? 12 : regional ? 6 : 5) || !cave && !surface(level,pos,canopy)
                || !clock.current().global() && WorldEvents.localAt(level,pos) != clock.current()
                || !home && level.getBrightness(LightLayer.BLOCK, pos) > 0 || !level.getFluidState(pos).isEmpty()
                || !level.getBlockState(pos.below()).isValidSpawn(level, pos.below(), EntityType.CREEPER)
                || pos.closerThan(level.getSharedSpawnPos(), 24) || protectedArea(level, pos,home || cave || eternal || horizon)
                || horizon && level.getNearestPlayer(pos.getX()+.5,pos.getY(),pos.getZ()+.5,32,false)!=null
                || eternal && level.getNearestPlayer(pos.getX()+.5,pos.getY(),pos.getZ()+.5,21,false)!=null
                || home && Math.abs(pos.getY()-anchor.getY())>2) continue;
            var center = Vec3.atBottomCenterOf(pos);
            var creeper = new Creeper(EntityType.CREEPER, level);
            creeper.moveTo(center.x, center.y, center.z, rng.nextFloat()*360, 0);
            // PathfinderMob.checkSpawnRules rejects daylight via Monster's shadow preference.
            // Use an any-light default only for these attempts, retaining both NeoForge vetoes.
            if (!level.noCollision(creeper, regional ? creeper.getBoundingBox() : creeper.getBoundingBox().inflate(.3,0,.3).expandTowards(0,1.6,0))
                || !creeper.checkSpawnObstruction(level)
                || !EventHooks.checkSpawnPlacements(EntityType.CREEPER, level, MobSpawnType.EVENT, pos, rng,
                    net.minecraft.world.entity.monster.Monster.checkAnyLightMonsterSpawnRules(
                        EntityType.CREEPER, level, MobSpawnType.EVENT, pos, rng))) continue;
            var check = new MobSpawnEvent.PositionCheck(creeper, level, MobSpawnType.EVENT, null);
            if (NeoForge.EVENT_BUS.post(check).getResult() == MobSpawnEvent.PositionCheck.Result.FAIL) continue;
            var source = creeper.createCommandSourceStack();
            var odds = profiles.localChances(source, Progression.day(level.getScoreboard()), SpawnWeights.Context.at(source), false);
            double available = switch (clock.current()) {
                case FOREST -> odds[1] + odds[2];
                case MIST -> odds[7] + odds[4];
                case VISITORS -> odds[6];
                case DEPTHS -> odds[9] + odds[6];
                case SAND -> odds[3] + odds[5];
                default -> odds[8] + odds[10];
            };
            if (available <= 0) continue;
            String specific = horizon ? "singularidad" : home ? "fantasma" : eternal ? "tempestad" : null;
            if (clock.current() == WorldEvent.SAND) {
                specific = clock.sandReinforcement(odds[5]>0, odds[3]>0);
                if (specific == null) continue;
            } else if (forest) {
                specific = rng.nextDouble()*available < odds[1] ? "acechador" : "emboscador";
            } else if (cave && !horizon) {
                specific = rng.nextDouble()*available < odds[9] ? "flashbang" : "fantasma";
            } else if (clock.current() == WorldEvent.MIST) {
                specific = rng.nextDouble()*available < odds[7] ? "corruptor" : "cazador";
            }
            // A freshly constructed ground navigator cannot search until the valid floor is known.
            creeper.setOnGround(true);
            var path = creeper.getNavigation().createPath(player.blockPosition(), 1, horizon ? 72 : regional ? 48 : 40);
            if (path == null || !path.canReach() && (!(home || eternal || horizon) || path.getEndNode()==null
                || !path.getEndNode().asBlockPos().closerThan(player.blockPosition(),10))) continue;
            EventHooks.finalizeMobSpawn(creeper, level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
            if (creeper.isSpawnCancelled()) return false;
            creeper.getPersistentData().putLong("hc5core:" + clock.current().id(), clock.serial());
            if (eternal) creeper.getPersistentData().putUUID("hc5core:storm_owner",player.getUUID());
            if (!level.addFreshEntity(creeper)) return false;
            String spawn = specific == null ? "function hc4:roll"
                : "function hc4:variant/try_special with storage hc4:variant_profiles values." + specific;
            level.getServer().getCommands().performPrefixedCommand(source.withPermission(2).withSuppressedOutput(), spawn);
            if (!creeper.getTags().contains("hc4_managed") || specific != null && !creeper.getTags().contains("hc4_" + specific)) {
                creeper.discard();
                return false;
            }
            if (home) Visitors.mark(creeper,level);
            if (clock.current() == WorldEvent.SAND) clock.sandSpawned(specific);
            if (forest && creeper.getTags().contains("hc4_emboscador") && Core.tacticsEnabled(creeper))
                perch(level, creeper, pos, player);
            creeper.setTarget(player);
            return true;
        }
        return false;
    }

    private static boolean surface(ServerLevel level, BlockPos pos, boolean forest) {
        return level.canSeeSky(pos) || forest && level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            pos.getX(),pos.getZ()) <= pos.getY()+1;
    }

    // Keep the validated ground route if no safe natural branch faces the trail.
    private static void perch(ServerLevel level, Creeper mob, BlockPos ground, ServerPlayer player) {
        var toward = player.position().subtract(mob.position()).multiply(1,0,1).normalize();
        for (int n = 0; n<16; n++) {
            var column = ground.offset(n==0 ? 0 : level.random.nextInt(9)-4,0,n==0 ? 0 : level.random.nextInt(9)-4);
            if (!level.hasChunkAt(column)) continue;
            var top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING,column);
            if (Math.abs(top.getY()-player.getBlockY())>6 || top.getY()-ground.getY()<3 || top.getY()-ground.getY()>9 || !level.getWorldBorder().isWithinBounds(top)
                || WorldEvents.localAt(level,top) != WorldEvent.FOREST || protectedArea(level,top)
                || level.getBrightness(LightLayer.BLOCK,top)>0) continue;
            var leaf = level.getBlockState(top.below());
            if (!leaf.is(net.minecraft.tags.BlockTags.LEAVES) ||
                leaf.getOptionalValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT).orElse(false)) continue;
            var center = Vec3.atBottomCenterOf(top);
            var edge = BlockPos.containing(center.add(toward.scale(1.6)));
            if (!level.hasChunkAt(edge) || level.getHeight(Heightmap.Types.MOTION_BLOCKING,edge.getX(),edge.getZ())>top.getY()-2) continue;
            var original = mob.position();
            mob.setPos(center);
            if (mob.checkSpawnObstruction(level) && level.noCollision(mob)
                && EventHooks.checkSpawnPlacements(EntityType.CREEPER,level,MobSpawnType.EVENT,top,level.random,true)
                && NeoForge.EVENT_BUS.post(new MobSpawnEvent.PositionCheck(mob,level,MobSpawnType.EVENT,null)).getResult()
                    != MobSpawnEvent.PositionCheck.Result.FAIL) return;
            mob.setPos(original);
        }
    }

    private static BlockPos caveFloor(ServerLevel level, BlockPos column) {
        for (int step = 0; step <= 10; ++step) {
            var at = column.above(step % 2 == 0 ? step / 2 : -(step + 1) / 2);
            if (level.isEmptyBlock(at) && level.isEmptyBlock(at.above())
                && level.getBlockState(at.below()).isValidSpawn(level, at.below(), EntityType.CREEPER)) return at;
        }
        return null;
    }

    private static boolean protectedArea(ServerLevel level, BlockPos pos) {
        return protectedArea(level,pos,false);
    }

    private static boolean protectedArea(ServerLevel level, BlockPos pos,boolean home) {
        for (var other : level.players()) {
            if (!other.isSpectator() && pos.closerThan(other.blockPosition(), home ? 9 : 24)) return true;
            var bed = other.getRespawnPosition();
            if (bed != null && other.getRespawnDimension() == Level.OVERWORLD && pos.closerThan(bed, home ? 10 : 32)) {
                var ep=WorldEvents.get(level.getServer()).data.getCompound("episode");
                // The selector's forced spawn on bare ground isn't a player-built shelter.
                if (!ep.getBoolean("manualEncounter") || bed.getX()!=ep.getInt("x") || bed.getY()!=ep.getInt("y")
                    || bed.getZ()!=ep.getInt("z") || !level.hasChunkAt(bed)
                    || level.getBlockState(bed).getBlock() instanceof net.minecraft.world.level.block.BedBlock) return true;
            }
            var state = WorldEvents.get(level.getServer()).natural.player(other.getUUID());
            if (state.contains("bed") && BlockPos.of(state.getLong("bed")).closerThan(pos, home ? 10 : 32)) return true;
        }
        return false;
    }
}
