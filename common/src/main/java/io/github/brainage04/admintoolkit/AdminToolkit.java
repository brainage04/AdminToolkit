package io.github.brainage04.admintoolkit;

import io.github.brainage04.admintoolkit.config.EnchantmentRankings;
import io.github.brainage04.admintoolkit.platform.ILoaderPlatform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AdminToolkit {
    public static final String MOD_ID = "admintoolkit";
    public static final String MOD_NAME = "AdminToolkit";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private AdminToolkit() {}

    public static void initialize(final ILoaderPlatform platform) {
        LOGGER.info("{} initialising...", MOD_NAME);
        EnchantmentRankings.initialize(platform.configDirectory());
        platform.registerGameRules();
        platform.registerCommands();
        platform.registerServerLifecycle();
        LOGGER.info("{} initialised.", MOD_NAME);
    }
}
