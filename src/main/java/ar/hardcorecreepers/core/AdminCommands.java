package ar.hardcorecreepers.core;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/** Profile selection has its own permission. Every sibling requires operator level two. */
final class AdminCommands {
    private AdminCommands() {}

    private static LiteralArgumentBuilder<CommandSourceStack> admin(String name) {
        return Commands.literal(name).requires(source -> source.hasPermission(2));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> action(String name, String path) {
        // The path is fixed here. Preserve the original source, position and permission level.
        return admin(name).executes(ctx -> {
            var source = ctx.getSource();
            source.getServer().getCommands().performPrefixedCommand(source, "function hc5:" + path);
            return 1;
        });
    }

    static void register(LiteralArgumentBuilder<CommandSourceStack> root,
                         CommandDispatcher<CommandSourceStack> dispatcher, VariantProfiles profiles) {
        root.then(action("estado", "estado")
            .then(action("detallado", "diagnostico"))
            .then(action("inspeccionar", "inspeccionar")));
        root.then(admin("aparicion").then(action("activar", "activar")).then(action("desactivar", "desactivar")));
        root.then(admin("dano").then(action("activar", "config/escalado_dano_on"))
            .then(action("desactivar", "config/escalado_dano_off")));
        root.then(admin("dificultad").then(action("auto", "auto")));
        root.then(admin("eventos").executes(ctx -> WorldEvents.status(ctx.getSource(), profiles))
            .then(admin("detener").executes(ctx -> WorldEvents.stop(ctx.getSource().getServer()))));
        dispatcher.register(admin("hc5_events")
            .then(admin("status").executes(ctx -> WorldEvents.status(ctx.getSource(), profiles)))
            .then(admin("stop").executes(ctx -> WorldEvents.stop(ctx.getSource().getServer()))));
    }
}
