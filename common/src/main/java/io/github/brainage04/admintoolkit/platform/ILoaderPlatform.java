package io.github.brainage04.admintoolkit.platform;

import java.nio.file.Path;

public interface ILoaderPlatform {
    Path configDirectory();

    void registerGameRules();

    void registerCommands();

    void registerServerLifecycle();
}
