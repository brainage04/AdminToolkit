package io.github.brainage04.admintoolkit;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.brainage04.admintoolkit.config.EnumToggle;
import io.github.brainage04.minecraftmodconventions.ClientGameTestCommands;
import io.github.brainage04.minecraftmodconventions.ClientGameTestCrafting;
import io.github.brainage04.minecraftmodconventions.ClientGameTestMouse;
import io.github.brainage04.minecraftmodconventions.ClientGameTestPlayerActions;
import io.github.brainage04.minecraftmodconventions.ClientGameTestRecorder;
import io.github.brainage04.minecraftmodconventions.ClientGameTestStages;
import io.github.brainage04.minecraftmodconventions.ClientGameTestWaits;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.locale.Language;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodConstants;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/**
 * The showcase film: each setting as in vanilla and then changed, then the commands. The player
 * types every command, and each scene checks on the server that the game did what the caption says.
 */
@SuppressWarnings("UnstableApiUsage") // Fabric's client GameTest API is experimental
public final class AdminToolkitShowcase {
    private static final float NORTH = 180.0F;
    private static final double CENTRE_X = 8.5D;
    private static final double STAND_Z = 10.5D;
    private static final int SITE_SIZE = 16;
    private static final int SITE_HEIGHT = 11;
    private static final int PILLAR_HEIGHT = 8;

    // The vignette starts fully dark on joining and fades by 1% a tick (Hud.java:1057).
    private static final int VIGNETTE_FADE_TICKS = 300;
    // A new tool's name stays over the hotbar for at most 40 ticks (Hud.java:1201).
    private static final int TOOL_NAME_TICKS = 40;
    private static final int LOAD_TIMEOUT_TICKS = 2400;
    private static final int ACTION_TIMEOUT_TICKS = 200;
    private static final int RENDER_IDLE_TICKS = 5;
    private static final int COMMAND_VISIBLE_TICKS = 7;
    private static final int STEP_GAP_TICKS = 8;
    private static final int RESULT_TICKS = 4;
    private static final int LIFT_OFF_TICKS = 14;
    private static final int THROWS = 5;
    private static final int CLICK_TICKS = SharedConstants.TICKS_PER_SECOND / 5;
    private static final int CLICK_HELD_TICKS = 2;
    private static final int WIND_CHARGES = 8;
    private static final int HUNGRY_FOOD = 6;
    private static final float FULL_SATURATION = 5.0F;
    private static final float BURNING_SECONDS = 30.0F;

    /** Leaves some hearts after the fire has burned through the wait before the scene. */
    private static final float WOUNDED_HEALTH = 12.0F;

    /** A container window is 176 by 166 GUI pixels, in the middle of the screen. */
    private static final int WINDOW_WIDTH = 176;

    private static final int WINDOW_HEIGHT = 166;

    /** The middle of the enchanting table's lowest offer (EnchantmentScreen.java). */
    static final int LOWEST_OFFER_X = 114;

    static final int LOWEST_OFFER_Y = 61;
    private static final int SLOT_CENTRE = 8;
    private static final int ANVIL_RESULT = 2;
    private static final int INGOTS = 4;

    /** A prior-work cost that puts the next repair over the anvil's limit of 40 levels. */
    private static final int HIGH_REPAIR_COST = 63;

    private static final int ANVIL_LEVELS = EnumToggle.TOO_EXPENSIVE_ANVIL_COST - 1;

    private final ClientGameTestContext context;
    private final TestDedicatedServerContext server;
    private final int floor;
    private final BlockPos target;
    private Vec3 aim = Vec3.ZERO;
    private String aimReason = "";
    private Vec3 lastAim = Vec3.ZERO;

    AdminToolkitShowcase(
            final ClientGameTestContext context,
            final TestDedicatedServerContext server,
            final int floor) {
        this.context = context;
        this.server = server;
        this.floor = floor;
        this.target = new BlockPos(8, floor + 1, 8);
    }

    public static void film(
            final ClientGameTestContext context, final TestDedicatedServerContext server) {
        final int floor =
                server.computeOnServer(
                        minecraftServer -> {
                            prepareWorld(minecraftServer);
                            return minecraftServer
                                    .overworld()
                                    .getHeight(Heightmap.Types.MOTION_BLOCKING, 8, 8);
                        });
        final AdminToolkitShowcase film = new AdminToolkitShowcase(context, server, floor);
        context.waitTicks(VIGNETTE_FADE_TICKS);
        // The client draws a section when it first comes into view, which no scene may wait for.
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            context.runOnClient(client -> client.player.setYRot(direction.toYRot()));
            ClientGameTestWaits.waitForWholeView(context, RENDER_IDLE_TICKS, LOAD_TIMEOUT_TICKS);
        }
        film.filmSettings();
        film.filmCommands();
        server.runOnServer(minecraftServer -> film.reset(player(minecraftServer)));
    }

    private static void prepareWorld(final MinecraftServer server) {
        // film-setting: each scene has one time of day and clear weather
        command(server, "gamerule advance_time false");
        // film-setting: each scene has one time of day and clear weather
        command(server, "gamerule advance_weather false");
        command(server, "gamerule spawn_mobs false");
        // film-setting: each scene has one time of day and clear weather
        command(server, "weather clear");
        buildBackdrop(server.overworld());
        final ServerPlayer player = player(server);
        server.getPlayerList().op(new NameAndId(player.getUUID(), player.getScoreboardName()));
    }

    /** A hut and some oaks behind the site, to measure a flight and a fall against. */
    private static void buildBackdrop(final ServerLevel level) {
        final int floor = level.getHeight(Heightmap.Types.MOTION_BLOCKING, 8, 8);
        for (BlockPos pos :
                BlockPos.betweenClosed(
                        new BlockPos(2, floor, -12), new BlockPos(7, floor + 3, -7))) {
            final boolean edgeX = pos.getX() == 2 || pos.getX() == 7;
            final boolean edgeZ = pos.getZ() == -12 || pos.getZ() == -7;
            final boolean roof = pos.getY() == floor + 3;
            if (roof || edgeX && edgeZ) {
                level.setBlockAndUpdate(pos, Blocks.OAK_LOG.defaultBlockState());
            } else if (edgeX || edgeZ) {
                level.setBlockAndUpdate(pos, Blocks.OAK_PLANKS.defaultBlockState());
            }
        }
        for (BlockPos tree :
                new BlockPos[] {
                    new BlockPos(-4, floor, -9),
                    new BlockPos(12, floor, -11),
                    new BlockPos(18, floor, -7),
                    new BlockPos(-9, floor, -15),
                    new BlockPos(23, floor, -14)
                }) {
            check(
                    level.registryAccess()
                            .lookupOrThrow(Registries.FEATURE)
                            .getOrThrow(TreeFeatures.OAK)
                            .value()
                            .place(
                                    level,
                                    level.getChunkSource().getGenerator(),
                                    RandomSource.create(tree.getX()),
                                    tree),
                    "The oak at " + tree + " must grow");
        }
    }

    private void filmSettings() {
        this.rule(
                "durability",
                EnumToggle.DURABILITY,
                "Vanilla behavior (a worn pickaxe breaks)",
                "The same pickaxe mines on",
                this::placeWornPickaxe,
                changed -> {
                    ClientGameTestPlayerActions.mine(this.context, this.target);
                    this.context.waitTicks(RESULT_TICKS);
                    this.assertPlayer(
                            player -> player.getMainHandItem().isEmpty() != changed, "the pickaxe");
                });
        this.rule(
                "items",
                EnumToggle.USE_UP_ITEMS,
                "Vanilla behavior (throwing uses up your snowballs)",
                "You throw, and keep all your snowballs",
                player -> give(player, new ItemStack(Items.SNOWBALL, THROWS)),
                changed -> {
                    this.useRepeatedly();
                    this.assertPlayer(
                            player ->
                                    player.getInventory().countItem(Items.SNOWBALL)
                                            == (changed ? THROWS : 0),
                            "the snowballs");
                });
        this.rule(
                "bucket",
                EnumToggle.USE_UP_BUCKETS,
                "Vanilla behavior (the bucket fills with water)",
                "You get a water bucket and keep the empty one",
                this::placeWater,
                changed -> {
                    ClientGameTestPlayerActions.click(this.context, options -> options.keyUse);
                    this.context.waitTicks(RESULT_TICKS);
                    this.assertPlayer(
                            player ->
                                    player.getInventory().countItem(Items.WATER_BUCKET) == 1
                                            && player.getInventory().countItem(Items.BUCKET)
                                                    == (changed ? 1 : 0),
                            "the buckets");
                });
        this.rule(
                "eating",
                EnumToggle.INSTANT_CONSUME,
                "Vanilla behavior (a steak takes a while to eat)",
                "You eat it in a single tick",
                player -> {
                    give(player, new ItemStack(Items.COOKED_BEEF, 1));
                    player.getFoodData().setFoodLevel(HUNGRY_FOOD);
                },
                changed -> this.eat());
        this.rule(
                "hunger",
                EnumToggle.HUNGER,
                "Vanilla behavior (a hungry player stays hungry)",
                "Your hunger bar fills up and stays full",
                player -> player.getFoodData().setFoodLevel(HUNGRY_FOOD),
                changed -> {
                    ClientGameTestPlayerActions.click(this.context, options -> options.keyJump);
                    ClientGameTestStages.hold(this.context, RESULT_TICKS);
                    this.assertPlayer(
                            player ->
                                    player.getFoodData().getFoodLevel()
                                            == (changed ? FoodConstants.MAX_FOOD : HUNGRY_FOOD),
                            "the hunger bar");
                });
        this.rule(
                "enchanting",
                EnumToggle.FREE_ENCHANTING,
                "Vanilla behavior (you need levels and lapis)",
                "The best enchantment costs no levels and no lapis",
                this::placeEnchantingTable,
                this::enchant);
        this.rule(
                "free-anvil",
                EnumToggle.FREE_ANVILS,
                "Vanilla behavior (without levels you cannot repair)",
                "You need no levels, and you keep the gold",
                this::placeRepair,
                changed -> {
                    this.combine(changed);
                    this.assertPlayer(
                            player ->
                                    player.containerMenu.getSlot(1).getItem().getCount() == INGOTS,
                            "the gold");
                });
        this.rule(
                "anvil",
                EnumToggle.TOO_EXPENSIVE_LIMIT,
                "Vanilla behavior (the anvil refuses this)",
                "Without the limit, you can take it",
                this::placeAnvil,
                this::combine);
        this.rule(
                "cooldowns",
                EnumToggle.ITEM_COOLDOWNS,
                "Vanilla behavior (a wind charge has to cool down)",
                "Every click throws a wind charge",
                player -> give(player, new ItemStack(Items.WIND_CHARGE, WIND_CHARGES)),
                changed -> {
                    this.useRepeatedly();
                    this.assertPlayer(
                            player -> {
                                final int left = player.getInventory().countItem(Items.WIND_CHARGE);
                                return changed
                                        ? left == WIND_CHARGES - THROWS
                                        : left > WIND_CHARGES - THROWS && left < WIND_CHARGES;
                            },
                            "the wind charges");
                });
    }

    private void filmCommands() {
        this.scene(
                "maxenchant",
                "Best enchantments at once",
                "/maxenchant adds every enchantment that fits",
                player -> give(player, new ItemStack(Items.DIAMOND_SWORD)),
                () -> {
                    this.type("maxenchant", "Enchanted ");
                    this.showInventory();
                    this.pointAtHotbar(0);
                    this.assertPlayer(
                            player -> player.getMainHandItem().isEnchanted(), "the sword");
                });
        this.scene(
                "more",
                "Fill a stack",
                "/more fills up the stack you hold",
                player -> give(player, new ItemStack(Items.COOKED_BEEF, 1)),
                () -> {
                    this.type("more", "Filled the held stack of");
                    this.assertPlayer(
                            player -> player.getMainHandItem().getCount() == 64, "the stack");
                });
        this.scene(
                "heal",
                "Heal",
                "/heal restores health and hunger and puts out fire",
                player -> {
                    player.setHealth(WOUNDED_HEALTH);
                    player.getFoodData().setFoodLevel(HUNGRY_FOOD);
                    player.igniteForSeconds(BURNING_SECONDS);
                },
                () -> {
                    this.type("heal", "Healed ");
                    this.assertPlayer(
                            player ->
                                    player.getHealth() == player.getMaxHealth()
                                            && !player.isOnFire(),
                            "the player's health");
                });
        this.scene(
                "kit-netherite",
                "Netherite kit",
                "Unbreakable gear with the best enchantments",
                player -> {},
                () -> {
                    this.type("kit netherite", "Gave the Netherite kit to");
                    this.showInventory();
                    this.pointAt(InventoryMenu.ARMOR_SLOT_START);
                    this.assertPlayer(
                            player ->
                                    player.getItemBySlot(EquipmentSlot.HEAD)
                                                    .is(Items.NETHERITE_HELMET)
                                            && player.getMainHandItem().is(Items.NETHERITE_SWORD),
                            "the kit");
                });
        this.scene(
                "kit-diamond",
                "Diamond kit",
                "The same kit without knockback resistance",
                player -> {},
                () -> {
                    this.type("kit diamond", "Gave the Diamond kit to");
                    this.showInventory();
                    this.pointAt(InventoryMenu.ARMOR_SLOT_START);
                    this.assertPlayer(
                            player ->
                                    player.getItemBySlot(EquipmentSlot.HEAD)
                                                    .is(Items.DIAMOND_HELMET)
                                            && player.getAttributeValue(
                                                            Attributes.KNOCKBACK_RESISTANCE)
                                                    == 0.0D,
                            "the kit");
                });
        this.scene(
                "kit-swap",
                "Kit swap",
                "The iron set you wore moves to your last slots",
                AdminToolkitShowcase::wearIron,
                () -> {
                    this.type("kit netherite", "Gave the Netherite kit to");
                    this.showInventory();
                    this.pointAt(InventoryMenu.INV_SLOT_END - 1);
                    this.assertPlayer(
                            player ->
                                    player.getItemBySlot(EquipmentSlot.FEET)
                                                    .is(Items.NETHERITE_BOOTS)
                                            && player.getInventory()
                                                    .getItem(Inventory.INVENTORY_SIZE - 1)
                                                    .is(Items.IRON_BOOTS),
                            "the swap");
                });
        this.scene(
                "kit-ranged",
                "Ranged kit",
                "A bow, a crossbow, a trident and arrows",
                player -> {},
                () -> {
                    this.type("kit ranged", "Gave the Ranged kit to");
                    this.showInventory();
                    this.pointAtHotbar(2);
                });
        this.scene(
                "kit-elytra",
                "Elytra kit",
                "An elytra and long rockets",
                player -> {},
                () -> {
                    this.type("kit elytra", "Gave the Elytra kit to");
                    this.showInventory();
                    this.pointAtHotbar(3);
                });
        this.scene(
                "kit-uhc",
                "PvP kits",
                "One of the kits for player fights",
                player -> {},
                () -> {
                    this.type("kit uhc", "Gave the UHC kit to");
                    this.showInventory();
                    this.pointAtHotbar(0);
                });
        this.scene(
                "walk",
                "Without flight",
                "Double-tapping jump only makes you hop",
                player -> {},
                () -> {
                    this.doubleTapJump();
                    this.assertPlayer(player -> !player.getAbilities().flying, "flight");
                });
        this.scene(
                "fly",
                "Flight in survival",
                "After /fly, double-tapping jump lifts you off",
                player -> {},
                () -> {
                    this.type("fly", "Enabled flight for");
                    this.doubleTapJump();
                    this.assertPlayer(player -> player.getAbilities().flying, "flight");
                });
        this.scene(
                "survival",
                "Survival preset",
                "/setupgamerules survival keeps vanilla fall damage",
                this::placeOnPillar,
                () -> {
                    this.type("setupgamerules survival", "Applied the Survival preset");
                    this.walkOffPillar();
                    this.assertPlayer(
                            player -> player.getHealth() < player.getMaxHealth(), "the fall");
                });
        this.scene(
                "sandbox",
                "Sandbox preset",
                "/setupgamerules sandbox turns fall damage off",
                this::placeOnPillar,
                () -> {
                    this.type("setupgamerules sandbox", "Applied the Sandbox preset");
                    this.walkOffPillar();
                    this.assertPlayer(
                            player -> player.getHealth() == player.getMaxHealth(), "the fall");
                });
        this.scene(
                "night",
                "Night Vision not allowed",
                "Players cannot use /nightvision until you allow it",
                player -> setMidnight(player.level().getServer()),
                () -> {
                    this.type("nightvision", "Night Vision is turned off on this server.");
                });
        this.scene(
                "nightvision",
                "Night Vision allowed",
                "Once allowed, every player can switch it on",
                player -> setMidnight(player.level().getServer()),
                () -> {
                    this.type("admintoolkit config allow_night_vision enable", "is now On");
                    this.type("nightvision", "Night Vision is now On.");
                });
    }

    /** Films a setting as in vanilla, then changed, with the same scene and input. */
    private void rule(
            final String name,
            final EnumToggle toggle,
            final String vanillaText,
            final String changedText,
            final Consumer<ServerPlayer> setup,
            final BooleanConsumer play) {
        // The title is the setting's name as the chat shows it.
        final String key = "config.admintoolkit." + toggle.key();
        check(Language.getInstance().has(key), "No name for " + key);
        final String action = toggle.vanilla() ? "disable" : "enable";
        for (final boolean changed : new boolean[] {false, true}) {
            this.scene(
                    name + (changed ? ".changed" : ".vanilla"),
                    Language.getInstance().getOrDefault(key),
                    changed ? changedText : vanillaText,
                    setup,
                    () -> {
                        // Every setting starts as in vanilla, so the first half needs no command.
                        if (changed) {
                            this.type(
                                    "admintoolkit config " + toggle.key() + " " + action,
                                    toggle.vanilla() ? "is now Off" : "is now On");
                        }
                        play.accept(changed);
                    });
        }
    }

    private void scene(
            final String name,
            final String title,
            final String subtitle,
            final Consumer<ServerPlayer> setup,
            final Runnable play) {
        this.server.runOnServer(
                minecraftServer -> {
                    final ServerPlayer player = player(minecraftServer);
                    this.reset(player);
                    setup.accept(player);
                });
        this.context.waitTicks(TOOL_NAME_TICKS);
        ClientGameTestWaits.waitForWholeView(this.context, RENDER_IDLE_TICKS, LOAD_TIMEOUT_TICKS);
        ClientGameTestPlayerActions.lookAt(this.context, this.aim);
        ClientGameTestCommands.clearChat(this.context);

        final String id = "admintoolkit." + name;
        ClientGameTestStages.markStage(id);
        ClientGameTestRecorder.showStep(this.context, id, title, subtitle);
        if (!this.aim.equals(this.lastAim)) {
            ClientGameTestStages.allowNewStart(this.context, this.aimReason);
            this.lastAim = this.aim;
        }
        play.run();
        ClientGameTestStages.endStage(this.context, id);
        if (this.context.computeOnClient(client -> client.gui.screen() != null)) {
            this.context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        }
    }

    private void aimAt(final Vec3 point, final String reason) {
        this.aim = point;
        this.aimReason = reason;
    }

    private void rest() {
        ClientGameTestStages.hold(this.context, STEP_GAP_TICKS);
    }

    /** Types a command and fails unless the chat then holds {@code answer}. */
    private void type(final String command, final String answer) {
        ClientGameTestStages.hold(
                () -> {
                    ClientGameTestCommands.typeCommand(
                            this.context, command, COMMAND_VISIBLE_TICKS);
                    this.context.waitTicks(RESULT_TICKS);
                });
        final List<String> chat = ClientGameTestCommands.chatLines(this.context);
        check(
                chat.stream().anyMatch(line -> line.contains(answer)),
                "/" + command + " must answer \"" + answer + "\", but the chat is " + chat);
    }

    private void assertPlayer(final Predicate<ServerPlayer> expected, final String what) {
        this.server.runOnServer(
                minecraftServer -> {
                    final ServerPlayer player = player(minecraftServer);
                    check(
                            expected.test(player),
                            "The film's caption is wrong about "
                                    + what
                                    + ", the player holds "
                                    + player.getMainHandItem());
                });
    }

    /** Puts the site, the settings and the player back the way every scene starts. */
    private void reset(final ServerPlayer player) {
        final ServerLevel level = player.level();
        final MinecraftServer minecraftServer = level.getServer();
        command(minecraftServer, "setupgamerules survival");
        // film-setting: only the Night Vision scenes are at night, because that is what it changes
        command(minecraftServer, "time set noon");
        level.getEntitiesOfClass(
                        Entity.class,
                        new AABB(this.target).inflate(64.0D),
                        entity -> !(entity instanceof Player))
                .forEach(Entity::discard);
        for (BlockPos pos :
                BlockPos.betweenClosed(
                        0,
                        this.floor - 1,
                        0,
                        SITE_SIZE - 1,
                        this.floor + SITE_HEIGHT,
                        SITE_SIZE - 1)) {
            level.setBlock(
                    pos,
                    (pos.getY() < this.floor ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState(),
                    Block.UPDATE_CLIENTS);
        }
        player.closeContainer();
        player.setGameMode(GameType.SURVIVAL);
        // A player who may fly takes no fall damage (Player.java:1437-1441).
        command(minecraftServer, "fly @a false");
        player.getAbilities().flying = false;
        player.onUpdateAbilities();
        player.getInventory().clearContent();
        player.setExperienceLevels(0);
        player.setExperiencePoints(0);
        player.setHealth(player.getMaxHealth());
        player.getFoodData().setFoodLevel(FoodConstants.MAX_FOOD);
        player.getFoodData().setSaturation(FULL_SATURATION);
        player.removeAllEffects();
        player.clearFire();
        player.resetFallDistance();
        player.teleportTo(level, CENTRE_X, this.floor, STAND_Z, Set.of(), NORTH, 0.0F, true);
        player.setDeltaMovement(Vec3.ZERO);
        this.aimAt(
                new Vec3(CENTRE_X, this.floor + 1.8D, 0.0D),
                "The scene before it looked at something of its own");
    }

    private static void give(final ServerPlayer player, final ItemStack... stacks) {
        for (int slot = 0; slot < stacks.length; slot++) {
            player.getInventory().setItem(slot, stacks[slot]);
        }
    }

    private void placeWornPickaxe(final ServerPlayer player) {
        for (BlockPos pos :
                BlockPos.betweenClosed(
                        this.target.offset(-1, -1, 0), this.target.offset(1, 1, 0))) {
            // Cobblestone would earn an advancement whenever it reaches the player.
            player.level().setBlockAndUpdate(pos, Blocks.ANDESITE.defaultBlockState());
        }
        final ItemStack pickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
        pickaxe.setDamageValue(pickaxe.getMaxDamage() - 1);
        give(player, pickaxe);
        this.aimAt(Vec3.atCenterOf(this.target), "The pickaxe needs a block in front of it");
    }

    private void placeWater(final ServerPlayer player) {
        for (int x = -1; x <= 1; x++) {
            player.level()
                    .setBlockAndUpdate(
                            this.target.offset(x, -2, 0), Blocks.WATER.defaultBlockState());
        }
        give(player, new ItemStack(Items.BUCKET));
        this.aimAt(Vec3.atCenterOf(this.target.below(2)), "The bucket needs water below it");
    }

    private void placeEnchantingTable(final ServerPlayer player) {
        final BlockPos table = this.target.below();
        player.level().setBlockAndUpdate(table, Blocks.ENCHANTING_TABLE.defaultBlockState());
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 1; z++) {
                if (Math.abs(x) == 2 || z == -2) {
                    for (int y = 0; y <= 1; y++) {
                        player.level()
                                .setBlockAndUpdate(
                                        table.offset(x, y, z),
                                        Blocks.BOOKSHELF.defaultBlockState());
                    }
                }
            }
        }
        give(player, new ItemStack(Items.DIAMOND_SWORD));
        this.aimAt(Vec3.atCenterOf(table), "The player clicks the enchanting table");
    }

    private void enchant(final boolean free) {
        this.open(BlockPos.containing(this.aim));
        this.putByKey(0);
        this.glideInWindow(LOWEST_OFFER_X, LOWEST_OFFER_Y);
        ClientGameTestPlayerActions.clickMouse(this.context, InputConstants.MOUSE_BUTTON_LEFT);
        ClientGameTestStages.hold(this.context, RESULT_TICKS);
        this.assertPlayer(
                player -> player.containerMenu.getSlot(0).getItem().isEnchanted() == free,
                "the enchanting table");
    }

    private void placeAnvil(final ServerPlayer player) {
        this.setAnvil(player);
        final ItemStack worked = new ItemStack(Items.DIAMOND_SWORD);
        worked.set(DataComponents.REPAIR_COST, HIGH_REPAIR_COST);
        worked.setDamageValue(worked.getMaxDamage() / 2);
        final ItemStack second = new ItemStack(Items.DIAMOND_SWORD);
        second.setDamageValue(second.getMaxDamage() / 2);
        give(player, worked, second);
        player.setExperienceLevels(ANVIL_LEVELS);
    }

    private void placeRepair(final ServerPlayer player) {
        this.setAnvil(player);
        final ItemStack worn = new ItemStack(Items.GOLDEN_SWORD);
        worn.setDamageValue(worn.getMaxDamage() / 2);
        // Diamonds and iron ingots would earn an advancement.
        give(player, worn, new ItemStack(Items.GOLD_INGOT, INGOTS));
    }

    private void setAnvil(final ServerPlayer player) {
        final BlockPos anvil = this.target.below();
        player.level().setBlockAndUpdate(anvil, Blocks.ANVIL.defaultBlockState());
        this.aimAt(Vec3.atCenterOf(anvil), "The player clicks the anvil");
    }

    private static void wearIron(final ServerPlayer player) {
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
    }

    private void combine(final boolean allowed) {
        this.open(BlockPos.containing(this.aim));
        // The first slot comes last: with an item in it, the name field takes the number keys
        // (AnvilScreen.keyPressed).
        this.putByKey(1);
        this.putByKey(0);
        this.rest();
        ClientGameTestCrafting.clickSlot(
                this.context, ANVIL_RESULT, InputConstants.MOUSE_BUTTON_LEFT);
        this.context.waitTicks(RESULT_TICKS);
        this.assertPlayer(
                player -> player.containerMenu.getCarried().isEmpty() != allowed, "the anvil");
    }

    void open(final BlockPos block) {
        ClientGameTestPlayerActions.useOnBlock(this.context, block);
        this.waitForScreen();
    }

    private void waitForScreen() {
        this.context.waitFor(client -> client.gui.screen() != null, ACTION_TIMEOUT_TICKS);
        this.context.waitTicks(RESULT_TICKS);
    }

    /** Puts a stack into the menu's slot of the same number: the cursor on it, then the key. */
    void putByKey(final int slot) {
        final Vec2 corner =
                this.context.computeOnClient(
                        client -> {
                            final Slot target = client.player.containerMenu.getSlot(slot);
                            return new Vec2(target.x + SLOT_CENTRE, target.y + SLOT_CENTRE);
                        });
        this.glideInWindow((int) corner.x, (int) corner.y);
        // The screen finds the slot under the cursor as it draws a frame.
        this.context.waitTick();
        ClientGameTestPlayerActions.click(this.context, options -> options.keyHotbarSlots[slot]);
        ClientGameTestStages.hold(
                () ->
                        this.context.waitFor(
                                client -> client.player.containerMenu.getSlot(slot).hasItem(),
                                ACTION_TIMEOUT_TICKS));
    }

    /** Shows the tooltip of a stack in the open inventory. */
    void pointAtHotbar(final int slot) {
        this.pointAt(InventoryMenu.USE_ROW_SLOT_START + slot);
    }

    void pointAt(final int menuSlot) {
        final Slot at =
                this.context.computeOnClient(
                        client -> client.player.inventoryMenu.getSlot(menuSlot));
        this.glideInWindow(at.x + SLOT_CENTRE, at.y + SLOT_CENTRE);
    }

    void glideInWindow(final int x, final int y) {
        ClientGameTestMouse.glideTo(
                this.context,
                this.context.computeOnClient(
                        client ->
                                new Vec2(
                                        (client.getWindow().getGuiScaledWidth() - WINDOW_WIDTH) / 2
                                                + x,
                                        (client.getWindow().getGuiScaledHeight() - WINDOW_HEIGHT)
                                                        / 2
                                                + y)));
    }

    void showInventory() {
        this.rest();
        this.context.getInput().pressKey(options -> options.keyInventory);
        this.waitForScreen();
    }

    private void useRepeatedly() {
        ClientGameTestStages.pressCadence(this.context, options -> options.keyUse, CLICK_TICKS);
        for (int use = 0; use < THROWS; use++) {
            this.context.getInput().holdKeyFor(options -> options.keyUse, CLICK_HELD_TICKS);
            this.context.waitTicks(CLICK_TICKS - CLICK_HELD_TICKS);
        }
        this.context.waitTicks(RESULT_TICKS);
    }

    private void eat() {
        this.context.getInput().holdKey(options -> options.keyUse);
        try {
            ClientGameTestWaits.waitForServer(
                    this.context,
                    this.server,
                    minecraftServer ->
                            player(minecraftServer).getFoodData().getFoodLevel() > HUNGRY_FOOD,
                    ACTION_TIMEOUT_TICKS,
                    "the steak is eaten");
        } finally {
            this.context.getInput().releaseKey(options -> options.keyUse);
        }
    }

    private void doubleTapJump() {
        ClientGameTestPlayerActions.click(this.context, options -> options.keyJump);
        this.context.getInput().holdKeyFor(options -> options.keyJump, LIFT_OFF_TICKS);
    }

    private void placeOnPillar(final ServerPlayer player) {
        final BlockPos foot = BlockPos.containing(CENTRE_X, this.floor, STAND_Z);
        for (int y = 0; y < PILLAR_HEIGHT; y++) {
            player.level()
                    .setBlockAndUpdate(foot.above(y), Blocks.STONE_BRICKS.defaultBlockState());
        }
        player.teleportTo(CENTRE_X, this.floor + PILLAR_HEIGHT, STAND_Z);
        this.aimAt(new Vec3(CENTRE_X, this.floor, 0.0D), "A fall needs a height");
    }

    private void walkOffPillar() {
        ClientGameTestStages.allowWalk(
                this.context, "Only a step off the pillar makes the player fall");
        this.context.getInput().holdKey(options -> options.keyUp);
        try {
            this.context.waitFor(
                    client -> client.player.getY() < this.floor + 0.01D, ACTION_TIMEOUT_TICKS);
        } finally {
            this.context.getInput().releaseKey(options -> options.keyUp);
        }
        this.context.waitTicks(RESULT_TICKS);
    }

    private static void setMidnight(final MinecraftServer server) {
        // film-setting: Night Vision only shows at night
        command(server, "time set midnight");
    }

    private static ServerPlayer player(final MinecraftServer server) {
        return server.getPlayerList().getPlayers().getFirst();
    }

    private static void command(final MinecraftServer server, final String command) {
        server.getCommands()
                // Settings only change for a source that is not silent (ConfigCommand).
                .performPrefixedCommand(server.createCommandSourceStack(), command);
    }

    private static void check(final boolean condition, final String failure) {
        if (!condition) {
            throw new AssertionError(failure);
        }
    }
}
