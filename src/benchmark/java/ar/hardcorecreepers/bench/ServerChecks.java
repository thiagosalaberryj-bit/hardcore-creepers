package ar.hardcorecreepers.bench;

import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.FakePlayer;

/** Integration checks against the assembled JAR. No direct dependency on its classes. */
final class ServerChecks {
    private final StringBuilder result = new StringBuilder("variant,base_hp,observed_hp\n");
    private FakePlayer inside, outside, elevated;
    private Creeper hunter, jumper;

    boolean tick(ServerLevel level, int y, int tick, String[] types) throws IOException {
        if (tick == 0) {
            for (String type : types) damage(level, y, type);
            inside = observer(level, y, 32);
            outside = observer(level, y, 33);
            hunter = EntityType.CREEPER.spawn(level, new BlockPos(-20, y, 0), MobSpawnType.NATURAL);
            var control = EntityType.ZOMBIE.spawn(level, new BlockPos(-30, y, 0), MobSpawnType.NATURAL);
            checkCompatibility(hunter);
            variant(level, hunter, "cazador");
            checkCompatibility(control);
            control.discard();
            jumper = EntityType.CREEPER.spawn(level, new BlockPos(32, y, -9), MobSpawnType.NATURAL);
            variant(level, jumper, "kamikaze");
            jumper.setTarget(inside);
            var cloud = new AreaEffectCloud(level, .5, y, .5);
            cloud.setWaitTime(0);
            cloud.setRadius(32);
            cloud.setDuration(600);
            cloud.addTag("hc4_cloud");
            if (!level.addFreshEntity(cloud)) throw new IllegalStateException("Missing test cloud");
        }
        if (tick == 5) {
            if (scented(inside)) throw new IllegalStateException("Gas arrived too soon");
            checkCompatibility(hunter);
            // Load the saved variant with a queued backpack from an earlier spawn.
            var saved = hunter.saveWithoutId(new CompoundTag());
            hunter.discard();
            hunter = new Creeper(EntityType.CREEPER, level);
            hunter.load(saved);
            if (ModList.get().isLoaded("sophisticatedbackpacks")) {
                var pending = new CompoundTag();
                pending.putBoolean("pendingBackpackAddition", true);
                hunter.getPersistentData().put("sophisticatedbackpacks", pending);
            }
            if (!level.addFreshEntity(hunter)) throw new IllegalStateException("Reload failed");
            level.setBlockAndUpdate(new BlockPos(-12, y + 9, 0), Blocks.STONE.defaultBlockState());
            elevated = observer(level, y + 10, -12);
            hunter.setTarget(elevated);
        }
        if (tick == 20 && (!scented(inside) || scented(outside))) throw new IllegalStateException("Gas range at 32/33 blocks");
        if (tick == 28) {
            checkCompatibility(jumper);
            if (jumper.getY() < y + 2) throw new IllegalStateException("Kamikaze did not jump");
            jumper.discard();
        }
        // Keep the target out of reach past Improved Mobs' 100 goal evaluations.
        if (tick > 5) {
            if (!hunter.isAlive() || !hunter.getTags().contains("hc4_cazador") || hunter.getY() > y + 1.5
                || hunter.isNoGravity() || hunter.isPassenger() || hunter.hasEffect(MobEffects.LEVITATION)
                || hunter.hasEffect(MobEffects.SLOW_FALLING)) throw new IllegalStateException("Unexpected hunter state at " + tick);
            if (hunter.getTarget() != elevated) hunter.setTarget(elevated);
        }
        if (tick != 365) return false;
        if (elevated.getY() < y + 9 || hunter.getTarget() != elevated)
            throw new IllegalStateException("Missing elevated target");
        checkCompatibility(hunter);
        System.out.println("HCbench spawn, reload, elevated target, zombie control and Kamikaze jump OK");
        System.out.println("HCbench gas and damage checks OK");
        Files.writeString(Path.of("checks.csv"), result);
        return true;
    }

    private static FakePlayer observer(ServerLevel level, int y, int x) {
        var player = ServerBenchmark.simulatedPlayer(level, new GameProfile(new UUID(2, x), "Observer" + x));
        player.moveTo(x + .5, y, .5);
        level.addNewPlayer(player);
        return player;
    }

    private static boolean scented(FakePlayer player) {
        var scent = ResourceLocation.parse("hc5core:scent");
        return player.getActiveEffects().stream().anyMatch(effect -> effect.getEffect().is(scent));
    }

    private static void checkCompatibility(Mob mob) {
        var mods = ModList.get();
        boolean zombie = mob instanceof Zombie;
        var goals = mob.goalSelector.getAvailableGoals().stream()
            .map(goal -> goal.getGoal().getClass().getName()).toList();
        for (String name : new String[]{"FlyRidingGoal", "WaterRidingGoal"}) {
            boolean present = goals.contains("io.github.flemmli97.improvedmobs.common.entities.ai." + name);
            if (present != (zombie && mods.isLoaded("improvedmobs")))
                throw new IllegalStateException(mob + " unexpected " + name + " status " + present);
        }
        var data = mob.getPersistentData().getCompound("sophisticatedbackpacks");
        if (data.getBoolean("spawnedWithBackpack") != (zombie && mods.isLoaded("sophisticatedbackpacks"))
            || data.getBoolean("pendingBackpackAddition") || (!zombie && (mob.isPassenger()
            || !mob.getItemBySlot(EquipmentSlot.CHEST).isEmpty())))
            throw new IllegalStateException(mob + " unexpected equipment or mount " + data);
    }

    private static void variant(ServerLevel level, Creeper mob, String type) {
        var server = level.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
            "execute as " + mob.getUUID() + " at @s run function hc4:variant/" + type);
        if (!mob.getTags().contains("hc4_" + type)) throw new IllegalStateException(type);
    }

    private void damage(ServerLevel level, int y, String type) {
        var mob = new Creeper(EntityType.CREEPER, level);
        mob.moveTo(.5, y, .5);
        if (!level.addFreshEntity(mob)) throw new IllegalStateException("Missing test creeper");
        variant(level, mob, type);
        checkCompatibility(mob);
        var server = level.getServer();
        var victim = new Cow(EntityType.COW, level);
        victim.moveTo(3.5, y, .5);
        if (!level.addFreshEntity(victim)) throw new IllegalStateException("Missing test victim");
        victim.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
        victim.setHealth(200);
        // Inject a fixed explosion hit to isolate post-armor multipliers from exposure and radius.
        victim.hurt(mob.damageSources().explosion(mob, mob), 10);
        float loss = 200 - victim.getHealth();
        int percent = server.getCommandStorage().get(ResourceLocation.parse("hc4:variant_profiles"))
            .getCompound("values").getCompound(type).getInt("damagePercent");
        if (percent <= 0 || Math.abs(loss - percent / 10f) > .001)
            throw new IllegalStateException(type + ": " + loss + " HP, expected " + percent / 10f);
        result.append(type).append(",10,").append(loss).append('\n');
        victim.discard();
        mob.discard();
    }
}
