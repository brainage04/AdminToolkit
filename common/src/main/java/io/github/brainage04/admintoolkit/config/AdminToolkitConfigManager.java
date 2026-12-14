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
    private static volatile String loadFailure;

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
        loadFailure = describe(result);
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
        return saved(current);
    }

    /// Returns whether the change was saved. It applies at once either way.
    public static boolean setAll(final boolean enabled) {
        final ConfigFile<AdminToolkitConfig> current = file;
        current.value().setAll(enabled);
        return saved(current);
    }

    private static boolean saved(final ConfigFile<AdminToolkitConfig> current) {
        final boolean saved = current.save();
        if (saved) {
            loadFailure = null;
        }
        return saved;
    }

    /// Re-reads the file, and recreates it with the defaults when it is missing. Returns whether
    /// the file loaded. When it did not, the values in effect are unchanged.
    public static boolean reload() {
        final JsonFile.LoadResult<AdminToolkitConfig> result = file.loadOrCreate();
        loadFailure = describe(result);
        return !result.failed();
    }

    /// Why the file could not be loaded, or null while it is loaded. The values in effect are then
    /// the defaults or the last loaded ones, and the file is not overwritten.
    public static String loadFailure() {
        return loadFailure;
    }

    private static String describe(final JsonFile.LoadResult<AdminToolkitConfig> result) {
        return result.failed()
                ? FILE_NAME + " could not be loaded: " + result.cause().getMessage()
                : null;
    }
}
