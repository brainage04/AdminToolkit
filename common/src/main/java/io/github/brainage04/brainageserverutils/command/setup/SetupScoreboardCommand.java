package io.github.brainage04.brainageserverutils.command.setup;

import static net.minecraft.commands.Commands.literal;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public final class SetupScoreboardCommand {
    private SetupScoreboardCommand() {}

    public static int execute(final CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("Setting up scoreboard..."), true);
        final ServerScoreboard scoreboard = source.getServer().getScoreboard();
        setupObjective(scoreboard, "Health", ObjectiveCriteria.HEALTH, DisplaySlot.BELOW_NAME);
        setupObjective(scoreboard, "Deaths", ObjectiveCriteria.DEATH_COUNT, DisplaySlot.LIST);
        setupObjective(
                scoreboard, "Kills", ObjectiveCriteria.KILL_COUNT_PLAYERS, DisplaySlot.SIDEBAR);
        source.sendSuccess(() -> Component.literal("Scoreboard set up."), true);
        return 1;
    }

    private static void setupObjective(
            final ServerScoreboard scoreboard,
            final String name,
            final ObjectiveCriteria criterion,
            final DisplaySlot displaySlot) {
        Objective objective = scoreboard.getObjective(name);
        if (objective == null) {
            objective =
                    scoreboard.addObjective(
                            name,
                            criterion,
                            Component.literal(name),
                            ObjectiveCriteria.RenderType.INTEGER,
                            true,
                            null);
        }
        scoreboard.setDisplayObjective(displaySlot, objective);
    }

    public static void initialize(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                literal("setupscoreboard")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(context -> execute(context.getSource())));
    }
}
