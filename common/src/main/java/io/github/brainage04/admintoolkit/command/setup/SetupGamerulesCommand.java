package io.github.brainage04.admintoolkit.command.setup;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.brainage04.admintoolkit.command.core.AdminToolkitCommand;
import io.github.brainage04.admintoolkit.config.AdminToolkitConfigManager;
import java.util.List;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;

/// Both presets set every vanilla gamerule and AdminToolkit toggle they touch, so switching between
/// them is lossless. The gamerules belong to this world and the toggles are global.
public final class SetupGamerulesCommand {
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
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
        for (EnumPreset preset : EnumPreset.values()) {
            root.then(
                    Commands.literal(preset.commandName())
                            .executes(context -> execute(context.getSource(), preset)));
        }
        dispatcher.register(root);
    }

    private static int execute(final CommandSourceStack source, final EnumPreset preset) {
        final MinecraftServer server = source.getServer();
        final GameRules rules = server.getGameRules();
        rules.set(GameRules.MOB_GRIEFING, false, server);
        rules.set(GameRules.KEEP_INVENTORY, true, server);
        rules.set(GameRules.MOB_EXPLOSION_DROP_DECAY, false, server);
        rules.set(GameRules.LOCATOR_BAR, false, server);
        rules.set(GameRules.RESPAWN_RADIUS, 0, server);
        rules.set(GameRules.PLAYERS_SLEEPING_PERCENTAGE, 1, server);
        for (GameRule<Boolean> rule : ENVIRONMENTAL_DAMAGE) {
            rules.set(rule, !preset.sandbox, server);
        }
        final boolean saved = AdminToolkitConfigManager.setAll(preset.sandbox);
        if (!saved) {
            return AdminToolkitCommand.FEEDBACK.failure(
                    source,
                    "Applied the %s gamerule preset to this world and set every AdminToolkit toggle %s for this session, but %s could not be saved.",
                    preset.commandName(),
                    preset.sandbox ? "on" : "off",
                    AdminToolkitConfigManager.FILE_NAME);
        }
        return AdminToolkitCommand.FEEDBACK.success(
                source,
                "Applied the %s gamerule preset to this world and set every AdminToolkit toggle %s in %s for all worlds.",
                true,
                preset.commandName(),
                preset.sandbox ? "on" : "off",
                AdminToolkitConfigManager.FILE_NAME);
    }
}
