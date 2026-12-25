package io.github.brainage04.admintoolkit;

import io.github.brainage04.minecraftmodconventions.ClientGameTestCommands;
import io.github.brainage04.minecraftmodconventions.ClientGameTestPlayerActions;
import io.github.brainage04.minecraftmodconventions.GalleryKit;
import io.github.brainage04.minecraftmodconventions.GalleryView;
import io.github.brainage04.minecraftmodconventions.NaturalGallery;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.phys.Vec3;

/** Takes the three store pictures of AdminToolkit, each in another place. */
@SuppressWarnings("UnstableApiUsage") // Fabric marks its client GameTest API experimental
public final class AdminToolkitGallery implements FabricClientGameTest {
    // The places are picked for the clearing-frozen-peak-ring world in gallery-worlds.json.
    private static final GalleryView PLAINS = new GalleryView(104.5D, 93.0D, 0.5D, -16.0F, 7.0F);
    private static final GalleryView TAIGA = new GalleryView(512.5D, 71.0D, 920.5D, 74.0F, 12.0F);
    private static final GalleryView BADLANDS =
            new GalleryView(-6895.5D, 87.0D, 3000.5D, -16.0F, 7.0F);

    private static final int TABLE_DISTANCE = 3;
    private static final int COMMAND_TICKS = 4;
    private static final int RESULT_TICKS = 6;

    /** The mace, whose tooltip opens to the right, where it hides none of the kit. */
    private static final int LAST_KIT_SLOT = 5;

    private NaturalGallery gallery;
    private AdminToolkitShowcase player;

    @Override
    public void runTest(final ClientGameTestContext context) {
        // film-setting: nothing may attack the viewer while a menu is open
        NaturalGallery.run(context, Difficulty.PEACEFUL, _ -> PLAINS, this::takePictures);
    }

    private void takePictures(final NaturalGallery session) {
        this.gallery = session;
        this.player = new AdminToolkitShowcase(session.context(), session.server(), 0);
        session.onServer(
                viewer -> run(viewer.level().getServer(), "op " + viewer.getScoreboardName()));
        if (session.wants("01-netherite-kit")) {
            session.arrive(PLAINS, kit(0), _ -> {});
            this.type("kit netherite", "Gave the Netherite kit to");
            this.player.showInventory();
            this.player.pointAtHotbar(LAST_KIT_SLOT);
            this.gallery.capture("01-netherite-kit");
            this.closeScreen();
        }
        if (session.wants("02-free-enchanting")) {
            this.enchant();
        }
        if (session.wants("03-settings-in-chat")) {
            session.arrive(BADLANDS, kit(17), _ -> {});
            this.type("admintoolkit config", "Free Enchanting");
            session.context().getInput().pressKey(options -> options.keyChat);
            session.context().waitForScreen(ChatScreen.class);
            session.context().waitTicks(RESULT_TICKS);
            session.capture("03-settings-in-chat");
            this.closeScreen();
        }
    }

    /** A player without a single level points at an offer of the best enchanting table. */
    private void enchant() {
        final Direction ahead = Direction.fromYRot(TAIGA.yaw());
        final BlockPos table =
                BlockPos.containing(TAIGA.position()).relative(ahead, TABLE_DISTANCE);
        this.gallery.arrive(
                TAIGA,
                GalleryKit.wearing(
                                Items.IRON_HELMET,
                                Items.DIAMOND_CHESTPLATE,
                                Items.IRON_LEGGINGS,
                                Items.DIAMOND_BOOTS)
                        .hotbar(new ItemStack(Items.DIAMOND_SWORD)),
                viewer -> {
                    run(viewer.level().getServer(), "admintoolkit config free_enchanting enable");
                    buildLibrary(viewer.level(), table, ahead);
                });
        ClientGameTestPlayerActions.lookAt(this.gallery.context(), Vec3.atCenterOf(table));
        this.player.open(table);
        this.player.putByKey(0);
        this.player.glideInWindow(
                AdminToolkitShowcase.LOWEST_OFFER_X, AdminToolkitShowcase.LOWEST_OFFER_Y);
        this.gallery.context().waitTicks(RESULT_TICKS);
        this.gallery.capture("02-free-enchanting");
        this.closeScreen();
        this.gallery.onServer(
                viewer ->
                        run(
                                viewer.level().getServer(),
                                "admintoolkit config free_enchanting disable"));
    }

    /** Every shelf that counts for the table, except those between it and the viewer. */
    private static void buildLibrary(
            final ServerLevel level, final BlockPos table, final Direction ahead) {
        level.setBlockAndUpdate(table, Blocks.ENCHANTING_TABLE.defaultBlockState());
        for (final BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
            final int depth = offset.get(ahead.getAxis()) * ahead.getAxisDirection().getStep();
            if (depth >= -1) {
                level.setBlockAndUpdate(table.offset(offset), Blocks.BOOKSHELF.defaultBlockState());
            }
        }
    }

    private void type(final String command, final String answer) {
        final ClientGameTestContext context = this.gallery.context();
        ClientGameTestCommands.clearChat(context);
        ClientGameTestCommands.typeCommand(context, command, COMMAND_TICKS);
        ClientGameTestCommands.awaitChat(context, answer);
        context.waitTicks(RESULT_TICKS);
    }

    private void closeScreen() {
        this.gallery.context().setScreen(() -> null);
    }

    private static void run(final MinecraftServer server, final String command) {
        server.getCommands()
                // Settings only change for a source that is not silent (ConfigCommand).
                .performPrefixedCommand(server.createCommandSourceStack(), command);
    }

    private static GalleryKit kit(final int level) {
        return GalleryKit.wearing(Items.AIR, Items.AIR, Items.AIR, Items.AIR)
                .vitals(18.0F, 17, level, 0.4F, 0.0F);
    }
}
