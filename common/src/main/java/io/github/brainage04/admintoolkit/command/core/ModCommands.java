package io.github.brainage04.admintoolkit.command.core;

import com.mojang.brigadier.CommandDispatcher;
import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.admintoolkit.command.player.FlyCommand;
import io.github.brainage04.admintoolkit.command.player.HealCommand;
import io.github.brainage04.admintoolkit.command.player.KitCommand;
import io.github.brainage04.admintoolkit.command.player.MaxEnchantCommand;
import io.github.brainage04.admintoolkit.command.player.MoreCommand;
import io.github.brainage04.admintoolkit.command.player.NightVisionCommand;
import io.github.brainage04.admintoolkit.command.setup.SetupGamerulesCommand;
import io.github.brainage04.admintoolkit.command.setup.SetupScoreboardCommand;
import io.github.brainage04.admintoolkit.config.AdminToolkitConfigManager;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public final class ModCommands {
    private ModCommands() {}

    public static void initialize(
            final CommandDispatcher<CommandSourceStack> dispatcher,
            final CommandBuildContext buildContext) {
        FlyCommand.initialize(dispatcher);
        HealCommand.initialize(dispatcher);
        KitCommand.initialize(dispatcher);
        MaxEnchantCommand.initialize(dispatcher, buildContext);
        MoreCommand.initialize(dispatcher);
        NightVisionCommand.initialize(dispatcher);
        dispatcher.register(
                Commands.literal(AdminToolkit.MOD_ID).then(AdminToolkitConfigManager.command()));
        SetupGamerulesCommand.initialize(dispatcher);
        SetupScoreboardCommand.initialize(dispatcher);
    }
}
