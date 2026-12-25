package io.github.brainage04.admintoolkit.command.player;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.admintoolkit.command.core.PlayerTargets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class MoreCommand {
    private MoreCommand() {}

    public static void initialize(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(PlayerTargets.command("more", MoreCommand::execute));
    }

    private static int execute(
            final CommandSourceStack source, final Collection<ServerPlayer> targets)
            throws CommandSyntaxException {
        final List<ServerPlayer> filled = new ArrayList<>();
        for (ServerPlayer player : targets) {
            final ItemStack stack = player.getMainHandItem();
            if (!stack.isEmpty()) {
                stack.setCount(stack.getMaxStackSize());
                filled.add(player);
            }
        }
        if (filled.isEmpty()) {
            throw AdminToolkit.FEEDBACK.exception(source, "No target is holding an item");
        }
        PlayerTargets.sendSuccess(source, "Filled the held stack of", filled);
        return filled.size();
    }
}
