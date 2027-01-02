package io.github.brainage04.admintoolkit.command.setup;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.admintoolkit.config.AdminToolkitConfigManager;
import io.github.brainage04.brainagelib.command.ConfigCommand;
import io.github.brainage04.brainagelib.platform.IServerPlatform;
import java.util.List;
import java.util.Locale;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;

public final class SetupGamerulesCommand {
    private static final int BRAINAGE_SLEEP_PERCENTAGE = 10;
    private static final List<GameRule<Boolean>> ENVIRONMENTAL_DAMAGE =
            List.of(
                    GameRules.FALL_DAMAGE,
                    GameRules.FIRE_DAMAGE,
                    GameRules.DROWNING_DAMAGE,
                    GameRules.FREEZE_DAMAGE);

    private enum EnumPreset {
        SURVIVAL(false),
        SANDBOX(true);

        private final boolean sandbox;

        EnumPreset(final boolean sandbox) {
            this.sandbox = sandbox;
        }

        String commandName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    private SetupGamerulesCommand() {}

    public static void initialize(final CommandDispatcher<CommandSourceStack> dispatcher) {
        final LiteralArgumentBuilder<CommandSourceStack> root =
                Commands.literal("setupgamerules")
                        .requires(
                                Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS));
        for (EnumPreset preset : EnumPreset.values()) {
            root.then(
                    Commands.literal(preset.commandName())
                            // These also change the settings file, like /admintoolkit config.
                            .requires(IServerPlatform.get().settingsPermission())
                            .executes(context -> execute(context.getSource(), preset)));
        }
        root.then(
                Commands.literal("brainage")
                        .executes(context -> applyBrainage(context.getSource())));
        dispatcher.register(root);
    }

    private static int applyBrainage(final CommandSourceStack source) {
        final MinecraftServer server = source.getServer();
        if (!SetupScoreboardCommand.setupBrainage(source)) {
            return 0;
        }
        server.setDifficulty(Difficulty.HARD, true);
        applyCommonRules(server);
        final GameRules rules = server.getGameRules();
        rules.set(GameRules.BLOCK_EXPLOSION_DROP_DECAY, false, server);
        rules.set(GameRules.ELYTRA_MOVEMENT_CHECK, false, server);
        rules.set(GameRules.PLAYER_MOVEMENT_CHECK, false, server);
        rules.set(GameRules.PLAYERS_SLEEPING_PERCENTAGE, BRAINAGE_SLEEP_PERCENTAGE, server);
        rules.set(GameRules.SPAWN_PHANTOMS, false, server);
        return AdminToolkit.FEEDBACK.success(
                source, "Applied the Brainage gamerules and scoreboard.", true);
    }

    private static void applyCommonRules(final MinecraftServer server) {
        final GameRules rules = server.getGameRules();
        rules.set(GameRules.MOB_GRIEFING, false, server);
        rules.set(GameRules.KEEP_INVENTORY, true, server);
        rules.set(GameRules.MOB_EXPLOSION_DROP_DECAY, false, server);
        rules.set(GameRules.LOCATOR_BAR, false, server);
        rules.set(GameRules.RESPAWN_RADIUS, 0, server);
    }

    private static int execute(final CommandSourceStack source, final EnumPreset preset)
            throws CommandSyntaxException {
        if (!ConfigCommand.mayChangeSettings(source)) {
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().create();
        }
        final MinecraftServer server = source.getServer();
        applyCommonRules(server);
        final GameRules rules = server.getGameRules();
        rules.set(GameRules.PLAYERS_SLEEPING_PERCENTAGE, 1, server);
        for (GameRule<Boolean> rule : ENVIRONMENTAL_DAMAGE) {
            rules.set(rule, !preset.sandbox, server);
        }
        final MutableComponent applied =
                Component.literal("Applied the ")
                        .append(AdminToolkit.name("preset.admintoolkit." + preset.commandName()));
        if (!AdminToolkitConfigManager.setAllVanilla(!preset.sandbox)) {
            return AdminToolkit.FEEDBACK.failure(
                    source,
                    applied.append(
                            " preset, but "
                                    + AdminToolkitConfigManager.FILE_NAME
                                    + " could not be saved, so its settings last for this session."));
        }
        return AdminToolkit.FEEDBACK.success(source, applied.append(" preset."), true);
    }
}
