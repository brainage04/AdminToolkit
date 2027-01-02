package io.github.brainage04.admintoolkit.command.player;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.admintoolkit.command.core.PlayerTargets;
import io.github.brainage04.admintoolkit.enchantment.MaxEnchantment;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public final class KitCommand {
    private static final int FIREWORK_FLIGHT_DURATION = 3;

    private enum EnumKit {
        NETHERITE(
                () ->
                        stacks(
                                Items.NETHERITE_HELMET,
                                Items.NETHERITE_CHESTPLATE,
                                Items.NETHERITE_LEGGINGS,
                                Items.NETHERITE_BOOTS,
                                Items.NETHERITE_SWORD,
                                Items.NETHERITE_SPEAR,
                                Items.MACE,
                                Items.NETHERITE_PICKAXE,
                                Items.NETHERITE_AXE,
                                Items.NETHERITE_SHOVEL,
                                Items.SHIELD)),
        DIAMOND(
                () ->
                        stacks(
                                Items.DIAMOND_HELMET,
                                Items.DIAMOND_CHESTPLATE,
                                Items.DIAMOND_LEGGINGS,
                                Items.DIAMOND_BOOTS,
                                Items.DIAMOND_SWORD,
                                Items.DIAMOND_SPEAR,
                                Items.MACE,
                                Items.DIAMOND_PICKAXE,
                                Items.DIAMOND_AXE,
                                Items.DIAMOND_SHOVEL,
                                Items.SHIELD)),
        RANGED(
                () ->
                        Stream.concat(
                                        stacks(Items.BOW, Items.CROSSBOW, Items.TRIDENT).stream(),
                                        Stream.of(
                                                new ItemStack(
                                                        Items.ARROW,
                                                        Items.ARROW.getDefaultMaxStackSize())))
                                .toList()),
        ELYTRA(() -> List.of(new ItemStack(Items.ELYTRA), fireworks()));

        private final Supplier<List<ItemStack>> contents;

        EnumKit(final Supplier<List<ItemStack>> contents) {
            this.contents = contents;
        }

        String commandName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    private KitCommand() {}

    public static void initialize(final CommandDispatcher<CommandSourceStack> dispatcher) {
        final LiteralArgumentBuilder<CommandSourceStack> root =
                Commands.literal("kit")
                        .requires(
                                Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS));
        for (EnumKit kit : EnumKit.values()) {
            root.then(
                    PlayerTargets.command(
                            kit.commandName(), (source, targets) -> execute(source, targets, kit)));
        }
        for (final String name :
                List.of(
                        "starter",
                        "barebones",
                        "bow",
                        "classic",
                        "instant_crossbow",
                        "instant_firework_crossbow",
                        "uhc")) {
            final ResourceKey<LootTable> key =
                    ResourceKey.create(
                            Registries.LOOT_TABLE,
                            Identifier.fromNamespaceAndPath(AdminToolkit.MOD_ID, "kits/" + name));
            root.then(
                    PlayerTargets.command(
                            name,
                            (source, targets) -> {
                                final Holder<LootTable> table =
                                        source.getServer()
                                                .reloadableRegistries()
                                                .lookup()
                                                .get(key)
                                                .orElse(null);
                                if (table == null) {
                                    throw AdminToolkit.FEEDBACK.exception(
                                            source, "Missing kit loot table: %s", key.identifier());
                                }
                                for (final ServerPlayer player : targets) {
                                    final LootParams params =
                                            new LootParams.Builder(player.level())
                                                    .withParameter(
                                                            LootContextParams.THIS_ENTITY, player)
                                                    .withParameter(
                                                            LootContextParams.ORIGIN,
                                                            player.position())
                                                    .create(LootContextParamSets.CHEST);
                                    KitGiver.give(player, table.value().getRandomItems(params));
                                }
                                sendGiven(source, name, targets);
                                return targets.size();
                            }));
        }
        dispatcher.register(root);
    }

    private static int execute(
            final CommandSourceStack source,
            final Collection<ServerPlayer> targets,
            final EnumKit kit)
            throws CommandSyntaxException {
        final HolderLookup.RegistryLookup<Enchantment> enchantments =
                source.getServer().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        final List<List<Identifier>> rankings =
                MaxEnchantCommand.loadRankings(source, enchantments);
        for (ServerPlayer player : targets) {
            final List<ItemStack> contents = kit.contents.get();
            for (ItemStack stack : contents) {
                if (stack.isDamageableItem()) {
                    MaxEnchantment.apply(stack, enchantments, rankings, List.of());
                    stack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
                }
            }
            KitGiver.give(player, contents);
        }
        sendGiven(source, kit.commandName(), targets);
        return targets.size();
    }

    private static void sendGiven(
            final CommandSourceStack source,
            final String kit,
            final Collection<ServerPlayer> targets) {
        PlayerTargets.sendSuccess(
                AdminToolkit.FEEDBACK,
                source,
                Component.literal("Gave the ")
                        .append(AdminToolkit.name("kit.admintoolkit." + kit))
                        .append(" kit to"),
                targets);
    }

    private static List<ItemStack> stacks(final Item... items) {
        return Stream.of(items).map(ItemStack::new).toList();
    }

    private static ItemStack fireworks() {
        final ItemStack stack =
                new ItemStack(
                        Items.FIREWORK_ROCKET, Items.FIREWORK_ROCKET.getDefaultMaxStackSize());
        stack.set(DataComponents.FIREWORKS, new Fireworks(FIREWORK_FLIGHT_DURATION, List.of()));
        return stack;
    }
}
