package io.github.brainage04.admintoolkit;

import io.github.brainage04.admintoolkit.command.core.ModCommands;
import io.github.brainage04.admintoolkit.command.setup.SetupScoreboardCommand;
import io.github.brainage04.admintoolkit.config.AdminToolkitConfigManager;
import io.github.brainage04.brainagelib.feedback.ModFeedback;
import io.github.brainage04.brainagelib.help.ServerModHelpEntry;
import io.github.brainage04.brainagelib.help.ServerModHelpRegistry;
import io.github.brainage04.brainagelib.platform.IServerPlatform;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AdminToolkit {
    public static final String MOD_ID = "admintoolkit";
    public static final String MOD_NAME = "AdminToolkit";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final ModFeedback FEEDBACK = ModFeedback.create(MOD_NAME);

    private AdminToolkit() {}

    /** A name from the mod's en_us.json, for players without the mod too. */
    public static Component name(final String key) {
        return Component.translatableWithFallback(key, Language.getInstance().getOrDefault(key));
    }

    public static void initialize() {
        LOGGER.info("{} initializing...", MOD_NAME);
        final IServerPlatform platform = IServerPlatform.get();
        AdminToolkitConfigManager.initialize(platform.configDirectory());
        platform.onRegisterCommands(
                (dispatcher, buildContext, selection) ->
                        ModCommands.initialize(dispatcher, buildContext));
        platform.onPlayerJoined(SetupScoreboardCommand::initializeScores);
        ServerModHelpRegistry.register(
                new ServerModHelpEntry(
                        MOD_ID,
                        MOD_NAME,
                        "Adds kits, commands and gameplay settings for running a server.",
                        "/admintoolkit help",
                        "/admintoolkit config"));
        LOGGER.info("{} initialized.", MOD_NAME);
    }
}
