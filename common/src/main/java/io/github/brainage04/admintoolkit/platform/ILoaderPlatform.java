package io.github.brainage04.admintoolkit.platform;

import java.nio.file.Path;

public interface ILoaderPlatform {
    Path configDirectory();

    void registerCommands();
}
