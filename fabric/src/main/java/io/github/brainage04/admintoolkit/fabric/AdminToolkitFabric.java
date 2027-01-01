package io.github.brainage04.admintoolkit.fabric;

import io.github.brainage04.admintoolkit.AdminToolkit;
import net.fabricmc.api.ModInitializer;

public final class AdminToolkitFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        AdminToolkit.initialize();
    }
}
