package io.github.brainage04.admintoolkit.neoforge;

import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.admintoolkit.command.core.ModCommands;
import io.github.brainage04.admintoolkit.platform.ILoaderPlatform;
import java.nio.file.Path;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@Mod(AdminToolkit.MOD_ID)
public final class AdminToolkitNeoForge implements ILoaderPlatform {
    public AdminToolkitNeoForge() {
        AdminToolkit.initialize(this);
    }

    @Override
    public Path configDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void registerCommands() {
        NeoForge.EVENT_BUS.addListener(
                (RegisterCommandsEvent event) ->
                        ModCommands.initialize(event.getDispatcher(), event.getBuildContext()));
    }
}
