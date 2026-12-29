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
import io.github.brainage04.brainagelib.help.HelpPage;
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
        HelpPage.create(AdminToolkit.FEEDBACK, AdminToolkit.MOD_ID)
                .command("/nightvision", "toggle Night Vision if the server allows it")
                .operatorCommand(
                        "/kit starter [targets]",
                        "equip a starter kit",
                        "Use Tab after /kit to choose another kit.")
                .operatorCommand("/heal [targets]", "restore health and hunger")
                .operatorCommand("/fly [targets] [true|false]", "toggle or set flight")
                .operatorCommand("/more [targets]", "fill the held stack")
                .operatorCommand(
                        "/maxenchant [targets] [preferred...]",
                        "enchant the held item",
                        "List preferred enchantments after the targets to resolve conflicts.")
                .operatorCommand("/setupscoreboard", "show health, kills and deaths")
                .operatorCommand("/setupgamerules brainage", "apply the Brainage rules")
                .operatorCommand(
                        "/setupgamerules <survival|sandbox>", "apply a gameplay preset")
                .operatorCommand("/admintoolkit config", "show server settings")
                .register(dispatcher);
    }
}
