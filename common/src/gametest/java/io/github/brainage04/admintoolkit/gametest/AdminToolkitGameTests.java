package io.github.brainage04.admintoolkit.gametest;

import com.mojang.authlib.GameProfile;
import io.github.brainage04.admintoolkit.config.AdminToolkitConfigManager;
import io.github.brainage04.admintoolkit.config.EnchantmentRankings;
import io.github.brainage04.admintoolkit.config.EnumConfigToggle;
import io.github.brainage04.admintoolkit.enchantment.MaxEnchantment;
import io.github.brainage04.admintoolkit.util.IShownAbilities;
import io.github.brainage04.brainagelib.gametest.GameTestPlayer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.arrow.Arrow;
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
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public final class AdminToolkitGameTests {
    private static final String RANKINGS_SMITE_FIRST_JSON =
            "\"enchantment_rankings\":[[\"minecraft:smite\",\"minecraft:sharpness\"]]";
    private static final Map<ServerPlayer, GameTestPlayer> JOINED_PLAYERS = new IdentityHashMap<>();

    private AdminToolkitGameTests() {}

    /// Runs a test against a throwaway config directory, so a test never writes the server's own
    /// `admintoolkit.json`, and puts the vanilla gamerules back afterwards.
    public static void runIsolated(
            final GameTestHelper helper, final Consumer<GameTestHelper> test) {
        final MinecraftServer server = helper.getLevel().getServer();
        final GameRules original = server.getGameRules().copy(helper.getLevel().enabledFeatures());
        final Path serverConfigDirectory = AdminToolkitConfigManager.directory();
        final Path testConfigDirectory;
        try {
            testConfigDirectory = Files.createTempDirectory("admintoolkit-gametest");
        } catch (IOException exception) {
            throw new AssertionError("Could not create a test config directory", exception);
        }
        AdminToolkitConfigManager.initialize(testConfigDirectory);
        try {
            test.accept(helper);
        } finally {
            AdminToolkitConfigManager.initialize(serverConfigDirectory);
            server.getGameRules().setAll(original, server);
            deleteDirectory(testConfigDirectory);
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
            setRule(helper, EnumConfigToggle.DISABLE_ITEM_DECREMENT, false);
            apples.consume(1, user);
            assertEquals(2, apples.getCount(), "Expected vanilla item consumption");
            setRule(helper, EnumConfigToggle.DISABLE_ITEM_DECREMENT, true);
            apples.consume(1, user);
            assertEquals(
                    2, apples.getCount(), "Expected disabled item decrement to preserve the stack");

            setRule(helper, EnumConfigToggle.INSTANT_CONSUME, false);
            assertTrue(apples.getUseDuration(user) > 1, "Expected vanilla consumption duration");
            setRule(helper, EnumConfigToggle.INSTANT_CONSUME, true);
            assertEquals(1, apples.getUseDuration(user), "Expected one-tick consumption");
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
            setRule(helper, EnumConfigToggle.DISABLE_DURABILITY, true);
            pickaxe.hurtAndBreak(5, user, EquipmentSlot.MAINHAND);
            chestplate.hurtAndBreak(5, user, EquipmentSlot.CHEST);
            assertEquals(
                    0,
                    pickaxe.getDamageValue(),
                    "Expected disable_durability to preserve the held tool");
            assertEquals(
                    0,
                    chestplate.getDamageValue(),
                    "Expected disable_durability to preserve the worn armour");

            setRule(helper, EnumConfigToggle.DISABLE_DURABILITY, false);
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
                setRule(helper, EnumConfigToggle.DISABLE_ITEM_DECREMENT, preserveItems);
                setRule(helper, EnumConfigToggle.DISABLE_BUCKET_DECREMENT, false);
                player.getInventory().clearContent();
                ItemStack source = new ItemStack(Items.BUCKET);
                ItemStack result =
                        ItemUtils.createFilledResult(
                                source, player, new ItemStack(Items.WATER_BUCKET));
                assertTrue(
                        result.is(Items.WATER_BUCKET) && source.isEmpty(),
                        "Expected only the bucket rule, not the item rule, to preserve a bucket");

                setRule(helper, EnumConfigToggle.DISABLE_BUCKET_DECREMENT, true);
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
            setRule(helper, EnumConfigToggle.DISABLE_ITEM_DECREMENT, true);
            final Arrow preserved = shootArrow(helper, player);
            assertEquals(
                    3,
                    player.getOffhandItem().getCount(),
                    "Expected firing not to consume ammunition");
            setRule(helper, EnumConfigToggle.DISABLE_ITEM_DECREMENT, false);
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
        } finally {
            helper.getLevel()
                    .getEntitiesOfClass(
                            Arrow.class,
                            player.getBoundingBox().inflate(4),
                            arrow -> arrow.getOwner() == player)
                    .forEach(Arrow::discard);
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
            setRule(helper, GameRules.PVP, true);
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

    public static void maxEnchantResolvesConflictsByPreference(final GameTestHelper helper) {
        final HolderLookup.RegistryLookup<Enchantment> enchantments = enchantments(helper);
        final List<List<Identifier>> rankings = EnchantmentRankings.defaults();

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
            setRule(helper, EnumConfigToggle.DISABLE_HUNGER, false);
            player.getFoodData().tick(player);
            assertEquals(
                    3,
                    player.getFoodData().getFoodLevel(),
                    "Expected hunger to stay low without the rule");
            setRule(helper, EnumConfigToggle.DISABLE_HUNGER, true);
            player.getFoodData().setSaturation(5.0F);
            player.getFoodData().addExhaustion(10.0F);
            player.getFoodData().tick(player);
            assertEquals(
                    20,
                    player.getFoodData().getFoodLevel(),
                    "Expected disable_hunger to refill hunger");
            assertTrue(
                    player.getFoodData().getSaturationLevel() == 5.0F,
                    "Expected hunger disabling to preserve saturation");

            final ItemStack pearl = new ItemStack(Items.ENDER_PEARL);
            setRule(helper, EnumConfigToggle.DISABLE_ITEM_COOLDOWNS, true);
            player.getCooldowns().addCooldown(pearl, 20);
            assertTrue(
                    !player.getCooldowns().isOnCooldown(pearl),
                    "Expected disable_item_cooldowns to drop the cooldown");

            final ItemStack shield = new ItemStack(Items.SHIELD);
            final BlocksAttacks blocksAttacks = shield.get(DataComponents.BLOCKS_ATTACKS);
            assertTrue(blocksAttacks != null, "Expected shields to block attacks");
            blocksAttacks.disable(player.level(), player, 5.0F, shield);
            assertTrue(
                    !player.getCooldowns().isOnCooldown(shield),
                    "Expected shields not to be disabled");

            setRule(helper, EnumConfigToggle.DISABLE_ITEM_COOLDOWNS, false);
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
            setRule(helper, EnumConfigToggle.FREE_ENCHANTING, true);
            assertTrue(
                    table.clickMenuButton(player, 0),
                    "Expected free_enchanting to waive the level requirement");
            assertEquals(
                    2,
                    table.getSlot(1).getItem().getCount(),
                    "Expected free enchanting to consume lapis");

            player.setExperienceLevels(10);
            player.onEnchantmentPerformed(ItemStack.EMPTY, 3);
            assertEquals(10, player.experienceLevel, "Expected free_enchanting to keep levels");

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
            setRule(helper, EnumConfigToggle.DISABLE_TOO_EXPENSIVE, true);
            anvil.createResult();
            assertTrue(
                    !anvil.getSlot(2).getItem().isEmpty(),
                    "Expected disable_too_expensive to produce a result");
            assertEquals(39, anvil.getCost(), "Expected the cost to be capped at 39 levels");

            player.setExperienceLevels(0);
            setRule(helper, EnumConfigToggle.FREE_ENCHANTING, false);
            assertTrue(
                    !anvil.getSlot(2).mayPickup(player),
                    "Expected the anvil to require levels without free_enchanting");
            setRule(helper, EnumConfigToggle.FREE_ENCHANTING, true);
            assertTrue(
                    anvil.getSlot(2).mayPickup(player),
                    "Expected free_enchanting to waive the anvil level requirement");
            player.setExperienceLevels(45);
            anvil.getSlot(2).onTake(player, anvil.getSlot(2).getItem());
            assertEquals(
                    45,
                    player.experienceLevel,
                    "Expected free_enchanting to keep levels at the anvil");
        } finally {
            resetRules(helper);
            removePlayer(player);
        }
        helper.succeed();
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
                        dropped.stream()
                                .anyMatch(
                                        item ->
                                                item.getItem().is(Items.ELYTRA)
                                                        && item.getItem()
                                                                .has(DataComponents.UNBREAKABLE)),
                        "Expected the kit elytra to drop when the inventory is full");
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

            run(server, source, "setupgamerules sandbox");
            assertTrue(
                    Arrays.stream(EnumConfigToggle.values())
                            .allMatch(AdminToolkitConfigManager::isEnabled),
                    "Expected the sandbox preset to enable every toggle");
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
            run(server, source, "setupgamerules survival");
            assertTrue(
                    Arrays.stream(EnumConfigToggle.values())
                            .noneMatch(AdminToolkitConfigManager::isEnabled),
                    "Expected the survival preset to disable every toggle");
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
            setRule(helper, EnumConfigToggle.FREE_ENCHANTING, true);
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
            setRule(helper, EnumConfigToggle.FREE_ENCHANTING, false);
            assertTrue(
                    !shownAbilities(player).canInstabuild(),
                    "Expected disabling the rule to drop the menu override");
            setRule(helper, EnumConfigToggle.FREE_ENCHANTING, true);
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

    public static void operatorConfigCommandsChangeSettingsAndReload(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ServerPlayer player = survivalPlayer(helper);
        final CommandSourceStack source =
                server.createCommandSourceStack().withEntity(player).withSuppressedOutput();
        final Path file = AdminToolkitConfigManager.directory().resolve("admintoolkit.json");
        try {
            run(server, source, "admintoolkit config free_enchanting enable");
            assertTrue(
                    AdminToolkitConfigManager.isEnabled(EnumConfigToggle.FREE_ENCHANTING),
                    "Expected the command to apply at once");
            assertTrue(
                    readFile(file).contains("\"free_enchanting\": true"),
                    "Expected the command to save the setting");
            run(server, source, "admintoolkit config free_enchanting toggle");
            assertTrue(
                    !AdminToolkitConfigManager.isEnabled(EnumConfigToggle.FREE_ENCHANTING),
                    "Expected toggle to flip the setting");
            run(server, source, "admintoolkit config instant_consume enable");
            run(server, source, "admintoolkit config instant_consume disable");
            assertTrue(
                    !AdminToolkitConfigManager.isEnabled(EnumConfigToggle.INSTANT_CONSUME),
                    "Expected disable to turn the setting off");

            run(
                    server,
                    source.withPermission(PermissionSet.NO_PERMISSIONS),
                    "admintoolkit config free_enchanting enable");
            assertTrue(
                    !AdminToolkitConfigManager.isEnabled(EnumConfigToggle.FREE_ENCHANTING),
                    "Expected config commands to need game-master permission");
            final var help =
                    server.getCommands()
                            .getDispatcher()
                            .parse(
                                    "admintoolkit help",
                                    source.withPermission(PermissionSet.NO_PERMISSIONS));
            assertTrue(
                    !help.getReader().canRead() && help.getContext().getCommand() != null,
                    "Expected the help page to be open to everyone");

            Files.writeString(
                    file,
                    "{\"enchantment_rankings\":[[\"minecraft:smite\",\"minecraft:sharpness\"]],"
                            + "\"disable_hunger\":true}");
            run(server, source, "admintoolkit config reload");
            assertTrue(
                    AdminToolkitConfigManager.isEnabled(EnumConfigToggle.DISABLE_HUNGER),
                    "Expected a reload to apply an edited toggle");
            assertEquals(
                    5,
                    maxEnchantedSwordLevel(helper, server, source, Enchantments.SMITE),
                    "Expected a reload to apply edited rankings to /maxenchant");

            for (String invalid :
                    List.of(
                            "{",
                            "{}",
                            "{\"enchantment_rankings\":[[\"minecraft:sharpness\"]],\"instant_consume\":1}",
                            "{\"enchantment_rankings\":[[\"minecraft:smite\"],[\"minecraft:smite\"]]}")) {
                Files.writeString(file, invalid);
                run(server, source, "admintoolkit config reload");
                assertTrue(
                        AdminToolkitConfigManager.isEnabled(EnumConfigToggle.DISABLE_HUNGER)
                                && !AdminToolkitConfigManager.isEnabled(
                                        EnumConfigToggle.INSTANT_CONSUME),
                        "Expected a rejected file to keep the toggles: " + invalid);
                assertTrue(
                        AdminToolkitConfigManager.config()
                                .enchantmentRankings()
                                .equals(List.of(List.of("minecraft:smite", "minecraft:sharpness"))),
                        "Expected a rejected file to keep the rankings: " + invalid);
                assertUnenchanted(
                        server, source, "Expected a failed load to stop /maxenchant: " + invalid);
                run(server, source, "admintoolkit config instant_consume enable");
                assertTrue(
                        readFile(file).equals(invalid),
                        "Expected a rejected file not to be overwritten: " + invalid);
                run(server, source, "admintoolkit config instant_consume disable");
            }

            Files.writeString(
                    file, "{\"enchantment_rankings\":[[\"minecraft:not_an_enchantment\"]]}");
            run(server, source, "admintoolkit config reload");
            assertTrue(
                    AdminToolkitConfigManager.loadFailure() == null,
                    "Expected a well-formed file with an unknown ID to load");
            assertUnenchanted(server, source, "Expected unknown IDs not to change the held item");

            Files.writeString(file, "{");
            AdminToolkitConfigManager.initialize(AdminToolkitConfigManager.directory());
            assertTrue(
                    AdminToolkitConfigManager.loadFailure() != null,
                    "Expected an unreadable file at start to be reported");
            assertUnenchanted(
                    server, source, "Expected an unreadable file to leave the held item unchanged");
            assertTrue(readFile(file).equals("{"), "Expected the unreadable file to be kept");
            Files.writeString(file, "{" + RANKINGS_SMITE_FIRST_JSON + "}");
            run(server, source, "admintoolkit config reload");
            assertTrue(
                    AdminToolkitConfigManager.loadFailure() == null,
                    "Expected a good reload to clear the failure");
            assertEquals(
                    5,
                    maxEnchantedSwordLevel(helper, server, source, Enchantments.SMITE),
                    "Expected /maxenchant to work again after a good reload");

            Files.delete(file);
            run(server, source, "admintoolkit config reload");
            assertTrue(
                    AdminToolkitConfigManager.loadFailure() == null && Files.exists(file),
                    "Expected a missing file to be recreated by a reload");
            assertTrue(
                    readFile(file).contains("minecraft:sharpness"),
                    "Expected the recreated file to hold the defaults");
            assertEquals(
                    5,
                    maxEnchantedSwordLevel(helper, server, source, Enchantments.SHARPNESS),
                    "Expected /maxenchant to use the default rankings after the file is recreated");
        } catch (IOException exception) {
            throw new AssertionError("Could not edit the test config file", exception);
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    private static void assertUnenchanted(
            final MinecraftServer server, final CommandSourceStack source, final String message) {
        final ServerPlayer player = source.getPlayer();
        player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        run(server, source, "maxenchant");
        assertTrue(!player.getMainHandItem().isEnchanted(), message);
    }

    private static int maxEnchantedSwordLevel(
            final GameTestHelper helper,
            final MinecraftServer server,
            final CommandSourceStack source,
            final ResourceKey<Enchantment> enchantment) {
        final ServerPlayer player = source.getPlayer();
        player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        run(server, source, "maxenchant");
        return level(helper, enchantment, player.getMainHandItem());
    }

    private static String readFile(final Path file) {
        try {
            return Files.readString(file);
        } catch (IOException exception) {
            throw new AssertionError("Could not read " + file, exception);
        }
    }

    private static void deleteDirectory(final Path directory) {
        try (var files = Files.walk(directory)) {
            files.sorted(Comparator.reverseOrder())
                    .forEach(
                            path -> {
                                try {
                                    Files.delete(path);
                                } catch (IOException exception) {
                                    throw new AssertionError("Could not delete " + path, exception);
                                }
                            });
        } catch (IOException exception) {
            throw new AssertionError("Could not delete " + directory, exception);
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

    private static void setRule(
            final GameTestHelper helper, final GameRule<Boolean> rule, final boolean value) {
        final MinecraftServer server = helper.getLevel().getServer();
        server.getGameRules().set(rule, value, server);
    }

    private static void setRule(
            final GameTestHelper helper, final EnumConfigToggle toggle, final boolean value) {
        AdminToolkitConfigManager.set(toggle, value);
    }

    private static void resetRules(final GameTestHelper helper) {
        AdminToolkitConfigManager.setAll(false);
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
