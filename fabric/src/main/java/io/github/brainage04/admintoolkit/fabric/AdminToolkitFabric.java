package io.github.brainage04.admintoolkit.fabric;

import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.admintoolkit.command.core.ModCommands;
import io.github.brainage04.admintoolkit.platform.ILoaderPlatform;
import java.nio.file.Path;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;

public final class AdminToolkitFabric implements ModInitializer, ILoaderPlatform {
    @Override
    public void onInitialize() {
        AdminToolkit.initialize(this);
    }

    @Override
    public Path configDirectory() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public void registerCommands() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, buildContext, environment) ->
                        ModCommands.initialize(dispatcher, buildContext));
    }
}
