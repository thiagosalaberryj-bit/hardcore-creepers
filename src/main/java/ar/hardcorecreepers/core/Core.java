package ar.hardcorecreepers.core;

import net.minecraft.server.level.ServerLevel;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.ExplosionKnockbackEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod("hc5core")
public final class Core {
    static final String SYSTEM = "hc4.sys";
    private static final ResourceLocation IMPROVED_MOBS_MODIFIER =
        ResourceLocation.fromNamespaceAndPath("improvedmobs", "attribute_modifiers");
    private static final VariantProfiles profiles = new VariantProfiles();

    public static boolean visibleAdvancement(ResourceLocation id) {
        String prefix = "bestiary/goal_";
        if (!id.getNamespace().equals("hc5core") || !profiles.spec.isLoaded()) return true;
        if (id.getPath().startsWith("events/")) {
            var goal = EventGoal.find(id);
            if (goal == EventGoal.CHRONICLER) return EventGoal.chroniclerPossible(profiles);
            return goal == null || EventGoal.available(profiles).contains(goal.event);
        }
        if (!id.getPath().startsWith(prefix)) return true;
        String number = id.getPath().substring(prefix.length());
        if (!number.matches("[1-9][0-9]?")) return true;
        int goal = Integer.parseInt(number);
        return goal > GoalSettings.COUNT || profiles.roster().visible(goal);
    }

    private final Progression progression = new Progression(profiles);
    private volatile boolean profilesChanged;
    private int profileRevision, publishedPoints = -1;
    private boolean publishedDamage;
    private boolean setupPending;

    public Core(ModContainer container, IEventBus modBus) {
        Bestiary.register(modBus, profiles);
        Trophies.register(modBus);
        StormCore.register(modBus);
        Diploma.register(modBus);
        Collectibles.register(modBus);
        Flashbang.register(modBus);
        GForce.EFFECTS.register(modBus);
        CorruptorGas.registerContent(modBus);
        Singularity.SOUNDS.register(modBus);
        modBus.addListener(HunterAlert::register);
        modBus.addListener(CorruptorGas::register);
        modBus.addListener(StormFuseSync::register);
        modBus.addListener(GravityWave::register);
        modBus.addListener(ProfileMenu::register);
        CreeperBlast.register(modBus);
        container.registerConfig(ModConfig.Type.SERVER, profiles.spec, "hardcore-creepers-server.toml");
        container.registerConfig(ModConfig.Type.CLIENT, BlastPreferences.SPEC, "hardcore-creepers-client.toml");
        modBus.addListener(this::reload);
        var bus = NeoForge.EVENT_BUS;
        WorldEvents.register(bus, profiles);
        Wind.register(modBus, bus);
        SpectralVeil.register(bus);
        ToxicTrail.register(bus);
        bus.addListener(this::registerCommands);
        bus.addListener(this::start);
        bus.addListener(this::login);
        bus.addListener(StormFuseSync::tracking);
        bus.addListener(this::translateLegacyName);
        bus.addListener(this::tick);
        bus.addListener(this::damage);
        bus.addListener(Bulwark::block);
        bus.addListener(Bulwark::trades);
        bus.addListener(Bulwark::loot);
        bus.addListener(Kamikaze::trailTick);
        bus.addListener(CorruptorGas::tick);
        bus.addListener(CorruptorGas::effect);
        bus.addListener(CorruptorGas::damaged);
        bus.addListener(ScentTargetGoal::join);
        bus.addListener(this::drops);
        bus.addListener(this::mount);
        bus.addListener(this::useItem);
        bus.addListener(this::equipmentChanged);
        bus.addListener(this::detonate);
        bus.addListener(this::explosionKnockback);
    }

    static CombatSettings combat(Creeper creeper) {
        return profiles.combat(CreeperBlast.fromTags(creeper.getTags(), 1).variant());
    }

    static int shieldBlock(Creeper creeper) {
        return profiles.shieldBlock(CreeperBlast.Variant.of(creeper.getTags()));
    }

    public static boolean cancelable(Creeper creeper) {
        return combat(creeper).cancelable();
    }

    static boolean tacticsEnabled(Creeper creeper, CreeperBlast.Variant variant) {
        var tags = creeper.getTags();
        return tags.contains("hc5_ready") && !tags.contains("hc4_blast")
            && !tags.contains("hc5_classic_ai") && !creeper.isNoAi()
            && profiles.enhancedAI.get() && profiles.combat(variant).variantAI.get();
    }

    public static boolean sandBlast(ServerLevel level, Creeper creeper) {
        return Sandstorm.empowered(level, creeper);
    }

    public static boolean tacticsEnabled(Creeper creeper) {
        return tacticsEnabled(creeper, CreeperBlast.Variant.of(creeper.getTags()));
    }

    public static int stormChargeTicks() {
        return profiles.combat(CreeperBlast.Variant.TEMPESTAD).chargeIntervalSeconds.get() * 20;
    }

    public static CloudSpread.Range corruptorRange() {
        // Use the same radius as the lingering cloud, including migrated presets.
        var effects = profiles.combat(CreeperBlast.Variant.CORRUPTOR).toTag();
        profiles.balance.tune("corruptor", new net.minecraft.nbt.CompoundTag(), effects);
        return new CloudSpread.Range(effects.getInt("range"), effects.getInt("tunnelRange"));
    }

    static int hunterMemoryTicks() {
        return profiles.combat(CreeperBlast.Variant.CAZADOR).searchSeconds.get() * 20;
    }

    public static float coverPenetration(Creeper creeper) {
        return (float)(combat(creeper).penetration() * profiles.balance.penetration);
    }

    private void drops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Creeper creeper) || creeper.level().isClientSide()
            || !creeper.getTags().contains("hc5_ready") || creeper.getTags().contains("hc4_blast")
            || !(event.getSource().getEntity() instanceof Player)
            || !creeper.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;
        int extra = profiles.gunpowderBonus(CreeperBlast.fromTags(creeper.getTags(), 1).variant());
        if (extra == 0) return;
        var drop = new ItemEntity(creeper.level(), creeper.getX(), creeper.getY(), creeper.getZ(),
            new ItemStack(Items.GUNPOWDER, extra));
        drop.setDefaultPickUpDelay();
        event.getDrops().add(drop);
    }

    private static WorldEvent encounterAt(ServerLevel level, BlockPos pos) {
        var global = GlobalCombat.event(level);
        return global != null ? global : WorldEvents.localAt(level, pos);
    }

    private void detonate(ExplosionEvent.Detonate event) {
        var explosion = event.getExplosion();
        if (!(explosion.getDirectSourceEntity() instanceof Creeper creeper)
            || !creeper.getTags().contains("hc5_ready")) return;

        var settings = combat(creeper);
        var encounter = event.getLevel() instanceof ServerLevel level
            ? encounterAt(level, BlockPos.containing(explosion.center())) : null;
        // The event can only remove affected blocks. It never grants permission to break them.
        if (!settings.terrainDamage() || Visitors.protectedGhost(creeper)
            || !event.getLevel().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
            || encounter != null && profiles.events.forEvent(encounter).protectBlocks.get()) {
            event.getAffectedBlocks().clear();
        } else if (creeper.getTags().contains("hc4_acechador")) {
            event.getAffectedBlocks().removeIf(pos -> Vec3.atCenterOf(pos).distanceToSqr(explosion.center()) > 6.25);
        }
        if (creeper.getTags().contains("hc4_flashbang")) {
            Flashbang.detonate(event.getLevel(), explosion, settings, profiles.balance);
        }
    }

    private void explosionKnockback(ExplosionKnockbackEvent event) {
        if (!(event.getAffectedEntity() instanceof Player player) || !player.isAlive()
            || player.isSpectator() || player.getAbilities().flying
            || !(event.getExplosion().getDirectSourceEntity() instanceof Creeper creeper)
            || !creeper.getTags().contains("hc5_ready")) return;

        var tags = creeper.getTags();
        double multiplier = combat(creeper).knockback();
        double sideways;
        double vertical;
        if (tags.contains("hc4_singularidad")) {
            sideways = 3.6;
            vertical = .8;
        } else if (tags.contains("hc4_demoledor")) {
            sideways = 4.60;
            vertical = 1.30;
        } else if (tags.contains("hc4_tempestad")) {
            sideways = 3.90;
            vertical = 1.20;
        } else if (tags.contains("hc4_kamikaze")) {
            sideways = 2.70;
            vertical = 0.70;
        } else {
            if (multiplier != 1) event.setKnockbackVelocity(event.getKnockbackVelocity().scale(multiplier));
            return;
        }

        // The original impulse magnitude includes distance, cover and explosion resistance.
        Vec3 original = event.getKnockbackVelocity();
        double strength = original.length();
        if (strength == 0) return;
        // Use the player's feet so an explosion on the same floor pushes horizontally.
        Vec3 away = player.position().subtract(event.getExplosion().center()).normalize();
        event.setKnockbackVelocity(away.multiply(sideways, vertical, sideways).scale(strength * multiplier));
    }

    private static boolean mayChooseProfile(CommandSourceStack source) {
        return source.hasPermission(2) || source.getEntity() instanceof ServerPlayer player
            && source.getServer().isSingleplayerOwner(player.getGameProfile());
    }

    private LiteralArgumentBuilder<CommandSourceStack> profileCommand(String name) {
        var menu = Commands.literal(name).requires(Core::mayChooseProfile)
            .executes(ctx -> {
                ProfileMenu.open(ctx.getSource().getPlayerOrException(), profiles.balance);
                return 1;
            });
        for (Balance choice : Balance.values()) {
            menu.then(Commands.literal(choice.id()).executes(ctx -> {
                var source = ctx.getSource();
                choice.save(source.getServer());
                setupPending = false;
                profiles.balance = choice;
                syncProfiles(source.getServer(), true);
                source.sendSuccess(() -> Component.translatable("hc5core.profile.applied",
                    Component.translatable("hc5core.profile." + choice.id())), true);
                return 1;
            }));
        }
        return menu;
    }

    private void registerCommands(RegisterCommandsEvent event) {
        var dispatcher = event.getDispatcher();
        var root = Commands.literal("hc5").requires(Core::mayChooseProfile);
        root.then(profileCommand("perfil"));
        AdminCommands.register(root, dispatcher, profiles);
        dispatcher.register(root);
        // Legacy clients still submit this command from their profile screen.
        dispatcher.register(profileCommand("hc5_profile"));
        event.getDispatcher().register(Commands.literal("hc5core_sync")
            .requires(source -> source.hasPermission(2))
            .executes(ctx -> {
                syncProfiles(ctx.getSource().getServer(), false);
                return 1;
            }));
        event.getDispatcher().register(Commands.literal("hc5core_choose")
            .requires(source -> source.hasPermission(2))
            .executes(context -> profiles.choose(context.getSource())));
        event.getDispatcher().register(Commands.literal("hc5core_fits")
            .requires(source -> source.hasPermission(2))
            .then(Commands.argument("scale", DoubleArgumentType.doubleArg(0.0625, 4))
                .executes(context -> context.getSource().getEntity() instanceof Creeper creeper
                    && fits(creeper, DoubleArgumentType.getDouble(context, "scale")) ? 1 : 0)));
    }

    static boolean fits(Creeper creeper, double baseScale) {
        // Preview the attribute changes in profile/apply without resizing the live creeper.
        var scale = new AttributeInstance(Attributes.SCALE, attribute -> {});
        scale.replaceFrom(creeper.getAttribute(Attributes.SCALE));
        scale.removeModifier(IMPROVED_MOBS_MODIFIER);
        scale.setBaseValue(baseScale);
        var bounds = creeper.getType().getDimensions().scale((float) scale.getValue())
            .makeBoundingBox(creeper.position());
        return creeper.level().noBlockCollision(creeper, bounds);
    }

    private void reload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == profiles.spec) profilesChanged = true;
    }

    private void start(ServerStartedEvent event) {
        setupPending = Balance.needsSetup(event.getServer());
        profiles.balance = Balance.load(event.getServer());
        syncProfiles(event.getServer(), true);
        progression.start(event.getServer());
        WorldEvents.resume(event.getServer());
    }

    private void translateLegacyName(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof Creeper creeper)
            || !creeper.getTags().contains("hc5_ready") || !creeper.getTags().contains("hc4_managed")) return;
        var name = creeper.getCustomName();
        if (name == null || !name.getStyle().isBold() || !name.getSiblings().isEmpty()
            || !(name.getContents() instanceof net.minecraft.network.chat.contents.PlainTextContents)) return;
        String id = CreeperBlast.Variant.of(creeper.getTags()).getSerializedName();
        if (!id.equals("normal") && name.getString().equalsIgnoreCase(id)) {
            creeper.setCustomName(Component.translatable("hc5core.variant." + id).setStyle(name.getStyle()));
        }
    }

    private void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (setupPending && event.getEntity() instanceof ServerPlayer player
            && (player.server.isSingleplayerOwner(player.getGameProfile()) || player.hasPermissions(2))) {
            profiles.balance.save(player.server);
            setupPending = false;
            ProfileMenu.open(player, profiles.balance);
        }
    }

    private void tick(ServerTickEvent.Pre event) {
        MinecraftServer server = event.getServer();
        if (server.getScoreboard().getObjective(SYSTEM) == null) return;
        write(server.getScoreboard(), "#core", 1);
        progression.update(server);
        WorldEvents.tick(server, profiles);
        boolean force = profilesChanged;
        profilesChanged = false;
        if (force) {
            EventBook.invalidateQuotes();
            for (var player : server.getPlayerList().getPlayers()) EventGoal.sync(player, profiles);
        }
        syncProfiles(server, force);
    }

    private void syncProfiles(MinecraftServer server, boolean force) {
        var board = server.getScoreboard();
        int manual = read(board, "#override", -1);
        int points = manual >= 0 ? Math.min(250, manual)
            : Growth.points(Progression.day(board), profiles.balance.rate,
                Math.min(profiles.difficultyCap.get(), profiles.balance.cap));
        boolean damage = read(board, "#growth_damage", 1) == 1;
        if (force || points != publishedPoints || damage != publishedDamage) {
            profileRevision = profiles.publish(server, points, damage);
            publishedPoints = points;
            publishedDamage = damage;
        }
        if (board.getObjective(SYSTEM) != null) {
            write(board, "#d", points);
            write(board, "#profile_revision", profileRevision);
        }
    }

    public static Creeper managedExplosion(DamageSource source) {
        if (source.is(DamageTypeTags.IS_EXPLOSION) && source.getEntity() instanceof Creeper creeper
            && creeper.getTags().contains("hc5_ready") && creeper.getTags().contains("hc4_managed")) {
            return creeper;
        }
        return null;
    }

    public static float playerBlast(Creeper c, float power, double distance, float raw, float collapseBase) {
        var variant = CreeperBlast.Variant.of(c.getTags());
        boolean collapse = collapseBase > 0;
        if (profiles.balance == Balance.CUSTOM || variant == CreeperBlast.Variant.FLASHBANG
                || !c.getTags().contains("hc4_managed")) {
            return collapse ? GlobalCombat.blastDamage(raw, collapseBase, power) : raw;
        }
        var board = c.getServer().getScoreboard();
        int day = read(board, "#growth_damage", 1) == 1 ? Progression.day(board) : 1;
        return BlastCurves.damage(profiles, variant, day, power, distance, raw, collapse, power > collapseBase * 1.5f);
    }

    private void damage(LivingDamageEvent.Pre event) {
        Creeper creeper = managedExplosion(event.getSource());
        if (creeper == null || creeper.getServer() == null) return;
        var board = creeper.getServer().getScoreboard();
        int fallback = creeper.getTags().contains("hc4_normal") ? 150 : 100;
        int base = read(board, creeper, "hc5.base", fallback);
        double multiplier = base / 100.0;
        var variant = CreeperBlast.Variant.of(creeper.getTags());
        WorldEvent encounter = null;
        if (event.getEntity() instanceof ServerPlayer player)
            multiplier *= GlobalCombat.blastArmorFactor(GlobalCombat.blastLevels(player));
        if (creeper.level() instanceof net.minecraft.server.level.ServerLevel level
            && !creeper.getTags().contains("hc4_test") && !creeper.getTags().contains("hc5_ai_demo")) {
            encounter = encounterAt(level, creeper.blockPosition());
            if (encounter != null && encounter.variants().contains(variant.getSerializedName())) {
                multiplier *= profiles.events.forEvent(encounter).blastDamage.get();
            }
        }
        if (event.getEntity() instanceof ServerPlayer)
            multiplier *= BlastCurves.bonus(profiles.balance, variant, encounter);
        double damage = event.getNewDamage() * multiplier;
        event.setNewDamage(event.getEntity() instanceof ServerPlayer ? BlastCurves.finalHit(damage) : (float)damage);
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
