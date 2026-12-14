package io.github.brainage04.admintoolkit.config;

import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.brainagelib.storage.ConfigFile;
import io.github.brainage04.brainagelib.storage.JsonFile;
import java.nio.file.Path;

/// Owns `admintoolkit.json`. A file that fails to load keeps the values in effect and is not
/// overwritten until a later reload succeeds, and changes made meanwhile apply for the session
/// only.
public final class AdminToolkitConfigManager {
    public static final String FILE_NAME = "admintoolkit.json";

    private static volatile ConfigFile<AdminToolkitConfig> file;
    private static volatile Path directory;

    private AdminToolkitConfigManager() {}

    /// Returns whether the file was missing or loaded, so the caller can report a failed load.
    public static boolean initialize(final Path configDirectory) {
        final ConfigFile<AdminToolkitConfig> created =
                ConfigFile.builder(
                                configDirectory.resolve(FILE_NAME),
                                AdminToolkitConfigJson.GSON,
                                AdminToolkitConfig.class,
                                new AdminToolkitConfig(0, EnchantmentRankings.DEFAULTS))
                        .decoder(AdminToolkitConfigJson::decode)
                        .description("AdminToolkit configuration")
                        .logger(AdminToolkit.LOGGER)
                        .build();
        file = created;
        directory = configDirectory;
        final JsonFile.LoadResult<AdminToolkitConfig> result = created.loadOrCreate();
        return !result.failed();
    }

    public static Path directory() {
        return directory;
    }

    public static AdminToolkitConfig config() {
        return file.value();
    }

    public static boolean isEnabled(final EnumConfigToggle toggle) {
        return config().isEnabled(toggle);
    }

    /// Returns whether the change was saved. It applies at once either way.
    public static boolean set(final EnumConfigToggle toggle, final boolean enabled) {
        final ConfigFile<AdminToolkitConfig> current = file;
        current.value().set(toggle, enabled);
        return current.save();
    }

    /// Returns whether the change was saved. It applies at once either way.
    public static boolean setAll(final boolean enabled) {
        final ConfigFile<AdminToolkitConfig> current = file;
        current.value().setAll(enabled);
        return current.save();
    }

    /// Returns whether the file loaded. When it did not, the values in effect are unchanged.
    public static boolean reload() {
        return file.reload();
    }
}
