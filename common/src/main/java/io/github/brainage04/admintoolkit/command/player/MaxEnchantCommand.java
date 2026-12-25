package io.github.brainage04.admintoolkit.command.player;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.admintoolkit.command.core.PlayerTargets;
import io.github.brainage04.admintoolkit.config.AdminToolkitConfigManager;
import io.github.brainage04.admintoolkit.enchantment.MaxEnchantment;
import io.github.brainage04.brainagelib.feedback.AnswerRows;
import io.github.brainage04.brainagelib.feedback.ModFeedback;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public final class MaxEnchantCommand {
    private static final int MAX_PREFERENCES = 8;
    private static final SimpleCommandExceptionType NOTHING_ENCHANTED =
            // Always follows a line that says why, which names the mod.
            new SimpleCommandExceptionType(Component.literal("No held item could be enchanted"));

    private MaxEnchantCommand() {}

    public static void initialize(
            final CommandDispatcher<CommandSourceStack> dispatcher,
            final CommandBuildContext buildContext) {
        RequiredArgumentBuilder<CommandSourceStack, ?> preferences = null;
        for (int count = MAX_PREFERENCES; count >= 1; count--) {
            final int preferenceCount = count;
            final RequiredArgumentBuilder<CommandSourceStack, ?> preference =
                    Commands.argument(
                                    preferenceArgument(count),
                                    ResourceArgument.resource(buildContext, Registries.ENCHANTMENT))
                            .executes(
                                    context ->
                                            execute(
                                                    context.getSource(),
                                                    EntityArgument.getPlayers(
                                                            context, PlayerTargets.ARGUMENT),
                                                    preferences(context, preferenceCount)));
            if (preferences != null) {
                preference.then(preferences);
            }
            preferences = preference;
        }

        dispatcher.register(
                PlayerTargets.command(
                                "maxenchant",
                                (source, targets) -> execute(source, targets, List.of()))
                        .then(
                                Commands.argument(PlayerTargets.ARGUMENT, EntityArgument.players())
                                        .then(preferences)));
    }

    private static String preferenceArgument(final int index) {
        return "preference" + index;
    }

    private static List<Holder.Reference<Enchantment>> preferences(
            final CommandContext<CommandSourceStack> context, final int count)
            throws CommandSyntaxException {
        final List<Holder.Reference<Enchantment>> preferences = new ArrayList<>(count);
        for (int index = 1; index <= count; index++) {
            preferences.add(ResourceArgument.getEnchantment(context, preferenceArgument(index)));
        }
        return preferences;
    }

    private static int execute(
            final CommandSourceStack source,
            final Collection<ServerPlayer> targets,
            final List<Holder.Reference<Enchantment>> preferred)
            throws CommandSyntaxException {
        final HolderLookup.RegistryLookup<Enchantment> enchantments =
                source.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        final List<List<Identifier>> rankings = loadRankings(source, enchantments);
        ModFeedback feedback = AdminToolkit.FEEDBACK;
        int enchanted = 0;
        for (ServerPlayer player : targets) {
            final ItemStack stack = player.getMainHandItem();
            if (stack.isEmpty()) {
                feedback.failure(
                        source,
                        Component.empty()
                                .append(player.getDisplayName())
                                .append(" is not holding an item"));
                feedback = feedback.withoutPrefix();
                continue;
            }
            final MaxEnchantment.Result result =
                    MaxEnchantment.apply(stack, enchantments, rankings, preferred);
            for (Holder.Reference<Enchantment> inapplicable : result.inapplicable()) {
                feedback.failure(
                        source,
                        Component.empty()
                                .append(inapplicable.value().description())
                                .append(" cannot be applied to ")
                                .append(stack.getDisplayName()));
                feedback = feedback.withoutPrefix();
            }
            if (result.applied().isEmpty()) {
                feedback.failure(
                        source,
                        Component.empty()
                                .append(stack.getDisplayName())
                                .append(" cannot be enchanted"));
                feedback = feedback.withoutPrefix();
                continue;
            }
            enchanted++;
            feedback.success(source, describeApplied(player, stack, result), true);
            feedback = feedback.withoutPrefix();
            for (MaxEnchantment.Conflict conflict : result.conflicts()) {
                if (!conflict.decided()) {
                    feedback.rows(source, AnswerRows.create().text(describeUndecided(conflict)));
                    feedback = feedback.withoutPrefix();
                }
            }
        }
        if (enchanted == 0) {
            throw NOTHING_ENCHANTED.create();
        }
        return enchanted;
    }

    static List<List<Identifier>> loadRankings(
            final CommandSourceStack source,
            final HolderLookup.RegistryLookup<Enchantment> enchantments)
            throws CommandSyntaxException {
        final List<List<Identifier>> rankings = AdminToolkitConfigManager.config().rankings();
        for (List<Identifier> ranking : rankings) {
            for (Identifier id : ranking) {
                if (enchantments.get(ResourceKey.create(Registries.ENCHANTMENT, id)).isEmpty()) {
                    throw AdminToolkit.FEEDBACK.exception(
                            source,
                            "%s lists unknown enchantment %s",
                            AdminToolkitConfigManager.FILE_NAME,
                            id);
                }
            }
        }
        return rankings;
    }

    private static Component describeApplied(
            final ServerPlayer player, final ItemStack stack, final MaxEnchantment.Result result) {
        final MutableComponent message =
                Component.literal("Enchanted ")
                        .append(stack.getDisplayName())
                        .append(" held by ")
                        .append(player.getDisplayName())
                        .append(": ");
        for (int index = 0; index < result.applied().size(); index++) {
            final Holder.Reference<Enchantment> enchantment = result.applied().get(index);
            if (index > 0) {
                message.append(", ");
            }
            message.append(Enchantment.getFullname(enchantment, enchantment.value().getMaxLevel()));
        }
        return message;
    }

    private static Component describeUndecided(final MaxEnchantment.Conflict conflict) {
        return Component.literal("No ranking decides between ")
                .append(conflict.chosen().value().description())
                .append(" and ")
                .append(conflict.skipped().value().description())
                .append("; kept ")
                .append(conflict.chosen().value().description())
                .append(
                        ". To prefer the other, pass "
                                + conflict.skipped().key().identifier()
                                + " after the targets or add a ranking to config/"
                                + AdminToolkitConfigManager.FILE_NAME);
    }
}
