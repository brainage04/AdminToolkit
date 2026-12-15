package io.github.brainage04.admintoolkit.command.player;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.github.brainage04.admintoolkit.AdminToolkit;
import io.github.brainage04.admintoolkit.command.core.PlayerTargets;
import io.github.brainage04.admintoolkit.enchantment.MaxEnchantment;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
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
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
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
                                final LootTable table =
                                        source.getServer()
                                                .reloadableRegistries()
                                                .lookup()
                                                .get(key)
                                                .orElseThrow(
                                                        () ->
                                                                new SimpleCommandExceptionType(
                                                                                Component.literal(
                                                                                        "Missing kit loot table: "
                                                                                                + key
                                                                                                        .identifier()))
                                                                        .create())
                                                .value();
                                for (final ServerPlayer player : targets) {
                                    final LootParams params =
                                            new LootParams.Builder(player.level())
                                                    .withParameter(
                                                            LootContextParams.THIS_ENTITY, player)
                                                    .withParameter(
                                                            LootContextParams.ORIGIN,
                                                            player.position())
                                                    .create(LootContextParamSets.CHEST);
                                    table.getRandomItems(
                                            params,
                                            stack ->
                                                    player.getInventory()
                                                            .placeItemBackInInventory(
                                                                    stack, Prediction.SERVER_ONLY));
                                }
                                PlayerTargets.sendSuccess(
                                        source, "Gave the " + name + " kit to", targets);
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
                source.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        final List<List<Identifier>> rankings = MaxEnchantCommand.loadRankings(enchantments);
        for (ServerPlayer player : targets) {
            for (ItemStack stack : kit.contents.get()) {
                if (stack.isDamageableItem()) {
                    MaxEnchantment.apply(stack, enchantments, rankings, List.of());
                    stack.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
                }
                // The client predicted nothing: the server alone hands out the kit (as advancement
                // rewards do).
                player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
            }
        }
        PlayerTargets.sendSuccess(source, "Gave the " + kit.commandName() + " kit to", targets);
        return targets.size();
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
