package io.github.brainage04.admintoolkit.command.setup;

import static net.minecraft.commands.Commands.literal;

import com.mojang.brigadier.CommandDispatcher;
import io.github.brainage04.admintoolkit.AdminToolkit;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public final class SetupScoreboardCommand {
    private static final String DIAMONDS = "admintoolkit.diamond_ore_mined";
    private static final Map<String, ObjectiveCriteria> COUNTERS =
            Map.of(
                    "Kills",
                    ObjectiveCriteria.KILL_COUNT_PLAYERS,
                    "Deaths",
                    ObjectiveCriteria.DEATH_COUNT,
                    DIAMONDS,
                    ObjectiveCriteria.DUMMY);

    private SetupScoreboardCommand() {}

    public static int execute(final CommandSourceStack source) {
        final ServerScoreboard scoreboard = source.getServer().getScoreboard();
        if (conflicts(scoreboard, "Health", ObjectiveCriteria.HEALTH, source)
                || conflicts(scoreboard, "Deaths", ObjectiveCriteria.DEATH_COUNT, source)
                || conflicts(scoreboard, "Kills", ObjectiveCriteria.KILL_COUNT_PLAYERS, source)) {
            return 0;
        }
        setupObjective(scoreboard, "Health", ObjectiveCriteria.HEALTH, DisplaySlot.BELOW_NAME);
        setupObjective(scoreboard, "Deaths", ObjectiveCriteria.DEATH_COUNT, DisplaySlot.LIST);
        setupObjective(
                scoreboard, "Kills", ObjectiveCriteria.KILL_COUNT_PLAYERS, DisplaySlot.SIDEBAR);
        AdminToolkit.FEEDBACK.success(source, "Scoreboard set up.", true);
        return 1;
    }

    static boolean setupBrainage(final CommandSourceStack source) {
        final ServerScoreboard board = source.getServer().getScoreboard();
        for (final Map.Entry<String, ObjectiveCriteria> entry : COUNTERS.entrySet()) {
            if (conflicts(board, entry.getKey(), entry.getValue(), source)) {
                return false;
            }
        }
        if (conflicts(board, "Health", ObjectiveCriteria.HEALTH, source)) {
            return false;
        }
        setupObjective(board, "Health", ObjectiveCriteria.HEALTH, DisplaySlot.LIST);
        board.getObjective("Health").setRenderType(ObjectiveCriteria.RenderType.INTEGER);
        setupObjective(board, "Deaths", ObjectiveCriteria.DEATH_COUNT, DisplaySlot.BELOW_NAME);
        setupObjective(board, "Kills", ObjectiveCriteria.KILL_COUNT_PLAYERS, DisplaySlot.SIDEBAR);
        setupObjective(board, DIAMONDS, ObjectiveCriteria.DUMMY, DisplaySlot.SIDEBAR);
        for (final ServerPlayer player : source.getServer().getPlayerList().getPlayers()) {
            initializeScores(player);
        }
        return true;
    }

    private static boolean conflicts(
            final ServerScoreboard board,
            final String name,
            final ObjectiveCriteria criterion,
            final CommandSourceStack source) {
        final Objective objective = board.getObjective(name);
        if (objective != null && objective.getCriteria() != criterion) {
            AdminToolkit.FEEDBACK.failure(
                    source,
                    Component.literal("Scoreboard objective ")
                            .append(objective.getFormattedDisplayName())
                            .append(" has a different criterion."));
            return true;
        }
        return false;
    }

    public static void initializeScores(final ServerPlayer player) {
        final ServerScoreboard board = player.level().getScoreboard();
        if (board.getObjective(DIAMONDS) == null) {
            return;
        }
        COUNTERS.forEach(
                (name, criterion) -> {
                    final Objective objective = board.getObjective(name);
                    if (objective != null
                            && objective.getCriteria() == criterion
                            && board.getPlayerScoreInfo(player, objective) == null) {
                        board.getOrCreatePlayerScore(player, objective).set(0);
                    }
                });
    }

    public static void countDiamondOre(final ServerPlayer player, final ItemStack tool) {
        final ServerScoreboard board = player.level().getScoreboard();
        final Objective objective = board.getObjective(DIAMONDS);
        if (objective != null
                && objective.getCriteria() == ObjectiveCriteria.DUMMY
                && EnchantmentHelper.getItemEnchantmentLevel(
                                player.registryAccess()
                                        .lookupOrThrow(Registries.ENCHANTMENT)
                                        .getOrThrow(Enchantments.SILK_TOUCH),
                                tool)
                        == 0) {
            board.getOrCreatePlayerScore(player, objective).increment();
        }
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
                            Component.literal(DIAMONDS.equals(name) ? "Diamond Ore Mined" : name),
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
