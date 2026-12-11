package ar.hardcorecreepers.core;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod("hc5core")
public final class Core {
    static final String SYSTEM = "hc4.sys";
    private static final ResourceLocation IMPROVED_MOBS_MODIFIER =
        ResourceLocation.fromNamespaceAndPath("improvedmobs", "attribute_modifiers");
    private final VariantProfiles profiles = new VariantProfiles();
    private final Progression progression = new Progression();
    private int profileRevision;

    public Core(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, profiles.spec, "hardcore-creepers-server.toml");
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(this::registerCommands);
        bus.addListener(this::start);
        bus.addListener(this::tick);
        bus.addListener(this::damage);
        bus.addListener(this::mount);
        bus.addListener(this::useItem);
        bus.addListener(this::equipmentChanged);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("hc5core_fits")
            .requires(source -> source.hasPermission(2))
            .then(Commands.argument("scale", DoubleArgumentType.doubleArg(0.0625, 4))
                .executes(context -> context.getSource().getEntity() instanceof Creeper creeper
                    && fits(creeper, DoubleArgumentType.getDouble(context, "scale")) ? 1 : 0))
            .then(Commands.literal("spawn")
                .then(Commands.argument("scale", DoubleArgumentType.doubleArg(0.0625, 4)).executes(context -> {
                    var source = context.getSource();
                    float scale = (float) DoubleArgumentType.getDouble(context, "scale");
                    var bounds = EntityType.CREEPER.getDimensions().scale(scale).makeBoundingBox(source.getPosition());
                    return source.getLevel().noBlockCollision(null, bounds) ? 1 : 0;
                }))));
    }

    private static boolean fits(Creeper creeper, double baseScale) {
        // Preview the attribute changes in profile/apply without resizing the live creeper.
        var scale = new AttributeInstance(Attributes.SCALE, attribute -> {});
        scale.replaceFrom(creeper.getAttribute(Attributes.SCALE));
        scale.removeModifier(IMPROVED_MOBS_MODIFIER);
        scale.setBaseValue(baseScale);
        var bounds = creeper.getType().getDimensions().scale((float) scale.getValue())
            .makeBoundingBox(creeper.position());
        return creeper.level().noBlockCollision(creeper, bounds);
    }

    private void start(ServerStartedEvent event) {
        profileRevision = profiles.publish(event.getServer());
        progression.start(event.getServer());
    }

    private void tick(ServerTickEvent.Pre event) {
        MinecraftServer server = event.getServer();
        if (server.getScoreboard().getObjective(SYSTEM) == null) return;
        write(server.getScoreboard(), "#core", 1);
        write(server.getScoreboard(), "#profile_revision", profileRevision);
        progression.update(server);
    }

    public static Creeper managedExplosion(DamageSource source) {
        if (source.is(DamageTypeTags.IS_EXPLOSION) && source.getEntity() instanceof Creeper creeper
            && creeper.getTags().contains("hc5_ready") && creeper.getTags().contains("hc4_managed")) {
            return creeper;
        }
        return null;
    }

    private void damage(LivingDamageEvent.Pre event) {
        Creeper creeper = managedExplosion(event.getSource());
        if (creeper == null || creeper.getServer() == null) return;
        var board = creeper.getServer().getScoreboard();
        int fallback = creeper.getTags().contains("hc4_normal") ? 150 : 100;
        int base = read(board, creeper, "hc5.base", fallback);
        int factor = creeper.getTags().contains("hc4_special") ? read(board, "#factor", 1000) : 1000;
        double multiplier = base * factor / 100000.0;
        event.setNewDamage((float) (event.getNewDamage() * multiplier));
    }

    private void mount(EntityMountEvent event) {
        if (event.isMounting() && !event.getEntityMounting().level().isClientSide()
            && (event.getEntityMounting() instanceof Creeper || event.getEntityBeingMounted() instanceof Creeper)) {
            event.setCanceled(true);
        }
    }

    private void useItem(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity() instanceof Creeper creeper && !creeper.level().isClientSide()) event.setCanceled(true);
    }

    private void equipmentChanged(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof Creeper creeper && !creeper.level().isClientSide() && !event.getTo().isEmpty()) {
            creeper.setItemSlot(event.getSlot(), ItemStack.EMPTY);
        }
    }

    static int read(Scoreboard board, String holder, int fallback) {
        return read(board, ScoreHolder.forNameOnly(holder), SYSTEM, fallback);
    }

    private static int read(Scoreboard board, ScoreHolder holder, String name, int fallback) {
        var objective = board.getObjective(name);
        if (objective == null) return fallback;
        var score = board.getPlayerScoreInfo(holder, objective);
        return score == null ? fallback : score.value();
    }

    static void write(Scoreboard board, String holder, int value) {
        var score = board.getOrCreatePlayerScore(ScoreHolder.forNameOnly(holder), board.getObjective(SYSTEM));
        if (score.get() != value) score.set(value);
    }
}
