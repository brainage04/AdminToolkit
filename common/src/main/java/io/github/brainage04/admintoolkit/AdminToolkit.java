package io.github.brainage04.admintoolkit;

import io.github.brainage04.admintoolkit.config.AdminToolkitConfigManager;
import io.github.brainage04.admintoolkit.platform.ILoaderPlatform;
import io.github.brainage04.brainagelib.help.ServerModHelpEntry;
import io.github.brainage04.brainagelib.help.ServerModHelpRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AdminToolkit {
    public static final String MOD_ID = "admintoolkit";
    public static final String MOD_NAME = "AdminToolkit";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private AdminToolkit() {}

    public static void initialize(final ILoaderPlatform platform) {
        LOGGER.info("{} initialising...", MOD_NAME);
        AdminToolkitConfigManager.initialize(platform.configDirectory());
        platform.registerCommands();
        ServerModHelpRegistry.register(
                new ServerModHelpEntry(
                        MOD_ID,
                        MOD_NAME,
                        "Operator commands for kits, healing, flight and enchanting, plus toggles"
                                + " for durability, item use, hunger, enchanting costs and cooldowns.",
                        "/admintoolkit help",
                        "/admintoolkit config"));
        LOGGER.info("{} initialised.", MOD_NAME);
    }
}
