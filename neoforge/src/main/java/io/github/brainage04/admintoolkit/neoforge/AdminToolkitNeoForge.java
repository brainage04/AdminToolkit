package io.github.brainage04.admintoolkit.neoforge;

import io.github.brainage04.admintoolkit.AdminToolkit;
import net.neoforged.fml.common.Mod;

@Mod(AdminToolkit.MOD_ID)
public final class AdminToolkitNeoForge {
    public AdminToolkitNeoForge() {
        AdminToolkit.initialize();
    }
}
