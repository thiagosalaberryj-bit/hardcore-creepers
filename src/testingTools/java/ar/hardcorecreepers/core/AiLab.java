package ar.hardcorecreepers.core;

import ar.hardcorecreepers.core.CreeperBlast.Variant;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** A/B trials use the same profiles as the combat lab. Only the control gets an opt-out tag. */
@net.neoforged.fml.common.EventBusSubscriber(modid = "hc5core")
public final class AiLab {
    @net.neoforged.bus.api.SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        var scaleArg = com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(0.0625, 4);
        event.getDispatcher().register(Commands.literal("hc5lab_fits").requires(s -> s.hasPermission(2))
            .then(Commands.argument("scale", scaleArg).executes(context -> {
                var source = context.getSource();
                float scale = context.getArgument("scale", Double.class).floatValue();
                var bounds = EntityType.CREEPER.getDimensions().scale(scale).makeBoundingBox(source.getPosition());
                return source.getLevel().noBlockCollision(null, bounds) ? 1 : 0;
            })));
        var root = Commands.literal("hc5_ia").requires(s -> s.hasPermission(2)).executes(ctx -> {
            ServerPlayer player = ctx.getSource().getPlayerOrException();
            player.sendSystemMessage(Component.translatable("hc5core.ai.intro")
                .withStyle(ChatFormatting.GOLD));
            for (Variant v : Variant.values()) {
                String id = v.getSerializedName();
                player.sendSystemMessage(Component.translatable("hc5core.variant." + id).append("  ")
                    .append(button("current", "/hc5_ia " + id + " actual", ChatFormatting.GREEN))
                    .append("  ").append(button("classic", "/hc5_ia " + id + " clasica", ChatFormatting.GRAY))
                    .append(Component.literal("  ").append(hint(v)).withStyle(ChatFormatting.AQUA)));
            }
            player.sendSystemMessage(button("clear", "/function hc4:lab/limpiar", ChatFormatting.YELLOW)
                .copy().append("  ").append(button("scenarios", "/function hc5:lab/ia/escenarios", ChatFormatting.GOLD)));
            return 1;
        });
        for (Variant v : Variant.values()) {
            root.then(Commands.literal(v.getSerializedName())
                .then(Commands.literal("actual").executes(ctx -> spawn(ctx.getSource(), BestiaryGoals.settings(), v, false)))
                .then(Commands.literal("clasica").executes(ctx -> spawn(ctx.getSource(), BestiaryGoals.settings(), v, true))));
        }
        event.getDispatcher().register(root);
    }

    private static Component button(String label, String command, ChatFormatting color) {
        return Component.translatable("hc5core.ai." + label).withStyle(style -> style.withColor(color).withUnderlined(true)
            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
    }

    private static net.minecraft.network.chat.MutableComponent hint(Variant v) {
        String key = "hc5core.ai." + v.getSerializedName();
        return v == Variant.CAZADOR ? Component.translatable(key, Core.hunterMemoryTicks() / 20)
            : Component.translatable(key);
    }

    private static int spawn(CommandSourceStack source, VariantProfiles profiles, Variant v, boolean classic)
        throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        if (Core.read(source.getServer().getScoreboard(), "#lab", 0) != 1) {
            source.sendFailure(Component.translatable("hc5core.lab.prepareAI"));
            return 0;
        }
        var level = player.serverLevel();
        var commands = source.getServer().getCommands();
        int count = v == Variant.NORMAL ? 2 : 1;
        double scale = profiles.scale(v);
        Vec3 origin = player.position().add(12, 0, 0);
        for (int i = 0; i < count; i++) {
            Vec3 pos = origin.add(0, 0, i);
            var box = EntityType.CREEPER.getDimensions().scale((float)scale).makeBoundingBox(pos);
            if (!level.noCollision(null, box) || !level.getEntities(null, box).isEmpty()) {
                source.sendFailure(Component.translatable("hc5core.ai.space"));
                return 0;
            }
        }
        player.sendSystemMessage(hint(v).withStyle(ChatFormatting.AQUA));
        for (int i = 0; i < count; i++) {
            var creeper = EntityType.CREEPER.create(level);
            if (creeper == null) return 0;
            creeper.moveTo(origin.x, origin.y, origin.z + i, 90, 0);
            creeper.addTag("hc5_ai_demo");
            if (classic) creeper.addTag("hc5_classic_ai");
            if (!level.addFreshEntity(creeper)) return 0;
            commands.performPrefixedCommand(creeper.createCommandSourceStack().withPermission(2).withSuppressedOutput(),
                "function hc4:lab/init/" + v.getSerializedName());
        }
        boolean active = !classic && profiles.enhancedAI.get() && profiles.combat(v).variantAI.get();
        player.sendSystemMessage(Component.translatable(active ? "hc5core.ai.active" : "hc5core.ai.inactive",
            Component.translatable("hc5core.variant." + v.getSerializedName()))
            .append(button("remove", "/function hc4:lab/limpiar", ChatFormatting.YELLOW)));
        if (v == Variant.DEMOLEDOR || v == Variant.CAZADOR) {
            player.sendSystemMessage(button("close", "/function hc5:lab/ia/cerrar", ChatFormatting.GOLD));
        }
        return count;
    }
}
