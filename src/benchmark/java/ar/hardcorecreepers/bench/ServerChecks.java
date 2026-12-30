package ar.hardcorecreepers.bench;

import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.neoforge.common.util.FakePlayer;

/** Integration checks against the assembled JAR. No direct dependency on its classes. */
final class ServerChecks {
    private final StringBuilder result = new StringBuilder("variant,base_hp,observed_hp\n");
    private FakePlayer inside, outside;

    boolean tick(ServerLevel level, int y, int tick, String[] types) throws IOException {
        if (tick == 0) {
            for (String type : types) damage(level, y, type);
            inside = observer(level, y, 32);
            outside = observer(level, y, 33);
            var cloud = new AreaEffectCloud(level, .5, y, .5);
            cloud.setWaitTime(0);
            cloud.setRadius(32);
            cloud.setDuration(600);
            cloud.addTag("hc4_cloud");
            if (!level.addFreshEntity(cloud)) throw new IllegalStateException("Missing test cloud");
        }
        if (tick == 5 && scented(inside)) throw new IllegalStateException("Gas arrived too soon");
        if (tick != 20) return false;
        if (!scented(inside) || scented(outside)) throw new IllegalStateException("Gas range at 32/33 blocks");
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

    private void damage(ServerLevel level, int y, String type) {
        var mob = new Creeper(EntityType.CREEPER, level);
        mob.moveTo(.5, y, .5);
        if (!level.addFreshEntity(mob)) throw new IllegalStateException("Missing test creeper");
        var server = level.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
            "execute as " + mob.getUUID() + " at @s run function hc4:variant/" + type);
        if (!mob.getTags().contains("hc4_" + type)) throw new IllegalStateException(type);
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
