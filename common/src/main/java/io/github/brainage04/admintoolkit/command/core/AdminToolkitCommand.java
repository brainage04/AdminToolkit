package io.github.brainage04.admintoolkit.command.core;

import static net.minecraft.commands.Commands.literal;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.admintoolkit.config.AdminToolkitConfigManager;
import io.github.brainage04.admintoolkit.config.EnumConfigToggle;
import io.github.brainage04.brainagelib.feedback.ModFeedback;
import io.github.brainage04.brainagelib.help.HelpPage;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public final class AdminToolkitCommand {
    public static final String COMMAND_NAME = "admintoolkit";
    public static final ModFeedback FEEDBACK = ModFeedback.create(AdminToolkit.MOD_NAME);

    private static final String STATUS = "status";
    private static final String RANKINGS = "rankings";
    private static final HelpPage HELP =
            HelpPage.create(FEEDBACK, COMMAND_NAME)
                    .heading("Operator commands:")
                    .line("/maxenchant [targets] [preferred...] – max out the held item")
                    .line("/kit <netherite|ranged|elytra> [targets] – give an unbreakable kit")
                    .line("/heal [targets] – restore health, hunger and air")
                    .line("/fly [targets] [true|false] – toggle or set flight")
                    .line("/more [targets] – fill the held stack")
                    .line(
                            "/setupgamerules <survival|sandbox> – apply a preset of gamerules and toggles")
                    .line("/setupscoreboard – create the Health, Deaths and Kills objectives")
                    .line("/admintoolkit config [status] – show every setting")
                    .line("/admintoolkit config <setting> [status] – show one toggle")
                    .line(
                            "/admintoolkit config <setting> <enable|disable|toggle> – change a toggle")
                    .line("/admintoolkit config rankings – show the enchantment rankings")
                    .line("/admintoolkit config reload – re-read admintoolkit.json");

    private AdminToolkitCommand() {}

    public static void initialize(final CommandDispatcher<CommandSourceStack> dispatcher) {
        HELP.register(dispatcher);
        final LiteralArgumentBuilder<CommandSourceStack> config =
                literal("config")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(context -> showAll(context.getSource()))
                        .then(literal(STATUS).executes(context -> showAll(context.getSource())))
                        .then(literal("reload").executes(context -> reload(context.getSource())))
                        .then(
                                literal(RANKINGS)
                                        .executes(context -> showRankings(context.getSource()))
                                        .then(
                                                literal(STATUS)
                                                        .executes(
                                                                context ->
                                                                        showRankings(
                                                                                context
                                                                                        .getSource()))));
        for (EnumConfigToggle toggle : EnumConfigToggle.values()) {
            config.then(
                    literal(toggle.key())
                            .executes(context -> show(context.getSource(), toggle))
                            .then(
                                    literal(STATUS)
                                            .executes(context -> show(context.getSource(), toggle)))
                            .then(
                                    literal("enable")
                                            .executes(
                                                    context ->
                                                            set(context.getSource(), toggle, true)))
                            .then(
                                    literal("disable")
                                            .executes(
                                                    context ->
                                                            set(
                                                                    context.getSource(),
                                                                    toggle,
                                                                    false)))
                            .then(
                                    literal("toggle")
                                            .executes(
                                                    context ->
                                                            set(
                                                                    context.getSource(),
                                                                    toggle,
                                                                    !AdminToolkitConfigManager
                                                                            .isEnabled(toggle)))));
        }
        dispatcher.register(literal(COMMAND_NAME).then(config));
    }

    private static int showAll(final CommandSourceStack source) {
        final String loadFailure = AdminToolkitConfigManager.loadFailure();
        if (loadFailure != null) {
            FEEDBACK.failure(
                    source,
                    "%s. The values shown are the last loaded or default ones.",
                    loadFailure);
        }
        for (EnumConfigToggle toggle : EnumConfigToggle.values()) {
            show(source, toggle);
        }
        return showRankings(source);
    }

    private static int show(final CommandSourceStack source, final EnumConfigToggle toggle) {
        return FEEDBACK.neutral(
                source,
                "%s is %s (%s).",
                toggle.key(),
                state(AdminToolkitConfigManager.isEnabled(toggle)),
                toggle.description());
    }

    private static int showRankings(final CommandSourceStack source) {
        final List<List<String>> rankings =
                AdminToolkitConfigManager.config().enchantmentRankings();
        FEEDBACK.neutral(
                source,
                "enchantment_rankings: %s (edit %s, then run /admintoolkit config reload)",
                rankings.size() + (rankings.size() == 1 ? " ranking" : " rankings"),
                AdminToolkitConfigManager.FILE_NAME);
        for (List<String> ranking : rankings) {
            FEEDBACK.neutral(source, " - %s", String.join(" > ", ranking));
        }
        return 1;
    }

    private static int set(
            final CommandSourceStack source, final EnumConfigToggle toggle, final boolean enabled) {
        final String loadFailure = AdminToolkitConfigManager.loadFailure();
        if (!AdminToolkitConfigManager.set(toggle, enabled)) {
            if (loadFailure != null) {
                return FEEDBACK.failure(
                        source,
                        "%s is %s for this session only. %s, so the file was not overwritten.",
                        toggle.key(),
                        state(enabled),
                        loadFailure);
            }
            return FEEDBACK.failure(
                    source,
                    "%s is %s for this session, but %s could not be saved.",
                    toggle.key(),
                    state(enabled),
                    AdminToolkitConfigManager.FILE_NAME);
        }
        return FEEDBACK.success(source, "%s is now %s.", true, toggle.key(), state(enabled));
    }

    private static int reload(final CommandSourceStack source) {
        if (!AdminToolkitConfigManager.reload()) {
            return FEEDBACK.failure(
                    source,
                    "%s. The current settings were kept.",
                    AdminToolkitConfigManager.loadFailure());
        }
        return FEEDBACK.success(source, "Reloaded %s.", false, AdminToolkitConfigManager.FILE_NAME);
    }

    private static String state(final boolean enabled) {
        return enabled ? "enabled" : "disabled";
    }
}
