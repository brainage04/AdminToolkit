package io.github.brainage04.admintoolkit.forge;

import io.github.brainage04.admintoolkit.AdminToolkit;
import net.minecraftforge.fml.common.Mod;

@Mod(AdminToolkit.MOD_ID)
public final class AdminToolkitForge {
    public AdminToolkitForge() {
        AdminToolkit.initialize();
    }
}
