package io.github.brainage04.admintoolkit.gametest;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.tree.CommandNode;
import io.github.brainage04.admintoolkit.config.AdminToolkitConfig;
import io.github.brainage04.admintoolkit.config.AdminToolkitConfigManager;
import io.github.brainage04.admintoolkit.config.EnumToggle;
import io.github.brainage04.admintoolkit.enchantment.MaxEnchantment;
import io.github.brainage04.admintoolkit.util.IShownAbilities;
import io.github.brainage04.brainagelib.gametest.CommandAnswers;
import io.github.brainage04.brainagelib.gametest.GameTestPlayer;
import io.github.brainage04.brainagelib.platform.IServerPlatform;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.commands.FunctionCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.Difficulty;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public final class AdminToolkitGameTests {
    private static final int TRIDENT_LANDING_TICKS = 20;
    private static final Map<ServerPlayer, GameTestPlayer> JOINED_PLAYERS = new IdentityHashMap<>();
    private static final Map<String, String> KIT_NAMES =
            Map.ofEntries(
                    Map.entry("netherite", "Netherite"),
                    Map.entry("diamond", "Diamond"),
                    Map.entry("ranged", "Ranged"),
                    Map.entry("elytra", "Elytra"),
                    Map.entry("starter", "Starter"),
                    Map.entry("barebones", "Barebones"),
                    Map.entry("bow", "Bow"),
                    Map.entry("classic", "Classic"),
                    Map.entry("instant_crossbow", "Instant Crossbow"),
                    Map.entry("instant_firework_crossbow", "Instant Firework Crossbow"),
                    Map.entry("uhc", "UHC"));

    /// The hotbar, the off hand, then the worn armour from head to feet, `-` for an empty slot.
    private static final Map<String, String> KIT_ORDER =
            Map.ofEntries(
                    Map.entry(
                            "netherite",
                            "netherite_sword netherite_axe netherite_shovel netherite_pickaxe netherite_spear mace - - - shield netherite_helmet netherite_chestplate netherite_leggings netherite_boots"),
                    Map.entry(
                            "diamond",
                            "diamond_sword diamond_axe diamond_shovel diamond_pickaxe diamond_spear mace - - - shield diamond_helmet diamond_chestplate diamond_leggings diamond_boots"),
                    Map.entry("ranged", "crossbow trident bow - - - - - - - - - - -"),
                    Map.entry("elytra", "- - - firework_rocket - - - - - - - elytra - -"),
                    Map.entry(
                            "starter",
                            "stone_sword stone_axe stone_shovel stone_pickaxe - cooked_beef - - - - leather_helmet leather_chestplate leather_leggings leather_boots"),
                    Map.entry(
                            "barebones",
                            "iron_sword iron_axe - - cooked_beef golden_apple - - - shield iron_helmet iron_chestplate iron_leggings iron_boots"),
                    Map.entry(
                            "bow",
                            "- - bow - cooked_beef golden_apple - - - - leather_helmet leather_chestplate leather_leggings leather_boots"),
                    Map.entry(
                            "classic",
                            "iron_sword fishing_rod bow iron_axe cooked_beef golden_apple - cobblestone - shield iron_helmet iron_chestplate iron_leggings iron_boots"),
                    Map.entry(
                            "instant_crossbow",
                            "crossbow - - - cooked_beef golden_apple - - - - diamond_helmet diamond_chestplate diamond_leggings diamond_boots"),
                    Map.entry(
                            "instant_firework_crossbow",
                            "crossbow firework_rocket firework_rocket firework_rocket cooked_beef golden_apple firework_rocket firework_rocket firework_rocket - diamond_helmet diamond_chestplate diamond_leggings diamond_boots"),
                    Map.entry(
                            "uhc",
                            "diamond_sword fishing_rod bow diamond_pickaxe cooked_beef golden_apple lava_bucket cobblestone water_bucket shield diamond_helmet diamond_chestplate diamond_leggings diamond_boots"));

    private static final EquipmentSlot[] ARMOUR = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private AdminToolkitGameTests() {}

    public static void runIsolated(
            final GameTestHelper helper, final Consumer<GameTestHelper> test) {
        final MinecraftServer server = helper.getLevel().getServer();
        final GameRules original = server.getGameRules().copy(helper.getLevel().enabledFeatures());
        try {
            test.accept(helper);
        } finally {
            server.getGameRules().setAll(original, server);
        }
    }

    public static void itemAndConsumptionRulesChangeRuntimeBehavior(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Zombie user = EntityTypes.ZOMBIE.create(level, EntitySpawnReason.COMMAND);
        assertTrue(user != null, "Expected to create a zombie");
        final ItemStack apples = new ItemStack(Items.APPLE, 3);
        final Consumable consumable = apples.get(DataComponents.CONSUMABLE);
        assertTrue(consumable != null, "Expected apples to have a consumable component");
        try {
            AdminToolkitConfigManager.config().set(EnumToggle.USE_UP_ITEMS, true);
            apples.consume(1, user);
            assertEquals(2, apples.getCount(), "Expected vanilla item consumption");
            AdminToolkitConfigManager.config().set(EnumToggle.USE_UP_ITEMS, false);
            apples.consume(1, user);
            assertEquals(
                    2, apples.getCount(), "Expected disabled item decrement to preserve the stack");

            AdminToolkitConfigManager.config().set(EnumToggle.INSTANT_CONSUME, false);
            assertTrue(consumable.consumeTicks() > 1, "Expected vanilla consumption duration");
            AdminToolkitConfigManager.config().set(EnumToggle.INSTANT_CONSUME, true);
            assertEquals(1, consumable.consumeTicks(), "Expected one-tick consumption");
        } finally {
            resetRules(helper);
        }
        helper.succeed();
    }

    /// Uses a zombie rather than a mock player: mock players report creative mode, which skips
    /// durability loss anyway.
    public static void durabilityRulePreventsItemDamage(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Zombie user = EntityTypes.ZOMBIE.create(level, EntitySpawnReason.COMMAND);
        assertTrue(user != null, "Expected to create a zombie");
        final ItemStack pickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
        final ItemStack chestplate = new ItemStack(Items.IRON_CHESTPLATE);
        user.setItemSlot(EquipmentSlot.MAINHAND, pickaxe);
        user.setItemSlot(EquipmentSlot.CHEST, chestplate);
        try {
            AdminToolkitConfigManager.config().set(EnumToggle.DURABILITY, false);
            pickaxe.hurtAndBreak(5, user, EquipmentSlot.MAINHAND);
            chestplate.hurtAndBreak(5, user, EquipmentSlot.CHEST);
            assertEquals(
                    0,
                    pickaxe.getDamageValue(),
                    "Expected switching off durability to preserve the held tool");
            assertEquals(
                    0,
                    chestplate.getDamageValue(),
                    "Expected switching off durability to preserve the worn armour");

            AdminToolkitConfigManager.config().set(EnumToggle.DURABILITY, true);
            pickaxe.hurtAndBreak(5, user, EquipmentSlot.MAINHAND);
            chestplate.hurtAndBreak(5, user, EquipmentSlot.CHEST);
            assertEquals(
                    5,
                    pickaxe.getDamageValue(),
                    "Expected vanilla durability loss on the held tool");
            assertEquals(
                    5,
                    chestplate.getDamageValue(),
                    "Expected vanilla durability loss on the worn armour");
        } finally {
            resetRules(helper);
        }
        helper.succeed();
    }

    public static void bucketRulePreservesSourceWithoutDuplicatingResults(
            final GameTestHelper helper) {
        final ServerPlayer player = survivalPlayer(helper);
        try {
            assertTrue(!player.hasInfiniteMaterials(), "Expected survival bucket consumption");
            for (boolean preserveItems : List.of(false, true)) {
                AdminToolkitConfigManager.config().set(EnumToggle.USE_UP_ITEMS, !preserveItems);
                AdminToolkitConfigManager.config().set(EnumToggle.USE_UP_BUCKETS, true);
                player.getInventory().clearContent();
                ItemStack source = new ItemStack(Items.BUCKET);
                ItemStack result =
                        ItemUtils.createFilledResult(
                                source, player, new ItemStack(Items.WATER_BUCKET));
                assertTrue(
                        result.is(Items.WATER_BUCKET) && source.isEmpty(),
                        "Expected only the bucket rule, not the item rule, to preserve a bucket");

                AdminToolkitConfigManager.config().set(EnumToggle.USE_UP_BUCKETS, false);
                source = new ItemStack(Items.BUCKET, 2);
                result =
                        ItemUtils.createFilledResult(
                                source, player, new ItemStack(Items.WATER_BUCKET));
                assertTrue(result == source, "Expected to keep holding the source buckets");
                assertEquals(2, source.getCount(), "Expected source bucket count to be preserved");
                assertEquals(
                        1,
                        player.getInventory().countItem(Items.WATER_BUCKET),
                        "Expected a filled bucket");
                ItemUtils.createFilledResult(source, player, new ItemStack(Items.WATER_BUCKET));
                assertEquals(
                        1,
                        player.getInventory().countItem(Items.WATER_BUCKET),
                        "Expected repeated filling not to duplicate a filled bucket already in inventory");
            }
        } finally {
            resetRules(helper);
            removePlayer(player);
        }
        helper.succeed();
    }

    public static void preservedAmmunitionCannotBePickedUp(final GameTestHelper helper) {
        final ServerPlayer player = survivalPlayer(helper);
        try {
            player.getInventory().clearContent();
            player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
            player.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.ARROW, 3));
            AdminToolkitConfigManager.config().set(EnumToggle.USE_UP_ITEMS, false);
            final Arrow preserved = shootArrow(helper, player);
            assertEquals(
                    3,
                    player.getOffhandItem().getCount(),
                    "Expected firing not to consume ammunition");
            AdminToolkitConfigManager.config().set(EnumToggle.USE_UP_ITEMS, true);
            preserved.setNoPhysics(true);
            preserved.playerTouch(player);
            assertTrue(
                    !preserved.isRemoved(),
                    "Expected the preserved arrow not to be picked up after disabling the rule");
            assertEquals(
                    3, player.getOffhandItem().getCount(), "Expected no duplicated ammunition");
            preserved.discard();

            final Arrow ordinary = shootArrow(helper, player);
            assertEquals(
                    2,
                    player.getOffhandItem().getCount(),
                    "Expected vanilla ammunition consumption");
            ordinary.setNoPhysics(true);
            ordinary.playerTouch(player);
            assertTrue(ordinary.isRemoved(), "Expected vanilla arrow pickup");
            assertEquals(
                    3,
                    player.getOffhandItem().getCount(),
                    "Expected the fired arrow to return to the stack");
            ordinary.discard();

            player.getInventory().clearContent();
            helper.setBlock(new BlockPos(1, 1, 1), Blocks.STONE);
            player.setXRot(90.0F);
            AdminToolkitConfigManager.config().set(EnumToggle.USE_UP_ITEMS, false);
            final ThrownTrident copy = landedTrident(helper, player);
            copy.playerTouch(player);
            assertEquals(
                    1,
                    player.getInventory().countItem(Items.TRIDENT),
                    "Expected a trident that stays in the hand not to be picked up as well");
            copy.discard();
            AdminToolkitConfigManager.config().set(EnumToggle.USE_UP_ITEMS, true);
            final ThrownTrident thrown = landedTrident(helper, player);
            assertEquals(
                    0, player.getInventory().countItem(Items.TRIDENT), "Expected a vanilla throw");
            thrown.playerTouch(player);
            assertEquals(
                    1,
                    player.getInventory().countItem(Items.TRIDENT),
                    "Expected the thrown trident back");
        } finally {
            helper.getLevel()
                    .getEntitiesOfClass(
                            AbstractArrow.class,
                            player.getBoundingBox().inflate(4),
                            arrow -> arrow.getOwner() == player)
                    .forEach(AbstractArrow::discard);
            resetRules(helper);
            removePlayer(player);
        }
        helper.succeed();
    }

    private static Arrow shootArrow(final GameTestHelper helper, final ServerPlayer player) {
        final ItemStack bow = player.getMainHandItem();
        assertTrue(
                bow.getItem()
                        .releaseUsing(
                                bow, helper.getLevel(), player, bow.getUseDuration(player) - 20),
                "Expected a fully drawn bow to fire");
        final List<Arrow> arrows =
                helper.getLevel()
                        .getEntitiesOfClass(
                                Arrow.class,
                                player.getBoundingBox().inflate(4),
                                arrow -> arrow.getOwner() == player && !arrow.isRemoved());
        assertEquals(1, arrows.size(), "Expected one fired arrow");
        return arrows.getFirst();
    }

    private static ThrownTrident landedTrident(
            final GameTestHelper helper, final ServerPlayer player) {
        player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
        final ItemStack held = player.getMainHandItem();
        assertTrue(
                held.getItem()
                        .releaseUsing(
                                held, helper.getLevel(), player, held.getUseDuration(player) - 20),
                "Expected a drawn trident to be thrown");
        final List<ThrownTrident> tridents =
                helper.getLevel()
                        .getEntitiesOfClass(
                                ThrownTrident.class,
                                player.getBoundingBox().inflate(4),
                                trident -> trident.getOwner() == player && !trident.isRemoved());
        assertEquals(1, tridents.size(), "Expected one thrown trident");
        for (int tick = 0; tick < TRIDENT_LANDING_TICKS; tick++) {
            tridents.getFirst().tick();
        }
        return tridents.getFirst();
    }

    /// A returning Loyalty trident is handed back by `ThrownTrident.tryPickup` even when its pickup
    /// is DISALLOWED. With `use_up_items` off the throw keeps the trident in hand, so the returned
    /// one must vanish instead of becoming a second trident.
    public static void preservedLoyaltyTridentIsNotDuplicated(final GameTestHelper helper) {
        final ServerPlayer player = survivalPlayer(helper);
        try {
            player.getInventory().clearContent();
            final ItemStack trident = new ItemStack(Items.TRIDENT);
            trident.enchant(enchantment(helper, Enchantments.LOYALTY), 3);
            player.setItemSlot(EquipmentSlot.MAINHAND, trident);
            AdminToolkitConfigManager.config().set(EnumToggle.USE_UP_ITEMS, false);
            final ItemStack held = player.getMainHandItem();
            assertTrue(
                    held.getItem()
                            .releaseUsing(
                                    held,
                                    helper.getLevel(),
                                    player,
                                    held.getUseDuration(player) - 20),
                    "Expected a fully charged trident to be thrown");
            final List<ThrownTrident> tridents =
                    helper.getLevel()
                            .getEntitiesOfClass(
                                    ThrownTrident.class,
                                    player.getBoundingBox().inflate(4),
                                    entity -> entity.getOwner() == player && !entity.isRemoved());
            assertEquals(1, tridents.size(), "Expected one thrown trident");
            assertEquals(
                    1,
                    player.getInventory().countItem(Items.TRIDENT),
                    "Expected the throw not to consume the trident");
            final ThrownTrident returning = tridents.getFirst();
            returning.setNoPhysics(true);
            returning.playerTouch(player);
            assertTrue(
                    returning.isRemoved(),
                    "Expected the returning trident to vanish on reaching its owner");
            assertEquals(
                    1,
                    player.getInventory().countItem(Items.TRIDENT),
                    "Expected no second trident from the return");
        } finally {
            helper.getLevel()
                    .getEntitiesOfClass(
                            AbstractArrow.class,
                            player.getBoundingBox().inflate(4),
                            arrow -> arrow.getOwner() == player)
                    .forEach(AbstractArrow::discard);
            resetRules(helper);
            removePlayer(player);
        }
        helper.succeed();
    }

    public static void lootKitsGivePackContents(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ServerPlayer player = survivalPlayer(helper);
        final CommandSourceStack source =
                server.createCommandSourceStack().withEntity(player).withSuppressedOutput();
        final Inventory inventory = player.getInventory();
        try {
            run(server, source, "kit starter");
            findItem(player, Items.STONE_PICKAXE);
            findItem(player, Items.LEATHER_BOOTS);
            assertEquals(64, inventory.countItem(Items.COOKED_BEEF), "Starter food");
            inventory.clearContent();
            run(server, source, "kit barebones");
            findItem(player, Items.SHIELD);
            assertTrue(
                    findItem(player, Items.IRON_AXE).has(DataComponents.UNBREAKABLE),
                    "Barebones axe");
            inventory.clearContent();
            run(server, source, "kit classic");
            findItem(player, Items.FISHING_ROD);
            assertEquals(32, inventory.countItem(Items.ARROW), "Classic arrows");
            inventory.clearContent();
            run(server, source, "kit bow");
            assertEquals(
                    1,
                    level(helper, Enchantments.INFINITY, findItem(player, Items.BOW)),
                    "Infinity bow");
            assertEquals(1, inventory.countItem(Items.ARROW), "Infinity arrow");
            inventory.clearContent();
            run(server, source, "kit instant_crossbow");
            assertEquals(
                    6,
                    level(helper, Enchantments.QUICK_CHARGE, findItem(player, Items.CROSSBOW)),
                    "Instant crossbow");
            assertEquals(512, inventory.countItem(Items.ARROW), "Split arrows");
            inventory.clearContent();
            run(server, source, "kit instant_firework_crossbow");
            assertEquals(512, inventory.countItem(Items.FIREWORK_ROCKET), "Split rockets");
            assertEquals(
                    7,
                    findItem(player, Items.FIREWORK_ROCKET)
                            .get(DataComponents.FIREWORKS)
                            .explosions()
                            .size(),
                    "Rocket explosions");
            inventory.clearContent();
            run(server, source, "kit uhc");
            final int sharpness =
                    level(helper, Enchantments.SHARPNESS, findItem(player, Items.DIAMOND_SWORD));
            assertTrue(sharpness >= 3 && sharpness <= 5, "UHC Sharpness");
            assertEquals(15, inventory.countItem(Items.BOOKSHELF), "UHC bookshelves");
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    /** A client without the mod has no names for the mod's keys, so each needs its fallback. */
    private static void assertReadableWithoutTheMod(final Component message) {
        if (message.getContents() instanceof TranslatableContents contents
                && contents.getKey().contains("admintoolkit")) {
            assertTrue(
                    contents.getFallback() != null
                            && !contents.getFallback().equals(contents.getKey()),
                    "No English fallback for " + contents.getKey());
        }
        message.getSiblings().forEach(AdminToolkitGameTests::assertReadableWithoutTheMod);
    }

    public static void messagesShowProperNames(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final Difficulty difficulty = helper.getLevel().getDifficulty();
        final ServerScoreboard board = server.getScoreboard();
        final ServerPlayer player = survivalPlayer(helper);
        final ServerPlayer other = survivalPlayer(helper);
        final CommandSourceStack operator =
                player.createCommandSourceStack().withPermission(PermissionSet.ALL_PERMISSIONS);
        final Set<String> kits =
                server
                        .getCommands()
                        .getDispatcher()
                        .getRoot()
                        .getChild("kit")
                        .getChildren()
                        .stream()
                        .map(CommandNode::getName)
                        .collect(Collectors.toSet());
        assertTrue(kits.equals(KIT_NAMES.keySet()), "Expected a name for each kit of " + kits);
        final List<Map.Entry<String, String>> answers = new ArrayList<>();
        KIT_NAMES.forEach(
                (kit, name) ->
                        answers.add(
                                Map.entry(
                                        "kit " + kit,
                                        "Gave the "
                                                + name
                                                + " kit to "
                                                + player.getScoreboardName())));
        answers.add(Map.entry("setupgamerules sandbox", "Applied the Sandbox preset."));
        answers.add(Map.entry("nightvision", "Night Vision is now On."));
        answers.add(Map.entry("nightvision", "Night Vision is now Off."));
        answers.add(Map.entry("setupgamerules survival", "Applied the Survival preset."));
        answers.add(
                Map.entry(
                        "setupgamerules brainage",
                        "Scoreboard objective [Diamond Ore Mined] has a different criterion."));
        final Objective taken =
                board.addObjective(
                        "admintoolkit.diamond_ore_mined",
                        ObjectiveCriteria.DEATH_COUNT,
                        Component.literal("Diamond Ore Mined"),
                        ObjectiveCriteria.RenderType.INTEGER,
                        true,
                        null);
        final GameTestPlayer fixture = JOINED_PLAYERS.get(player);
        final List<String> wrong = new ArrayList<>();
        try {
            for (final Map.Entry<String, String> expected : answers) {
                player.getInventory().clearContent();
                fixture.clearMessages();
                run(server, operator, expected.getKey());
                if (!fixture.received("[AdminToolkit] " + expected.getValue())) {
                    wrong.add("/" + expected.getKey() + ": " + fixture.messageTexts());
                }
                fixture.messages().forEach(AdminToolkitGameTests::assertReadableWithoutTheMod);
            }
            assertTrue(wrong.isEmpty(), "Expected proper names, got " + wrong);
            final String tag = "admintoolkit-kit-" + player.getUUID();
            player.addTag(tag);
            other.addTag(tag);
            fixture.clearMessages();
            run(server, operator, "kit uhc @a[tag=" + tag + "]");
            assertTrue(
                    fixture.received("[AdminToolkit] Gave the UHC kit to 2 players"),
                    "Expected one answer for both players, got " + fixture.messageTexts());
        } finally {
            board.removeObjective(taken);
            server.setDifficulty(difficulty, true);
            resetRules(helper);
            removePlayer(other);
            removePlayer(player);
        }
        helper.succeed();
    }

    public static void nightVisionFollowsPlayerToggle(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ServerPlayer player = survivalPlayer(helper);
        final CommandSourceStack admin = server.createCommandSourceStack();
        final CommandSourceStack source =
                admin.withEntity(player).withPermission(PermissionSet.NO_PERMISSIONS);
        try {
            run(server, admin, "admintoolkit config allow_night_vision disable");
            run(server, source, "nightvision");
            assertTrue(!player.hasEffect(MobEffects.NIGHT_VISION), "Disabled by server");
            run(server, admin, "admintoolkit config allow_night_vision enable");
            run(server, source, "nightvision");
            final MobEffectInstance effect = player.getEffect(MobEffects.NIGHT_VISION);
            assertTrue(
                    effect != null && effect.isInfiniteDuration(),
                    "Expected infinite Night Vision");
            player.removeEffect(MobEffects.NIGHT_VISION);
            player.tick();
            assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "Restore cleared effect");
            run(server, source, "nightvision");
            player.tick();
            assertTrue(!player.hasEffect(MobEffects.NIGHT_VISION), "Toggle off");
            run(server, source, "nightvision");
            run(server, admin, "admintoolkit config allow_night_vision disable");
            player.tick();
            assertTrue(!player.hasEffect(MobEffects.NIGHT_VISION), "Revoke Night Vision");
        } finally {
            resetRules(helper);
            removePlayer(player);
        }
        helper.succeed();
    }

    public static void brainagePresetTracksDiamondOre(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final MinecraftServer server = level.getServer();
        final CommandSourceStack source = server.createCommandSourceStack().withSuppressedOutput();
        final ServerScoreboard board = server.getScoreboard();
        final List<Objective> original = List.copyOf(board.getObjectives());
        final Difficulty difficulty = level.getDifficulty();
        final Objective below = board.getDisplayObjective(DisplaySlot.BELOW_NAME);
        final Objective list = board.getDisplayObjective(DisplaySlot.LIST);
        final Objective sidebar = board.getDisplayObjective(DisplaySlot.SIDEBAR);
        final ServerPlayer player = survivalPlayer(helper);
        try {
            final Objective serversOwn =
                    board.addObjective(
                            "Deaths",
                            ObjectiveCriteria.DUMMY,
                            Component.literal("Deaths"),
                            ObjectiveCriteria.RenderType.INTEGER,
                            false,
                            null);
            run(server, source, "setupgamerules brainage");
            assertTrue(
                    board.getDisplayObjective(DisplaySlot.BELOW_NAME) == below
                            && board.getDisplayObjective(DisplaySlot.LIST) == list,
                    "Expected a server's own objective of another kind to stop the preset");
            board.removeObjective(serversOwn);

            run(server, source, "setupgamerules brainage");
            final GameRules rules = server.getGameRules();
            assertTrue(level.getDifficulty() == Difficulty.HARD, "Expected Hard difficulty");
            assertTrue(rules.get(GameRules.KEEP_INVENTORY), "Keep inventory");
            for (final GameRule<Boolean> rule :
                    List.of(
                            GameRules.BLOCK_EXPLOSION_DROP_DECAY,
                            GameRules.ELYTRA_MOVEMENT_CHECK,
                            GameRules.LOCATOR_BAR,
                            GameRules.MOB_EXPLOSION_DROP_DECAY,
                            GameRules.MOB_GRIEFING,
                            GameRules.PLAYER_MOVEMENT_CHECK,
                            GameRules.SPAWN_PHANTOMS)) {
                assertTrue(!rules.get(rule), "Expected disabled rule: " + rule);
            }
            assertEquals(10, rules.get(GameRules.PLAYERS_SLEEPING_PERCENTAGE), "Sleep percentage");
            assertEquals(0, rules.get(GameRules.RESPAWN_RADIUS), "Spawn radius");
            assertTrue(
                    board.getDisplayObjective(DisplaySlot.LIST).getCriteria()
                            == ObjectiveCriteria.HEALTH,
                    "Health in list");
            assertTrue(
                    board.getDisplayObjective(DisplaySlot.BELOW_NAME).getCriteria()
                            == ObjectiveCriteria.DEATH_COUNT,
                    "Deaths below name");
            final Objective diamonds = board.getDisplayObjective(DisplaySlot.SIDEBAR);
            assertTrue(
                    diamonds.getDisplayName().getString().equals("Diamond Ore Mined"),
                    "Diamond sidebar");
            for (final Objective objective :
                    List.of(diamonds, board.getObjective("Kills"), board.getObjective("Deaths"))) {
                assertEquals(
                        0, board.getPlayerScoreInfo(player, objective).value(), "Initial score");
            }
            final ServerPlayer newcomer = survivalPlayer(helper);
            try {
                assertEquals(
                        0,
                        board.getPlayerScoreInfo(newcomer, diamonds).value(),
                        "New player on sidebar");
            } finally {
                board.resetAllPlayerScores(newcomer);
                removePlayer(newcomer);
            }
            final ItemStack pick = new ItemStack(Items.DIAMOND_PICKAXE);
            final BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
            for (final Block block :
                    List.of(Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, Blocks.STONE)) {
                block.playerDestroy(level, player, pos, block.defaultBlockState(), null, pick);
            }
            pick.enchant(enchantment(helper, Enchantments.SILK_TOUCH), 1);
            Blocks.DIAMOND_ORE.playerDestroy(
                    level, player, pos, Blocks.DIAMOND_ORE.defaultBlockState(), null, pick);
            run(server, source, "setupgamerules brainage");
            assertEquals(
                    2,
                    board.getPlayerScoreInfo(player, diamonds).value(),
                    "Count both ores without Silk Touch and retain scores");
        } finally {
            server.setDifficulty(difficulty, true);
            board.resetAllPlayerScores(player);
            for (final Objective objective : List.copyOf(board.getObjectives())) {
                if (!original.contains(objective)) {
                    board.removeObjective(objective);
                }
            }
            board.setDisplayObjective(DisplaySlot.BELOW_NAME, below);
            board.setDisplayObjective(DisplaySlot.LIST, list);
            board.setDisplayObjective(DisplaySlot.SIDEBAR, sidebar);
            removePlayer(player);
        }
        helper.succeed();
    }

    public static void scoreboardTracksHealthDeathsAndPlayerKills(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ServerScoreboard scoreboard = server.getScoreboard();
        final List<Objective> originalObjectives = List.copyOf(scoreboard.getObjectives());
        final Objective belowName = scoreboard.getDisplayObjective(DisplaySlot.BELOW_NAME);
        final Objective list = scoreboard.getDisplayObjective(DisplaySlot.LIST);
        final Objective sidebar = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
        final ServerPlayer killer = survivalPlayer(helper);
        final ServerPlayer victim = survivalPlayer(helper);
        try {
            server.getGameRules().set(GameRules.PVP, true, server);
            run(
                    server,
                    server.createCommandSourceStack().withSuppressedOutput(),
                    "setupscoreboard");
            final Objective health = scoreboard.getObjective("Health");
            final Objective deaths = scoreboard.getObjective("Deaths");
            final Objective kills = scoreboard.getObjective("Kills");
            assertTrue(
                    health != null
                            && health.getCriteria() == ObjectiveCriteria.HEALTH
                            && scoreboard.getDisplayObjective(DisplaySlot.BELOW_NAME) == health,
                    "Expected health below player names");
            assertTrue(
                    deaths != null
                            && deaths.getCriteria() == ObjectiveCriteria.DEATH_COUNT
                            && scoreboard.getDisplayObjective(DisplaySlot.LIST) == deaths,
                    "Expected deaths in the player list");
            assertTrue(
                    kills != null
                            && kills.getCriteria() == ObjectiveCriteria.KILL_COUNT_PLAYERS
                            && scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR) == kills,
                    "Expected player kills in the sidebar");
            killer.setHealth(7.0F);
            killer.doTick();
            assertEquals(
                    7,
                    scoreboard.getPlayerScoreInfo(killer, health).value(),
                    "Expected health to update from the player");
            assertTrue(
                    victim.hurtServer(
                            helper.getLevel(),
                            victim.damageSources().playerAttack(killer),
                            1000.0F),
                    "Expected lethal player damage");
            assertEquals(
                    1,
                    scoreboard.getPlayerScoreInfo(victim, deaths).value(),
                    "Expected a death to increment Deaths");
            assertEquals(
                    1,
                    scoreboard.getPlayerScoreInfo(killer, kills).value(),
                    "Expected a player kill to increment Kills");
            run(
                    server,
                    server.createCommandSourceStack().withSuppressedOutput(),
                    "setupscoreboard");
            assertTrue(
                    scoreboard.getObjective("Kills") == kills,
                    "Expected repeated setup to reuse the objective");
            assertEquals(
                    1,
                    scoreboard.getPlayerScoreInfo(killer, kills).value(),
                    "Expected repeated setup to retain scores");
        } finally {
            scoreboard.resetAllPlayerScores(killer);
            scoreboard.resetAllPlayerScores(victim);
            for (Objective objective : List.copyOf(scoreboard.getObjectives())) {
                if (!originalObjectives.contains(objective)) {
                    scoreboard.removeObjective(objective);
                }
            }
            scoreboard.setDisplayObjective(DisplaySlot.BELOW_NAME, belowName);
            scoreboard.setDisplayObjective(DisplaySlot.LIST, list);
            scoreboard.setDisplayObjective(DisplaySlot.SIDEBAR, sidebar);
            removePlayer(killer);
            removePlayer(victim);
        }
        helper.succeed();
    }

    /// A server's own objective of another kind stops `/setupscoreboard` instead of being displayed
    /// with the wrong criterion.
    public static void setupScoreboardRejectsConflictingObjective(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ServerScoreboard board = server.getScoreboard();
        final List<Objective> original = List.copyOf(board.getObjectives());
        final Objective belowName = board.getDisplayObjective(DisplaySlot.BELOW_NAME);
        final Objective list = board.getDisplayObjective(DisplaySlot.LIST);
        final Objective sidebar = board.getDisplayObjective(DisplaySlot.SIDEBAR);
        final ServerPlayer player = survivalPlayer(helper);
        final CommandSourceStack operator =
                player.createCommandSourceStack().withPermission(PermissionSet.ALL_PERMISSIONS);
        final Objective conflicting =
                board.addObjective(
                        "Deaths",
                        ObjectiveCriteria.DUMMY,
                        Component.literal("Deaths"),
                        ObjectiveCriteria.RenderType.INTEGER,
                        false,
                        null);
        try {
            expectAnswer(
                    player,
                    operator,
                    "setupscoreboard",
                    "Scoreboard objective [Deaths] has a different criterion.");
            final List<Objective> after = List.copyOf(board.getObjectives());
            assertTrue(
                    after.size() == original.size() + 1
                            && after.containsAll(original)
                            && after.contains(conflicting),
                    "Expected a conflicting objective to stop the scoreboard setup");
            assertTrue(
                    board.getDisplayObjective(DisplaySlot.BELOW_NAME) == belowName
                            && board.getDisplayObjective(DisplaySlot.LIST) == list
                            && board.getDisplayObjective(DisplaySlot.SIDEBAR) == sidebar,
                    "Expected a conflicting objective not to change the displayed objectives");
        } finally {
            board.resetAllPlayerScores(player);
            for (final Objective objective : List.copyOf(board.getObjectives())) {
                if (!original.contains(objective)) {
                    board.removeObjective(objective);
                }
            }
            board.setDisplayObjective(DisplaySlot.BELOW_NAME, belowName);
            board.setDisplayObjective(DisplaySlot.LIST, list);
            board.setDisplayObjective(DisplaySlot.SIDEBAR, sidebar);
            removePlayer(player);
        }
        helper.succeed();
    }

    public static void maxEnchantResolvesConflictsByPreference(final GameTestHelper helper) {
        final HolderLookup.RegistryLookup<Enchantment> enchantments = enchantments(helper);
        final List<List<Identifier>> rankings = AdminToolkitConfig.DEFAULT_RANKINGS;

        final ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(enchantment(helper, Enchantments.SMITE), 1);
        final MaxEnchantment.Result ranked =
                MaxEnchantment.apply(sword, enchantments, rankings, List.of());
        assertEquals(
                5,
                level(helper, Enchantments.SHARPNESS, sword),
                "Expected the ranking to pick Sharpness V");
        assertEquals(
                0,
                level(helper, Enchantments.SMITE, sword),
                "Expected existing enchantments to be replaced");
        assertTrue(
                ranked.conflicts().stream().allMatch(MaxEnchantment.Conflict::decided),
                "Expected every sword conflict to be decided by a ranking");

        final ItemStack preferredSword = new ItemStack(Items.DIAMOND_SWORD);
        MaxEnchantment.apply(
                preferredSword,
                enchantments,
                rankings,
                List.of(enchantment(helper, Enchantments.SMITE)));
        assertEquals(
                5,
                level(helper, Enchantments.SMITE, preferredSword),
                "Expected an explicit preference to beat the ranking");
        assertEquals(
                0,
                level(helper, Enchantments.SHARPNESS, preferredSword),
                "Expected Sharpness to be dropped for Smite");

        final ItemStack bow = new ItemStack(Items.BOW);
        MaxEnchantment.apply(bow, enchantments, rankings, List.of());
        assertEquals(
                1,
                level(helper, Enchantments.INFINITY, bow),
                "Expected Infinity to be ranked above Mending");
        assertEquals(
                0,
                level(helper, Enchantments.MENDING, bow),
                "Expected Mending to be dropped for Infinity");

        final ItemStack crossbow = new ItemStack(Items.CROSSBOW);
        final List<List<Identifier>> withoutCrossbowRanking =
                rankings.stream()
                        .filter(ranking -> !ranking.contains(Enchantments.MULTISHOT.identifier()))
                        .toList();
        final MaxEnchantment.Result unranked =
                MaxEnchantment.apply(crossbow, enchantments, withoutCrossbowRanking, List.of());
        assertTrue(
                unranked.conflicts().stream().anyMatch(conflict -> !conflict.decided()),
                "Expected an unranked Multishot/Piercing conflict to be reported as undecided");

        final ItemStack helmet = new ItemStack(Items.NETHERITE_HELMET);
        MaxEnchantment.apply(helmet, enchantments, rankings, List.of());
        assertEquals(
                0,
                level(helper, Enchantments.BINDING_CURSE, helmet),
                "Expected curses to be left off");

        final ItemStack apple = new ItemStack(Items.APPLE);
        final MaxEnchantment.Result nothing =
                MaxEnchantment.apply(apple, enchantments, rankings, List.of());
        assertTrue(
                nothing.applied().isEmpty() && !apple.isEnchanted(),
                "Expected apples to stay unenchanted");
        helper.succeed();
    }

    public static void hungerAndCooldownRulesAffectPlayers(final GameTestHelper helper) {
        final ServerPlayer player = survivalPlayer(helper);
        try {
            player.getFoodData().setFoodLevel(3);
            AdminToolkitConfigManager.config().set(EnumToggle.HUNGER, true);
            player.getFoodData().tick(player);
            assertEquals(
                    3,
                    player.getFoodData().getFoodLevel(),
                    "Expected hunger to stay low without the rule");
            AdminToolkitConfigManager.config().set(EnumToggle.HUNGER, false);
            player.getFoodData().setSaturation(5.0F);
            player.getFoodData().addExhaustion(10.0F);
            player.getFoodData().tick(player);
            assertEquals(
                    20,
                    player.getFoodData().getFoodLevel(),
                    "Expected switching off hunger to refill hunger");
            assertTrue(
                    player.getFoodData().getSaturationLevel() == 5.0F,
                    "Expected hunger disabling to preserve saturation");

            final ItemStack pearl = new ItemStack(Items.ENDER_PEARL);
            AdminToolkitConfigManager.config().set(EnumToggle.ITEM_COOLDOWNS, false);
            player.getCooldowns().addCooldown(pearl, 20);
            assertTrue(
                    !player.getCooldowns().isOnCooldown(pearl),
                    "Expected switching off item_cooldowns to drop the cooldown");

            final ItemStack shield = new ItemStack(Items.SHIELD);
            final BlocksAttacks blocksAttacks = shield.get(DataComponents.BLOCKS_ATTACKS);
            assertTrue(blocksAttacks != null, "Expected shields to block attacks");
            blocksAttacks.disable(player.level(), player, 5.0F, shield);
            assertTrue(
                    !player.getCooldowns().isOnCooldown(shield),
                    "Expected shields not to be disabled");

            AdminToolkitConfigManager.config().set(EnumToggle.ITEM_COOLDOWNS, true);
            player.getCooldowns().addCooldown(pearl, 20);
            assertTrue(
                    player.getCooldowns().isOnCooldown(pearl),
                    "Expected vanilla cooldowns without the rule");
            blocksAttacks.disable(player.level(), player, 5.0F, shield);
            assertTrue(
                    player.getCooldowns().isOnCooldown(shield),
                    "Expected vanilla shield disabling without the rule");
        } finally {
            resetRules(helper);
            removePlayer(player);
        }
        helper.succeed();
    }

    public static void enchantingRulesWaiveLevelCostsAndCap(final GameTestHelper helper) {
        final ServerPlayer player = survivalPlayer(helper);
        try {
            final EnchantmentMenu table =
                    new EnchantmentMenu(
                            0,
                            player.getInventory(),
                            net.minecraft.world.inventory.ContainerLevelAccess.create(
                                    helper.getLevel(),
                                    helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1))));
            table.getSlot(0).set(new ItemStack(Items.DIAMOND_SWORD));
            table.getSlot(1).set(new ItemStack(Items.LAPIS_LAZULI, 3));
            table.costs[0] = 30;
            player.setExperienceLevels(0);
            assertTrue(
                    !table.clickMenuButton(player, 0),
                    "Expected the level requirement without free_enchanting");
            AdminToolkitConfigManager.config().set(EnumToggle.FREE_ENCHANTING, true);
            assertTrue(
                    table.clickMenuButton(player, 0),
                    "Expected free_enchanting to waive the level requirement");
            assertEquals(
                    3,
                    table.getSlot(1).getItem().getCount(),
                    "Expected free_enchanting to leave the lapis alone");
            assertTrue(
                    table.getSlot(0).getItem().isEnchanted(),
                    "Expected an enchanted diamond sword");

            table.getSlot(0).set(new ItemStack(Items.DIAMOND_SWORD));
            table.getSlot(1).set(ItemStack.EMPTY);
            table.costs[2] = 30;
            assertTrue(
                    table.clickMenuButton(player, 2),
                    "Expected free_enchanting to need no lapis at all");
            assertTrue(
                    table.getSlot(0).getItem().isEnchanted(),
                    "Expected an enchanted sword without lapis");
            assertTrue(
                    table.getSlot(1).getItem().isEmpty(), "Expected the lapis slot to stay empty");

            player.setExperienceLevels(10);
            player.onEnchantmentPerformed(ItemStack.EMPTY, 3);
            assertEquals(10, player.experienceLevel, "Expected free_enchanting to keep levels");

            AdminToolkitConfigManager.config().set(EnumToggle.FREE_ENCHANTING, false);
            player.setExperienceLevels(30);
            table.getSlot(0).set(new ItemStack(Items.DIAMOND_SWORD));
            table.costs[2] = 30;
            assertTrue(
                    !table.clickMenuButton(player, 2),
                    "Expected the table to ask for lapis without free_enchanting");
            table.getSlot(1).set(new ItemStack(Items.LAPIS_LAZULI, 3));
            // A change of either slot works out new offers.
            table.costs[2] = 30;
            assertTrue(
                    table.clickMenuButton(player, 2) && table.getSlot(1).getItem().isEmpty(),
                    "Expected the table to use the lapis up without free_enchanting");

            final AnvilMenu anvil = new AnvilMenu(0, player.getInventory());
            final ItemStack worn = new ItemStack(Items.DIAMOND_SWORD);
            worn.set(DataComponents.REPAIR_COST, 50);
            final ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
            book.enchant(enchantment(helper, Enchantments.SHARPNESS), 1);
            anvil.getSlot(0).set(worn);
            anvil.getSlot(1).set(book);

            anvil.createResult();
            assertTrue(
                    anvil.getSlot(2).getItem().isEmpty(),
                    "Expected vanilla Too Expensive without the rule");
            AdminToolkitConfigManager.config().set(EnumToggle.TOO_EXPENSIVE_LIMIT, false);
            anvil.createResult();
            assertTrue(
                    !anvil.getSlot(2).getItem().isEmpty(),
                    "Expected switching off too_expensive_limit to produce a result");
            assertEquals(39, anvil.getCost(), "Expected the cost to be capped at 39 levels");

            player.setExperienceLevels(0);
            AdminToolkitConfigManager.config().set(EnumToggle.FREE_ENCHANTING, true);
            assertTrue(
                    !anvil.getSlot(2).mayPickup(player),
                    "Expected free_enchanting to leave the anvil's level requirement alone");

            final ItemStack vanishing = new ItemStack(Items.ENCHANTED_BOOK);
            vanishing.enchant(enchantment(helper, Enchantments.VANISHING_CURSE), 1);
            for (int count : new int[] {1, 2}) {
                anvil.getSlot(0).set(new ItemStack(Items.CARVED_PUMPKIN, count));
                anvil.getSlot(1).set(vanishing);
                anvil.createResult();
                assertTrue(
                        anvil.getSlot(2).getItem().isEmpty() == (count > 1),
                        "Expected one book to enchant one pumpkin and no stack, count " + count);
            }
        } finally {
            resetRules(helper);
            removePlayer(player);
        }
        helper.succeed();
    }

    public static void freeAnvilsNeedNoLevelsAndKeepRepairMaterial(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ServerPlayer player = survivalPlayer(helper);
        final AnvilMenu anvil = new AnvilMenu(0, player.getInventory());
        final ItemStack worn = new ItemStack(Items.DIAMOND_SWORD);
        worn.setDamageValue(worn.getMaxDamage() - 1);
        final ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        book.enchant(enchantment(helper, Enchantments.SHARPNESS), 1);
        final ItemStack diamonds = new ItemStack(Items.DIAMOND, 5);
        try {
            player.setExperienceLevels(0);
            anvil.getSlot(0).set(worn.copy());
            anvil.getSlot(1).set(diamonds.copy());
            assertTrue(
                    !anvil.getSlot(2).mayPickup(player),
                    "Expected the anvil to require levels without free_anvils");
            player.setExperienceLevels(30);
            takeResult(anvil, player);
            assertTrue(
                    player.experienceLevel < 30 && anvil.getSlot(1).getItem().getCount() == 1,
                    "Expected vanilla to use up levels and four diamonds");

            run(
                    server,
                    server.createCommandSourceStack(),
                    "admintoolkit config free_anvils enable");
            player.setExperienceLevels(1);
            for (final ItemStack addition : List.of(diamonds, worn, book)) {
                anvil.getSlot(0).set(worn.copy());
                anvil.getSlot(1).set(addition.copy());
                takeResult(anvil, player);
                assertEquals(
                        addition == diamonds ? diamonds.getCount() : 0,
                        anvil.getSlot(1).getItem().getCount(),
                        "Expected only the repair material to stay, after " + addition);
                assertTrue(
                        anvil.getSlot(0).getItem().isEmpty() && player.experienceLevel == 1,
                        "Expected the first item to be used up and the level to stay");
            }
            player.openMenu(
                    new SimpleMenuProvider(
                            (id, inventory, menuPlayer) -> new AnvilMenu(id, inventory),
                            Component.literal("Free anvil")));
            assertTrue(
                    shownAbilities(player).canInstabuild(),
                    "Expected an unmodified client to show the anvil's result as affordable");
        } finally {
            resetRules(helper);
            removePlayer(player);
        }
        helper.succeed();
    }

    private static void takeResult(final AnvilMenu anvil, final ServerPlayer player) {
        assertTrue(
                anvil.getSlot(2).hasItem() && anvil.getSlot(2).mayPickup(player),
                "Expected an anvil result that " + player.experienceLevel + " levels can take");
        anvil.getSlot(2).onTake(player, anvil.getSlot(2).getItem());
    }

    public static void everyKitIsWornAndInOrder(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ServerPlayer player = survivalPlayer(helper);
        final CommandSourceStack source =
                server.createCommandSourceStack().withEntity(player).withSuppressedOutput();
        final Inventory inventory = player.getInventory();
        final List<String> wrong = new ArrayList<>();
        try {
            KIT_ORDER.forEach(
                    (kit, expected) -> {
                        inventory.clearContent();
                        run(server, source, "kit " + kit);
                        final String order = order(player);
                        if (!order.equals(expected)) {
                            wrong.add("\n" + kit + ": " + order + "\ninstead of: " + expected);
                        }
                    });
            assertTrue(wrong.isEmpty(), "Expected every kit in its order, got " + wrong);
            assertTrue(
                    KIT_ORDER.keySet().equals(KIT_NAMES.keySet()),
                    "Expected an order for each kit");

            inventory.clearContent();
            run(server, source, "kit uhc");
            assertTrue(
                    inventory.getItem(28).is(Items.DIAMOND_AXE)
                            && inventory.getItem(34).is(Items.OAK_LOG)
                            && inventory.getItem(11).is(Items.ENCHANTING_TABLE)
                            && inventory.getItem(12).is(Items.BOOKSHELF),
                    "Expected the axe above the fishing rod, the logs above the cobblestone and the bookshelves beside the enchanting table");

            final List<ItemStack> diamond = kit(server, player, "diamond");
            final List<ItemStack> netherite = kit(server, player, "netherite");
            for (int slot = 0; slot < netherite.size(); slot++) {
                assertTrue(
                        diamond.get(slot)
                                .getComponentsPatch()
                                .equals(netherite.get(slot).getComponentsPatch()),
                        "Expected "
                                + diamond.get(slot)
                                + " to be enchanted like "
                                + netherite.get(slot));
            }
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    public static void aKitMovesWhatWasThereToTheEnd(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ServerPlayer player = survivalPlayer(helper);
        final CommandSourceStack source =
                server.createCommandSourceStack().withEntity(player).withSuppressedOutput();
        final Inventory inventory = player.getInventory();
        try {
            inventory.clearContent();
            wearIron(player);
            inventory.setItem(0, new ItemStack(Items.STICK, 3));
            run(server, source, "kit netherite");
            assertTrue(
                    order(player).equals(KIT_ORDER.get("netherite")),
                    "Expected the kit in its order, got " + order(player));
            assertTrue(
                    inventory.getItem(31).is(Items.STICK)
                            && inventory.getItem(31).getCount() == 3
                            && inventory.getItem(32).is(Items.IRON_HELMET)
                            && inventory.getItem(33).is(Items.IRON_CHESTPLATE)
                            && inventory.getItem(34).is(Items.IRON_LEGGINGS)
                            && inventory.getItem(35).is(Items.IRON_BOOTS),
                    "Expected what was there in the last slots, got "
                            + inventory.getNonEquipmentItems());

            inventory.clearContent();
            wearIron(player);
            player.getItemBySlot(EquipmentSlot.HEAD)
                    .enchant(enchantment(helper, Enchantments.BINDING_CURSE), 1);
            run(server, source, "kit netherite");
            assertTrue(
                    player.getItemBySlot(EquipmentSlot.HEAD).is(Items.IRON_HELMET)
                            && player.getItemBySlot(EquipmentSlot.CHEST)
                                    .is(Items.NETHERITE_CHESTPLATE)
                            && inventory.findSlotMatchingItem(
                                            findItem(player, Items.NETHERITE_HELMET))
                                    >= Inventory.SELECTION_SIZE,
                    "Expected Curse of Binding to hold the helmet, and the new one in the inventory");

            player.setGameMode(GameType.CREATIVE);
            run(server, source, "kit netherite");
            assertTrue(
                    player.getItemBySlot(EquipmentSlot.HEAD).is(Items.NETHERITE_HELMET),
                    "Expected a creative player's bound helmet to come off");
            player.setGameMode(GameType.SURVIVAL);

            inventory.clearContent();
            run(server, source, "kit ranged");
            final int arrows = inventory.countItem(Items.ARROW);
            final int shot = arrows / 2;
            findItem(player, Items.ARROW).shrink(shot);
            run(server, source, "kit ranged");
            assertEquals(
                    arrows - shot + arrows,
                    inventory.countItem(Items.ARROW),
                    "Expected the second kit to add its arrows");
            for (int slot = 0; slot < Inventory.SELECTION_SIZE; slot++) {
                assertTrue(
                        !inventory.getItem(slot).is(Items.ARROW),
                        "Expected no arrows in the hotbar, got them in slot " + slot);
            }

            inventory.clearContent();
            wearIron(player);
            for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
                inventory.setItem(slot, new ItemStack(Items.DIRT, 64));
            }
            run(server, source, "kit netherite");
            final List<ItemEntity> dropped =
                    player.level()
                            .getEntitiesOfClass(
                                    ItemEntity.class, player.getBoundingBox().inflate(4));
            final Set<String> onTheGround =
                    dropped.stream().map(drop -> name(drop.getItem())).collect(Collectors.toSet());
            dropped.forEach(ItemEntity::discard);
            assertEquals(
                    Inventory.INVENTORY_SIZE * 64,
                    inventory.countItem(Items.DIRT),
                    "Expected a full inventory to stay as it is");
            assertTrue(
                    onTheGround.equals(
                                    Set.of(
                                            "iron_helmet",
                                            "iron_chestplate",
                                            "iron_leggings",
                                            "iron_boots",
                                            "netherite_sword",
                                            "netherite_axe",
                                            "netherite_shovel",
                                            "netherite_pickaxe",
                                            "netherite_spear",
                                            "mace"))
                            && player.getOffhandItem().is(Items.SHIELD)
                            && player.getItemBySlot(EquipmentSlot.FEET).is(Items.NETHERITE_BOOTS),
                    "Expected everything without a slot at the player's feet, got " + onTheGround);

            inventory.setItem(0, ItemStack.EMPTY);
            wearIron(player);
            player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            player.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
            player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
            inventory.setItem(1, ItemStack.EMPTY);
            run(server, source, "kit elytra");
            assertTrue(
                    inventory.countItem(Items.IRON_CHESTPLATE) == 1,
                    "Expected a free hotbar slot before the ground, got "
                            + inventory.getNonEquipmentItems());
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    private static void wearIron(final ServerPlayer player) {
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
    }

    private static List<ItemStack> kit(
            final MinecraftServer server, final ServerPlayer player, final String name) {
        player.getInventory().clearContent();
        run(
                server,
                server.createCommandSourceStack().withEntity(player).withSuppressedOutput(),
                "kit " + name);
        return carried(player);
    }

    /// The slots that `KIT_ORDER` lists.
    private static List<ItemStack> carried(final ServerPlayer player) {
        final List<ItemStack> stacks = new ArrayList<>();
        for (int slot = 0; slot < Inventory.SELECTION_SIZE; slot++) {
            stacks.add(player.getInventory().getItem(slot));
        }
        stacks.add(player.getOffhandItem());
        for (final EquipmentSlot slot : ARMOUR) {
            stacks.add(player.getItemBySlot(slot));
        }
        return stacks;
    }

    private static String order(final ServerPlayer player) {
        return carried(player).stream()
                .map(stack -> stack.isEmpty() ? "-" : name(stack))
                .collect(Collectors.joining(" "));
    }

    private static String name(final ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
    }

    public static void playerCommandsAffectTheirTargets(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ServerPlayer player = survivalPlayer(helper);
        final CommandSourceStack source =
                server.createCommandSourceStack().withEntity(player).withSuppressedOutput();
        try {
            player.getInventory().clearContent();
            run(server, source, "kit netherite");
            final ItemStack sword = findItem(player, Items.NETHERITE_SWORD);
            assertEquals(
                    5,
                    level(helper, Enchantments.SHARPNESS, sword),
                    "Expected the kit sword to have Sharpness V");
            assertTrue(
                    sword.has(DataComponents.UNBREAKABLE), "Expected kit gear to be unbreakable");
            player.getInventory().clearContent();
            run(server, source, "kit ranged");
            assertTrue(
                    findItem(player, Items.BOW).has(DataComponents.UNBREAKABLE),
                    "Expected an unbreakable ranged weapon");
            assertEquals(
                    64,
                    findItem(player, Items.ARROW).getCount(),
                    "Expected a full stack of arrows");
            player.getInventory().clearContent();
            run(server, source, "kit elytra");
            assertTrue(
                    findItem(player, Items.ELYTRA).has(DataComponents.UNBREAKABLE),
                    "Expected unbreakable elytra");
            final var fireworks =
                    findItem(player, Items.FIREWORK_ROCKET).get(DataComponents.FIREWORKS);
            assertTrue(
                    fireworks != null
                            && fireworks.flightDuration() == 3
                            && fireworks.explosions().isEmpty(),
                    "Expected flight-duration-3 rockets without explosions");

            player.getInventory().clearContent();
            for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
                player.getInventory().setItem(slot, new ItemStack(Items.DIRT, 64));
            }
            run(server, source, "kit elytra");
            final List<ItemEntity> dropped =
                    player.level()
                            .getEntitiesOfClass(
                                    ItemEntity.class, player.getBoundingBox().inflate(4.0));
            try {
                assertTrue(
                        player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA),
                        "Expected the kit elytra to be worn when the inventory is full");
                assertTrue(
                        dropped.stream().anyMatch(item -> item.getItem().is(Items.FIREWORK_ROCKET)),
                        "Expected the kit rockets to drop when the inventory is full");
                assertEquals(
                        64,
                        player.getInventory().getItem(0).getCount(),
                        "Expected the full inventory to stay unchanged");
            } finally {
                dropped.forEach(ItemEntity::discard);
            }

            player.getInventory().clearContent();
            player.getInventory().setSelectedSlot(0);
            player.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD));
            run(server, source, "maxenchant @s minecraft:smite");
            assertEquals(
                    5,
                    level(helper, Enchantments.SMITE, player.getMainHandItem()),
                    "Expected /maxenchant to honour the preference");

            player.getInventory().setItem(0, new ItemStack(Items.APPLE));
            run(server, source, "more");
            assertEquals(
                    64,
                    player.getMainHandItem().getCount(),
                    "Expected /more to fill the held stack");

            player.setHealth(1.0F);
            player.setRemainingFireTicks(100);
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
            player.getFoodData().setFoodLevel(1);
            player.getFoodData().setSaturation(0.0F);
            player.setAirSupply(1);
            player.setTicksFrozen(100);
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, 200));
            run(server, source, "heal");
            assertTrue(
                    player.getHealth() == player.getMaxHealth(),
                    "Expected /heal to restore health");
            assertTrue(
                    !player.hasEffect(MobEffects.POISON) && !player.isOnFire(),
                    "Expected /heal to clear poison and fire");
            assertEquals(
                    20, player.getFoodData().getFoodLevel(), "Expected /heal to restore hunger");
            assertTrue(
                    player.getFoodData().getSaturationLevel() == 20.0F
                            && player.getAirSupply() == player.getMaxAirSupply()
                            && player.getTicksFrozen() == 0
                            && player.hasEffect(MobEffects.SPEED),
                    "Expected /heal to restore saturation and air, thaw and preserve beneficial effects");

            run(server, server.createCommandSourceStack(), "setupgamerules sandbox");
            assertTrue(
                    Stream.of(EnumToggle.values())
                            .allMatch(toggle -> toggle.enabled() != toggle.vanilla()),
                    "Expected the sandbox preset to change every setting");
            assertTrue(
                    !server.getGameRules().get(GameRules.FALL_DAMAGE),
                    "Expected the sandbox preset to disable fall damage");
            assertTrue(
                    List.of(
                                    GameRules.FIRE_DAMAGE,
                                    GameRules.DROWNING_DAMAGE,
                                    GameRules.FREEZE_DAMAGE)
                            .stream()
                            .noneMatch(rule -> server.getGameRules().get(rule)),
                    "Expected all sandbox environmental damage disabled");
            assertTrue(
                    !server.getGameRules().get(GameRules.MOB_GRIEFING)
                            && server.getGameRules().get(GameRules.KEEP_INVENTORY)
                            && !server.getGameRules().get(GameRules.MOB_EXPLOSION_DROP_DECAY)
                            && !server.getGameRules().get(GameRules.LOCATOR_BAR)
                            && server.getGameRules().get(GameRules.RESPAWN_RADIUS) == 0
                            && server.getGameRules().get(GameRules.PLAYERS_SLEEPING_PERCENTAGE)
                                    == 1,
                    "Expected the common vanilla preset settings");
            run(server, server.createCommandSourceStack(), "setupgamerules survival");
            assertTrue(
                    Stream.of(EnumToggle.values())
                            .allMatch(toggle -> toggle.enabled() == toggle.vanilla()),
                    "Expected the survival preset to leave every setting as in vanilla");
            assertTrue(
                    server.getGameRules().get(GameRules.FALL_DAMAGE),
                    "Expected the survival preset to restore fall damage");
            assertTrue(
                    List.of(
                                    GameRules.FIRE_DAMAGE,
                                    GameRules.DROWNING_DAMAGE,
                                    GameRules.FREEZE_DAMAGE)
                            .stream()
                            .allMatch(rule -> server.getGameRules().get(rule)),
                    "Expected all survival environmental damage restored");
        } finally {
            resetRules(helper);
            removePlayer(player);
        }
        helper.succeed();
    }

    /// A dead player on the death screen must stay dead: the server ignores a respawn request from
    /// a player whose health is above zero (`ServerGamePacketListenerImpl.handleClientCommand`), so
    /// a healed corpse could never leave the death screen.
    public static void healLeavesDeadPlayersDead(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ServerPlayer dead = survivalPlayer(helper);
        final CommandSourceStack operator =
                server.createCommandSourceStack().withPermission(PermissionSet.ALL_PERMISSIONS);
        try {
            dead.setHealth(0.0F);
            assertFails(operator, "heal " + dead.getScoreboardName());
            assertTrue(
                    dead.getHealth() == 0.0F,
                    "Expected /heal <name> to leave a dead player dead, found health "
                            + dead.getHealth());
            assertFails(operator, "heal @a[name=" + dead.getScoreboardName() + "]");
            assertTrue(
                    dead.getHealth() == 0.0F,
                    "Expected /heal @a to leave a dead player dead, found health "
                            + dead.getHealth());
        } finally {
            dead.setHealth(dead.getMaxHealth());
            removePlayer(dead);
        }
        helper.succeed();
    }

    public static void flightAndEnchantingAbilitiesFollowMenuAndGameMode(
            final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ServerPlayer player = survivalPlayer(helper);
        final CommandSourceStack source =
                server.createCommandSourceStack().withEntity(player).withSuppressedOutput();
        try {
            run(server, source, "fly");
            assertTrue(
                    player.getAbilities().pack().mayFly(),
                    "Expected /fly to toggle survival flight on");
            player.getAbilities().flying = true;
            AdminToolkitConfigManager.config().set(EnumToggle.FREE_ENCHANTING, true);
            player.openMenu(
                    new SimpleMenuProvider(
                            (id, inventory, menuPlayer) -> new EnchantmentMenu(id, inventory),
                            Component.literal("Free enchanting")));
            final ClientboundPlayerAbilitiesPacket shown = shownAbilities(player);
            assertTrue(
                    shown.canInstabuild()
                            && shown.canFly()
                            && shown.isFlying()
                            && !player.getAbilities().instabuild,
                    "Expected the menu override to preserve flight without granting server-side infinite materials");
            AdminToolkitConfigManager.config().set(EnumToggle.FREE_ENCHANTING, false);
            assertTrue(
                    !shownAbilities(player).canInstabuild(),
                    "Expected disabling the rule to drop the menu override");
            AdminToolkitConfigManager.config().set(EnumToggle.FREE_ENCHANTING, true);
            player.closeContainer();
            assertTrue(
                    !shownAbilities(player).canInstabuild(),
                    "Expected closing the menu to restore normal abilities");
            run(server, source, "fly @s false");
            assertTrue(
                    !player.getAbilities().pack().mayFly() && !player.getAbilities().flying,
                    "Expected flight revocation to stop flight");
            player.setGameMode(GameType.ADVENTURE);
            run(server, source, "fly @s true");
            assertTrue(player.getAbilities().pack().mayFly(), "Expected adventure flight");
            player.setGameMode(GameType.CREATIVE);
            run(server, source, "fly @s false");
            assertTrue(
                    player.getAbilities().pack().mayFly() && shownAbilities(player).canInstabuild(),
                    "Expected /fly to leave creative abilities alone");
            player.setGameMode(GameType.SURVIVAL);
            assertTrue(
                    !player.getAbilities().pack().mayFly(),
                    "Expected a game-mode change to reset flight");
            final var denied =
                    server.getCommands()
                            .getDispatcher()
                            .parse("more", source.withPermission(PermissionSet.NO_PERMISSIONS));
            assertTrue(
                    denied.getReader().canRead() && denied.getContext().getCommand() == null,
                    "Expected no command available without game-master permission");
        } finally {
            resetRules(helper);
            removePlayer(player);
        }
        helper.succeed();
    }

    private static ClientboundPlayerAbilitiesPacket shownAbilities(final ServerPlayer player) {
        return ((IShownAbilities) player)
                .admintoolkit$showAbilities(
                        new ClientboundPlayerAbilitiesPacket(player.getAbilities()));
    }

    public static void everyCommandAnswersInTheSharedStyle(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final MinecraftServer server = level.getServer();
        final ServerScoreboard board = server.getScoreboard();
        final Collection<Objective> objectives = List.copyOf(board.getObjectives());
        final Difficulty difficulty = level.getDifficulty();
        final ServerPlayer player = survivalPlayer(helper);
        final List<String> commands = new ArrayList<>();
        final List<String> targeted = new ArrayList<>(List.of("fly", "heal", "more", "maxenchant"));
        KIT_NAMES.keySet().forEach(kit -> targeted.add("kit " + kit));
        for (final String command : targeted) {
            commands.add(command);
            commands.add(command + " @s");
        }
        commands.add("fly @s false");
        String preferred = "maxenchant @s";
        for (int preference = 0; preference < 8; preference++) {
            preferred += " smite";
            commands.add(preferred);
        }
        commands.add("nightvision");
        commands.add("admintoolkit");
        commands.add("admintoolkit help");
        for (final String preset : List.of("survival", "sandbox", "brainage")) {
            commands.add("setupgamerules " + preset);
        }
        commands.add("setupscoreboard");
        final String config = "admintoolkit config";
        commands.addAll(List.of(config, config + " status", config + " enchantment_rankings"));
        for (final EnumToggle toggle : EnumToggle.values()) {
            for (final String action : List.of("", " status", " enable", " disable", " toggle")) {
                commands.add(config + " " + toggle.key() + action);
            }
        }
        commands.add(config + " reload");
        try {
            CommandAnswers.check(
                    JOINED_PLAYERS.get(player),
                    Set.of(
                            "fly",
                            "heal",
                            "more",
                            "maxenchant",
                            "kit",
                            "nightvision",
                            "setupgamerules",
                            "setupscoreboard",
                            "admintoolkit"),
                    commands);
        } finally {
            List.copyOf(board.getObjectives()).stream()
                    .filter(objective -> !objectives.contains(objective))
                    .forEach(board::removeObjective);
            server.setDifficulty(difficulty, true);
            resetRules(helper);
            removePlayer(player);
        }
        helper.succeed();
    }

    public static void theConfigCommandChangesTogglesAndRankings(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final Path path = configPath();
        final ServerPlayer player = survivalPlayer(helper);
        final CommandSourceStack operator =
                player.createCommandSourceStack().withPermission(PermissionSet.ALL_PERMISSIONS);
        final String reload = "admintoolkit config reload";
        try {
            for (EnumToggle toggle : EnumToggle.values()) {
                final String command = "admintoolkit config " + toggle.key();
                expectAnswer(player, operator, command + " enable", name(toggle) + " is now On.");
                assertTrue(toggle.enabled(), "Expected /" + command + " enable to apply");
                run(server, operator, reload);
                assertTrue(toggle.enabled(), "Expected the file to hold " + toggle.key());
                run(server, operator, command + " disable");
                assertTrue(!toggle.enabled(), "Expected /" + command + " disable to apply");
            }
            expectAnswer(player, operator, "more", "No target is holding an item");
            assertFails(operator, "more");
            player.setGameMode(GameType.CREATIVE);
            assertFails(operator, "fly");
            player.setGameMode(GameType.SURVIVAL);
            expectAnswer(player, operator, "heal", "Healed " + player.getScoreboardName());
            assertTrue(
                    server.getCommands()
                            .getDispatcher()
                            .parse(
                                    "setupgamerules sandbox",
                                    FunctionCommand.modifySenderForExecution(operator))
                            .getReader()
                            .canRead(),
                    "Expected a function not to change the settings with a preset");

            writeConfig(path, "{\"enchantment_rankings\":[[\"smite\",\"minecraft:sharpness\"]]}");
            run(server, operator, reload);
            assertVanillaDefaults("a file without settings");
            expectAnswer(
                    player,
                    operator,
                    "admintoolkit config enchantment_rankings",
                    "Enchantment Rankings:");
            assertTrue(
                    JOINED_PLAYERS.get(player).received("- Smite > Sharpness"),
                    "Expected the edited ranking in chat");
            assertEquals(5, maxEnchantedSmite(helper, player), "Expected the edited ranking");
            for (String broken :
                    List.of("true", "[true]", "[[false]]", "[[\"smite\"],[\"minecraft:smite\"]]")) {
                writeConfig(path, "{\"enchantment_rankings\":" + broken + "}");
                expectAnswer(
                        player,
                        operator,
                        reload,
                        "Could not reload admintoolkit.json. The current values were kept.");
            }
            final String unreadable = "{\"enchantment_rankings\":true}";
            writeConfig(path, unreadable);
            run(server, operator, reload);
            expectAnswer(
                    player,
                    operator,
                    "setupgamerules sandbox",
                    "Applied the Sandbox preset, but admintoolkit.json could not be saved, so its settings last for this session.");
            assertTrue(
                    Stream.of(EnumToggle.values())
                            .allMatch(toggle -> toggle.enabled() != toggle.vanilla()),
                    "Expected the preset to apply for this session");
            assertTrue(
                    readConfig(path).equals(unreadable),
                    "Expected the unreadable file to stay as it was");
            run(server, operator, "setupgamerules survival");
            writeConfig(path, "{\"enchantment_rankings\":[[\"minecraft:not_an_enchantment\"]]}");
            run(server, operator, reload);
            expectAnswer(
                    player,
                    operator,
                    "admintoolkit config enchantment_rankings",
                    "Enchantment Rankings:");
            assertTrue(
                    JOINED_PLAYERS.get(player).received("- minecraft:not_an_enchantment"),
                    "Expected the unknown ID in chat");
            maxEnchantedSmite(helper, player);
            assertFails(operator, "maxenchant");
            assertFails(operator, "kit netherite");
            assertTrue(
                    !player.getMainHandItem().isEnchanted(),
                    "Expected unknown IDs not to change the held item");
            deleteConfig(path);
            run(server, operator, reload);
            assertTrue(
                    AdminToolkitConfigManager.config()
                            .rankings()
                            .equals(AdminToolkitConfig.DEFAULT_RANKINGS),
                    "Expected a missing file to bring back the default rankings");
            assertVanillaDefaults("a missing file");
        } finally {
            deleteConfig(path);
            run(server, operator, reload);
            removePlayer(player);
        }
        helper.succeed();
    }

    /** A command that returns 0 still succeeds for {@code execute store success}. */
    private static void assertFails(final CommandSourceStack source, final String command) {
        final List<Boolean> successes = new ArrayList<>();
        run(
                source.getServer(),
                source.withCallback((success, result) -> successes.add(success)),
                command);
        assertTrue(
                successes.equals(List.of(false)),
                "Expected /" + command + " to fail, got " + successes);
    }

    private static void assertVanillaDefaults(final String file) {
        final Set<String> on =
                Stream.of(EnumToggle.values())
                        .filter(EnumToggle::enabled)
                        .map(EnumToggle::key)
                        .collect(Collectors.toSet());
        assertTrue(
                on.equals(
                        Set.of(
                                "durability",
                                "use_up_items",
                                "use_up_buckets",
                                "hunger",
                                "too_expensive_limit",
                                "item_cooldowns")),
                "Expected " + file + " to leave the game as in vanilla, got " + on);
    }

    private static int maxEnchantedSmite(final GameTestHelper helper, final ServerPlayer player) {
        final MinecraftServer server = helper.getLevel().getServer();
        player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        run(
                server,
                server.createCommandSourceStack().withEntity(player).withSuppressedOutput(),
                "maxenchant");
        return level(helper, Enchantments.SMITE, player.getMainHandItem());
    }

    private static void expectAnswer(
            final ServerPlayer player,
            final CommandSourceStack source,
            final String command,
            final String answer) {
        final GameTestPlayer fixture = JOINED_PLAYERS.get(player);
        fixture.clearMessages();
        run(source.getServer(), source, command);
        assertTrue(
                fixture.received("[AdminToolkit] " + answer),
                "Expected /"
                        + command
                        + " to answer \""
                        + answer
                        + "\", got "
                        + fixture.messageTexts());
    }

    private static String name(final EnumToggle toggle) {
        return Language.getInstance().getOrDefault("config.admintoolkit." + toggle.key());
    }

    private static Path configPath() {
        return IServerPlatform.get().configDirectory().resolve(AdminToolkitConfigManager.FILE_NAME);
    }

    private static void writeConfig(final Path path, final String document) {
        try {
            Files.writeString(path, document);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static String readConfig(final Path path) {
        try {
            return Files.readString(path);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static void deleteConfig(final Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static ServerPlayer survivalPlayer(final GameTestHelper helper) {
        final UUID id = UUID.randomUUID();
        final GameTestPlayer fixture =
                GameTestPlayer.join(
                                helper, new GameProfile(id, "bsu-" + id.toString().substring(0, 8)))
                        .markLoaded()
                        .gameMode(GameType.SURVIVAL)
                        .moveTo(helper, new BlockPos(1, 2, 1));
        synchronized (JOINED_PLAYERS) {
            JOINED_PLAYERS.put(fixture.player(), fixture);
        }
        return fixture.player();
    }

    private static void removePlayer(final ServerPlayer player) {
        final GameTestPlayer fixture;
        synchronized (JOINED_PLAYERS) {
            fixture = JOINED_PLAYERS.remove(player);
        }
        fixture.close();
    }

    private static void run(
            final MinecraftServer server, final CommandSourceStack source, final String command) {
        server.getCommands().performPrefixedCommand(source, command);
    }

    private static ItemStack findItem(
            final ServerPlayer player, final net.minecraft.world.item.Item item) {
        for (ItemStack stack : player.getInventory()) {
            if (stack.is(item)) {
                return stack;
            }
        }
        throw new AssertionError("Expected " + item + " in the inventory");
    }

    private static HolderLookup.RegistryLookup<Enchantment> enchantments(
            final GameTestHelper helper) {
        return helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
    }

    private static Holder.Reference<Enchantment> enchantment(
            final GameTestHelper helper, final ResourceKey<Enchantment> key) {
        return enchantments(helper).getOrThrow(key);
    }

    private static int level(
            final GameTestHelper helper,
            final ResourceKey<Enchantment> key,
            final ItemStack stack) {
        return stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)
                .getLevel(enchantment(helper, key));
    }

    private static void resetRules(final GameTestHelper helper) {
        AdminToolkitConfigManager.setAllVanilla(true);
        final MinecraftServer server = helper.getLevel().getServer();
        server.getGameRules().set(GameRules.FALL_DAMAGE, true, server);
    }

    private static void assertTrue(final boolean condition, final String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertEquals(final int expected, final int actual, final String message) {
        if (expected != actual) {
            throw new AssertionError(message + ": expected " + expected + ", found " + actual);
        }
    }
}
