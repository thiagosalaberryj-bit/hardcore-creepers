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
final class AiLab {
    static void register(RegisterCommandsEvent event, VariantProfiles profiles) {
        var root = Commands.literal("hc5_ia").requires(s -> s.hasPermission(2)).executes(ctx -> {
            ServerPlayer player = ctx.getSource().getPlayerOrException();
            player.sendSystemMessage(Component.literal("IA · Prepará el laboratorio y dejá libre el lado +X. Probá en supervivencia.")
                .withStyle(ChatFormatting.GOLD));
            for (Variant v : Variant.values()) {
                String id = v.getSerializedName();
                player.sendSystemMessage(Component.literal(id + "  ")
                    .append(button("[Actual]", "/hc5_ia " + id + " actual", ChatFormatting.GREEN))
                    .append("  ").append(button("[1.3]", "/hc5_ia " + id + " clasica", ChatFormatting.GRAY))
                    .append(Component.literal("  " + hint(v)).withStyle(ChatFormatting.AQUA)));
            }
            player.sendSystemMessage(button("[Limpiar pruebas cercanas]", "/function hc4:lab/limpiar", ChatFormatting.YELLOW)
                .copy().append("  ").append(button("[Escenarios con bloques]", "/function hc5:lab/ia/escenarios", ChatFormatting.GOLD)));
            return 1;
        });
        for (Variant v : Variant.values()) {
            root.then(Commands.literal(v.getSerializedName())
                .then(Commands.literal("actual").executes(ctx -> spawn(ctx.getSource(), profiles, v, false)))
                .then(Commands.literal("clasica").executes(ctx -> spawn(ctx.getSource(), profiles, v, true))));
        }
        event.getDispatcher().register(root);
    }

    private static Component button(String label, String command, ChatFormatting color) {
        return Component.literal(label).withStyle(style -> style.withColor(color).withUnderlined(true)
            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
    }

    private static String hint(Variant v) {
        return switch (v) {
            case NORMAL -> "Dos juntos. Uno se abre.";
            case ACECHADOR -> "Mirá hacia +X. Busca tu flanco.";
            case EMBOSCADOR -> "Poné hojas al lado del punto +12. Se queda quieto hasta 3 s.";
            case DEMOLEDOR -> "Dejá que te vea y cerrá el paso con un muro alto. Se enciende si se atasca.";
            case CAZADOR -> "Asomate y escondete al ver el aviso rojo. Busca tu última posición durante "
                + Core.hunterMemoryTicks() / 20 + " s.";
            case KAMIKAZE -> "Mirá sus patas. El sonido y la estela de fuego marcan la embestida de 7 a 3 bloques.";
            case FANTASMA -> "Seguí las almas mientras está invisible. Cambia de lado.";
            case CORRUPTOR -> "Corré de costado. Apunta por delante de tu carrera.";
            case TEMPESTAD -> "Retrocedé en terreno abierto. Con cada carga puede saltar 5 bloques a un costado.";
            case FLASHBANG -> "Invocalo detrás del muro. Te detecta sin verte y prefiere jugadores en combate.";
        };
    }

    private static int spawn(CommandSourceStack source, VariantProfiles profiles, Variant v, boolean classic)
        throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        if (Core.read(source.getServer().getScoreboard(), "#lab", 0) != 1) {
            source.sendFailure(Component.literal("Primero usá /function hc5:lab/preparar en un mundo de pruebas."));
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
                source.sendFailure(Component.literal("Despejá la zona a 12 bloques hacia +X."));
                return 0;
            }
        }
        player.sendSystemMessage(Component.literal(hint(v)).withStyle(ChatFormatting.AQUA));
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
        player.sendSystemMessage(Component.literal(v.getSerializedName() + " · +12 X · "
            + (active ? "IA por variante" : "IA 1.3.0") + "  ")
            .append(button("[Limpiar]", "/function hc4:lab/limpiar", ChatFormatting.YELLOW)));
        if (v == Variant.DEMOLEDOR || v == Variant.CAZADOR) {
            player.sendSystemMessage(button("[Cerrar pasillo con piedra a +4 X]", "/function hc5:lab/ia/cerrar", ChatFormatting.GOLD));
        }
        return count;
    }
}
