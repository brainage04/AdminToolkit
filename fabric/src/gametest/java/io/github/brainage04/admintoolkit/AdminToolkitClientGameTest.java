package io.github.brainage04.admintoolkit;

import io.github.brainage04.admintoolkit.config.AdminToolkitConfigManager;
import io.github.brainage04.admintoolkit.config.EnumConfigToggle;
import io.github.brainage04.admintoolkit.config.ToggleChecks;
import io.github.brainage04.minecraftmodconventions.ClientGameTestRecorder;
import io.github.brainage04.minecraftmodconventions.ClientGameTestServers;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Properties;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;

@SuppressWarnings("UnstableApiUsage")
public final class AdminToolkitClientGameTest implements FabricClientGameTest {
    private static final int DURABILITY_SLOT = 0;
    private static final int ITEM_PRESERVATION_SLOT = 1;
    private static final int INSTANT_CONSUMPTION_SLOT = 2;

    @Override
    public void runTest(final ClientGameTestContext context) {
        final Properties serverProperties = ClientGameTestServers.flatServerProperties();

        ClientGameTestServers.withDedicatedServer(
                context,
                serverProperties,
                "AdminToolkit inventory recording GameTest",
                server -> {
                    final RuleSnapshot rules =
                            server.computeOnServer(
                                    AdminToolkitClientGameTest::prepareDurabilityStage);
                    try {
                        ClientGameTestServers.assertClientWorldAndPlayerAvailable(context);
                        context.waitTicks(20);
                        assertSelectedClientItem(
                                context, Items.DIAMOND_PICKAXE, DURABILITY_SLOT, 1);

                        ClientGameTestRecorder.startRecording(context);
                        ClientGameTestRecorder.showStep(
                                context,
                                "admintoolkit.durability",
                                "Durability preservation",
                                "The held diamond pickaxe remains undamaged while disable_durability is enabled");
                        context.waitTicks(35);

                        server.runOnServer(
                                AdminToolkitClientGameTest::prepareItemPreservationStage);
                        selectClientSlot(context, ITEM_PRESERVATION_SLOT);
                        context.waitTicks(10);
                        assertSelectedClientItem(context, Items.APPLE, ITEM_PRESERVATION_SLOT, 3);
                        ClientGameTestRecorder.showStep(
                                context,
                                "admintoolkit.item-preservation",
                                "Item preservation",
                                "Consuming an apple leaves all three apples in the selected hotbar stack");
                        context.waitTicks(35);

                        server.runOnServer(
                                AdminToolkitClientGameTest::prepareInstantConsumptionStage);
                        selectClientSlot(context, INSTANT_CONSUMPTION_SLOT);
                        context.waitTicks(10);
                        assertSelectedClientItem(
                                context, Items.GOLDEN_APPLE, INSTANT_CONSUMPTION_SLOT, 1);
                        ClientGameTestRecorder.showStep(
                                context,
                                "admintoolkit.instant-consumption",
                                "Instant consumption",
                                "The selected golden apple uses the one-tick instant_consume behavior");
                        context.waitTicks(35);

                        server.runOnServer(AdminToolkitClientGameTest::openEnchantingTable);
                        context.waitTicks(10);
                        assertClientInfiniteMaterials(
                                context,
                                true,
                                "while an enchanting table is open with free_enchanting");
                        ClientGameTestRecorder.showStep(
                                context,
                                "admintoolkit.free-enchanting",
                                "Free enchanting",
                                "The unmodified client treats every enchanting table option as affordable at level 0");
                        context.waitTicks(35);

                        server.runOnServer(
                                minecraftServer -> runCommand(minecraftServer, "fly @a true"));
                        context.waitTicks(10);
                        assertClientMayFly(context, true);
                        assertClientInfiniteMaterials(
                                context,
                                true,
                                "after /fly changes abilities while the table is open");
                        server.runOnServer(
                                minecraftServer -> player(minecraftServer).closeContainer());
                        context.waitTicks(10);
                        assertClientInfiniteMaterials(
                                context, false, "after the enchanting table closes");
                        assertClientMayFly(context, true);
                        server.runOnServer(
                                minecraftServer -> runCommand(minecraftServer, "fly @a false"));
                        context.waitTicks(10);
                        assertClientMayFly(context, false);

                        server.runOnServer(AdminToolkitClientGameTest::openTooExpensiveAnvil);
                        context.waitTicks(10);
                        assertClientInfiniteMaterials(
                                context,
                                false,
                                "while an anvil costs 40 levels without disable_too_expensive");
                        server.runOnServer(AdminToolkitClientGameTest::capAnvilCost);
                        context.waitTicks(10);
                        assertClientInfiniteMaterials(
                                context, true, "once disable_too_expensive caps the anvil cost");
                        server.runOnServer(
                                minecraftServer -> player(minecraftServer).closeContainer());
                        context.waitTicks(10);
                        assertClientInfiniteMaterials(context, false, "after the anvil closes");
                    } finally {
                        server.runOnServer(
                                minecraftServer -> {
                                    rules.restore();
                                    player(minecraftServer).getInventory().clearContent();
                                });
                    }
                });
    }

    private static RuleSnapshot prepareDurabilityStage(final MinecraftServer server) {
        final ServerPlayer player = player(server);
        final RuleSnapshot snapshot = RuleSnapshot.capture();
        AdminToolkitConfigManager.set(EnumConfigToggle.DISABLE_DURABILITY, true);
        AdminToolkitConfigManager.set(EnumConfigToggle.DISABLE_ITEM_DECREMENT, true);
        AdminToolkitConfigManager.set(EnumConfigToggle.INSTANT_CONSUME, true);
        AdminToolkitConfigManager.set(EnumConfigToggle.FREE_ENCHANTING, true);

        player.getInventory().clearContent();
        final ItemStack pickaxe = named(Items.DIAMOND_PICKAXE, 1, "Durability preserved");
        player.getInventory().setItem(DURABILITY_SLOT, pickaxe);
        player.getInventory()
                .setItem(ITEM_PRESERVATION_SLOT, named(Items.APPLE, 3, "Item count preserved"));
        player.getInventory()
                .setItem(
                        INSTANT_CONSUMPTION_SLOT,
                        named(Items.GOLDEN_APPLE, 1, "Instant consumption"));
        player.getInventory().setSelectedSlot(DURABILITY_SLOT);

        pickaxe.hurtAndBreak(5, player, EquipmentSlot.MAINHAND);
        if (pickaxe.getDamageValue() != 0) {
            throw new AssertionError(
                    "Expected disable_durability to preserve the diamond pickaxe.");
        }
        return snapshot;
    }

    private static void prepareItemPreservationStage(final MinecraftServer server) {
        final ServerPlayer player = player(server);
        final ItemStack apples = player.getInventory().getItem(ITEM_PRESERVATION_SLOT);
        apples.consume(1, player);
        if (apples.getCount() != 3) {
            throw new AssertionError(
                    "Expected disable_item_decrement to preserve the apple stack.");
        }
    }

    private static void prepareInstantConsumptionStage(final MinecraftServer server) {
        final ServerPlayer player = player(server);
        final ItemStack goldenApple = player.getInventory().getItem(INSTANT_CONSUMPTION_SLOT);
        final Consumable consumable = goldenApple.get(DataComponents.CONSUMABLE);
        if (consumable == null || goldenApple.getUseDuration(player) != 1) {
            throw new AssertionError(
                    "Expected instant_consume to make golden apples consume in one tick.");
        }
    }

    private static void openEnchantingTable(final MinecraftServer server) {
        final ServerPlayer player = player(server);
        player.setExperienceLevels(0);
        player.openMenu(
                new SimpleMenuProvider(
                        (containerId, inventory, menuPlayer) ->
                                new EnchantmentMenu(containerId, inventory),
                        Component.literal("Free enchanting")));
    }

    private static void openTooExpensiveAnvil(final MinecraftServer server) {
        final ServerPlayer player = player(server);
        player.openMenu(
                new SimpleMenuProvider(
                        (containerId, inventory, menuPlayer) ->
                                new AnvilMenu(containerId, inventory, ContainerLevelAccess.NULL),
                        Component.literal("Too expensive")));
        final AnvilMenu anvil = (AnvilMenu) player.containerMenu;
        for (int slot = 0; slot < 2; slot++) {
            final ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
            sword.set(DataComponents.REPAIR_COST, 39);
            sword.setDamageValue(slot == 0 ? 100 : 0);
            anvil.getSlot(slot).set(sword);
        }
        if (anvil.getCost() < ToggleChecks.TOO_EXPENSIVE_ANVIL_COST) {
            throw new AssertionError(
                    "Expected the anvil fixture to cost at least 40 levels, found "
                            + anvil.getCost()
                            + ".");
        }
    }

    private static void capAnvilCost(final MinecraftServer server) {
        final ServerPlayer player = player(server);
        AdminToolkitConfigManager.set(EnumConfigToggle.DISABLE_TOO_EXPENSIVE, true);
        final AnvilMenu anvil = (AnvilMenu) player.containerMenu;
        anvil.slotsChanged(anvil.getSlot(0).container);
        if (anvil.getCost() != ToggleChecks.TOO_EXPENSIVE_ANVIL_COST - 1) {
            throw new AssertionError(
                    "Expected disable_too_expensive to cap the anvil cost at 39, found "
                            + anvil.getCost()
                            + ".");
        }
    }

    private static void runCommand(final MinecraftServer server, final String command) {
        server.getCommands()
                .performPrefixedCommand(
                        server.createCommandSourceStack().withSuppressedOutput(), command);
    }

    private static void assertClientMayFly(
            final ClientGameTestContext context, final boolean expected) {
        context.runOnClient(
                client -> {
                    if (client.player.getAbilities().mayfly != expected) {
                        throw new AssertionError(
                                "Expected /fly to set client flight permission to "
                                        + expected
                                        + ".");
                    }
                });
    }

    private static void assertClientInfiniteMaterials(
            final ClientGameTestContext context, final boolean expected, final String when) {
        context.runOnClient(
                client -> {
                    if (client.player.hasInfiniteMaterials() != expected) {
                        throw new AssertionError(
                                "Expected client infinite materials to be "
                                        + expected
                                        + " "
                                        + when
                                        + ".");
                    }
                });
    }

    private static void selectClientSlot(final ClientGameTestContext context, final int slot) {
        context.runOnClient(client -> client.player.getInventory().setSelectedSlot(slot));
    }

    private static void assertSelectedClientItem(
            final ClientGameTestContext context,
            final net.minecraft.world.item.Item item,
            final int slot,
            final int count) {
        context.runOnClient(
                client -> {
                    if (client.player.getInventory().getSelectedSlot() != slot
                            || !client.player.getInventory().getSelectedItem().is(item)
                            || client.player.getInventory().getSelectedItem().getCount() != count) {
                        throw new AssertionError(
                                "Expected the labeled recording fixture to synchronize to the selected client hotbar slot.");
                    }
                });
    }

    private static ServerPlayer player(final MinecraftServer server) {
        return server.getPlayerList().getPlayers().getFirst();
    }

    private static ItemStack named(
            final net.minecraft.world.item.Item item, final int count, final String label) {
        final ItemStack stack = new ItemStack(item, count);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(label));
        return stack;
    }

    /// The test server's config moves to a throwaway directory for the run, so the test never
    /// writes the server's own `admintoolkit.json`.
    private record RuleSnapshot(Path serverDirectory, Path testDirectory) {
        static RuleSnapshot capture() {
            final Path serverDirectory = AdminToolkitConfigManager.directory();
            try {
                final Path testDirectory = Files.createTempDirectory("admintoolkit-gametest");
                AdminToolkitConfigManager.initialize(testDirectory);
                return new RuleSnapshot(serverDirectory, testDirectory);
            } catch (IOException exception) {
                throw new UncheckedIOException(exception);
            }
        }

        void restore() {
            AdminToolkitConfigManager.initialize(this.serverDirectory);
            try (var files = Files.walk(this.testDirectory)) {
                files.sorted(Comparator.reverseOrder())
                        .forEach(
                                path -> {
                                    try {
                                        Files.delete(path);
                                    } catch (IOException exception) {
                                        throw new UncheckedIOException(exception);
                                    }
                                });
            } catch (IOException exception) {
                throw new UncheckedIOException(exception);
            }
        }
    }
}
