package io.github.brainage04.admintoolkit.command.player;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.admintoolkit.command.core.PlayerTargets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;

public final class FlyCommand {
    private FlyCommand() {}

    public static void initialize(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                PlayerTargets.command("fly", (source, targets) -> execute(source, targets, null))
                        .then(
                                Commands.argument(PlayerTargets.ARGUMENT, EntityArgument.players())
                                        .then(
                                                Commands.argument(
                                                                "enabled", BoolArgumentType.bool())
                                                        .executes(
                                                                context ->
                                                                        execute(
                                                                                context.getSource(),
                                                                                EntityArgument
                                                                                        .getPlayers(
                                                                                                context,
                                                                                                PlayerTargets
                                                                                                        .ARGUMENT),
                                                                                BoolArgumentType
                                                                                        .getBool(
                                                                                                context,
                                                                                                "enabled"))))));
    }

    private static int execute(
            final CommandSourceStack source,
            final Collection<ServerPlayer> targets,
            final Boolean enabled)
            throws CommandSyntaxException {
        final List<ServerPlayer> enabledFor = new ArrayList<>();
        final List<ServerPlayer> disabledFor = new ArrayList<>();
        for (ServerPlayer player : targets) {
            if (player.isCreative() || player.isSpectator()) {
                continue;
            }
            final Abilities abilities = player.getAbilities();
            final boolean mayFly = enabled == null ? !abilities.mayfly : enabled;
            abilities.mayfly = mayFly;
            if (!mayFly) {
                abilities.flying = false;
            }
            player.onUpdateAbilities();
            (mayFly ? enabledFor : disabledFor).add(player);
        }
        if (enabledFor.isEmpty() && disabledFor.isEmpty()) {
            throw AdminToolkit.FEEDBACK.exception(
                    source, "Flight can only be toggled for players in survival or adventure mode");
        }
        if (!enabledFor.isEmpty()) {
            PlayerTargets.sendSuccess(source, "Enabled flight for", enabledFor);
        }
        if (!disabledFor.isEmpty()) {
            PlayerTargets.sendSuccess(
                    enabledFor.isEmpty()
                            ? AdminToolkit.FEEDBACK
                            : AdminToolkit.FEEDBACK.withoutPrefix(),
                    source,
                    Component.literal("Disabled flight for"),
                    disabledFor);
        }
        return enabledFor.size() + disabledFor.size();
    }
}
