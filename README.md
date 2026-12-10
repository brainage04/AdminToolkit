# BrainageServerUtils

BrainageServerUtils is a server-side Fabric and NeoForge mod for Minecraft 26.3 that adds utility gamerules, kits and commands, and clients do not need to install it.

## Features

- **Custom gamerules**: gamerules for durability, consumption, hunger, enchanting and cooldowns, all disabled by default and listed under Config
- **Free enchanting on vanilla clients**: unmodified clients only let a player click an enchanting-table option they can afford, so while `free_enchanting` is on the server tells the client the player has creative-style infinite materials while an enchanting table, or an anvil whose result can be taken, is open, and nothing changes on the server. An anvil costing 40 levels or more (unless `disable_too_expensive` caps it) drops the override so the client still shows "Too Expensive!", and ability changes made while a menu is open, such as `/fly`, keep it
- **Kits**: unbreakable equipment kits, enchanted as by `/maxenchant`
- **Player utility commands**: `/maxenchant`, `/heal`, `/fly`, `/more` and the setup commands
- **Objectives**: Health, Deaths and Kills objectives
- **Enchantment rankings**: `/maxenchant` and `/kit` decide between mutually exclusive enchantments from the rankings in `config/brainageserverutils.json`, and conflicts are resolved in this order, the preferred enchantments passed to the command, then the rankings, then enchantment ID. When a conflict falls through to ID order, `/maxenchant` says which enchantment it kept and how to prefer the other, for example `/maxenchant @s minecraft:silk_touch`
- **Safe rankings file**: saving replaces the file atomically, and a file that cannot be read is never overwritten, so `/maxenchant` and `/kit` change nothing and report the problem instead, and fixing the file takes effect on the next use

## Requirements

- Minecraft 26.3
- Java 25+
- Fabric Loader 0.19.5+ w/ [Fabric API](https://modrinth.com/mod/fabric-api) or NeoForge 26.3.0.99+
- [BrainageLib](https://github.com/brainage04/BrainageLib) 1.3.0+ ([download the latest release](https://github.com/brainage04/BrainageLib/releases/latest))

## Commands

All commands require game master permission (level 2), and `[targets]` defaults to the player running the command.

- `/maxenchant [targets] [preferred...]` - replaces the enchantments on each target's held item with every applicable non-curse enchantment at its maximum level, and up to eight preferred enchantments may follow the targets, winning any conflict in the order given, and explicit preferences can include curses
- `/kit <netherite|ranged|elytra> [targets]` - gives unbreakable gear enchanted as by `/maxenchant`, where `netherite` is full armour, sword, spear, mace, pickaxe, axe, shovel and shield, `ranged` is bow, crossbow, trident and 64 arrows, and `elytra` is elytra and 64 flight-duration-3 rockets without explosions
- `/heal [targets]` - restores health, hunger, saturation and air, puts out fire, thaws, and removes harmful effects
- `/fly [targets] [true|false]` - toggles, or sets, flight for survival and adventure players, and changing game mode resets it, as in vanilla
- `/more [targets]` - fills each target's held stack to its maximum stack size
- `/setupgamerules <survival|sandbox>` - applies the server's preferred vanilla gamerules, where `survival` keeps vanilla damage and turns every rule below off, and `sandbox` turns every rule below on and disables fall, fire, drowning and freezing damage
- `/setupscoreboard` - creates and displays Health, Deaths and Kills objectives

## Config

All custom gamerules are disabled by default.

- `brainageserverutils:disable_durability` - prevents durability damage to item stacks
- `brainageserverutils:disable_item_decrement` - prevents ordinary item and ammunition consumption, and fired arrows cannot be picked up, preventing duplication
- `brainageserverutils:disable_bucket_decrement` - preserves the source bucket when creating a filled bucket result
- `brainageserverutils:instant_consume` - reduces food, drink and other consumable use time to one tick
- `brainageserverutils:disable_hunger` - keeps hunger full and stops saturation from draining
- `brainageserverutils:free_enchanting` - enchanting tables and anvils cost no levels and have no level requirement, and lapis and anvil materials are still used
- `brainageserverutils:disable_too_expensive` - anvil costs of 40 levels or more are capped at 39 instead of showing "Too Expensive!", and stacked inputs are still refused
- `brainageserverutils:disable_item_cooldowns` - removes item cooldowns (ender pearls, wind charges, chorus fruit, goat horns and similar), and shields can no longer be disabled by axes

```text
/gamerule brainageserverutils:disable_durability true
```

`config/brainageserverutils.json` holds the enchantment rankings. Each ranking lists enchantments from most to least preferred, and an enchantment may appear in only one ranking. The file is created with these defaults and re-read on every use, so edits apply without a restart:

```json
{
  "enchantment_rankings": [
    ["minecraft:sharpness", "minecraft:density", "minecraft:breach", "minecraft:smite", "minecraft:bane_of_arthropods", "minecraft:impaling"],
    ["minecraft:protection", "minecraft:blast_protection", "minecraft:fire_protection", "minecraft:projectile_protection"],
    ["minecraft:infinity", "minecraft:mending"],
    ["minecraft:fortune", "minecraft:silk_touch"],
    ["minecraft:multishot", "minecraft:piercing"],
    ["minecraft:depth_strider", "minecraft:frost_walker"],
    ["minecraft:loyalty", "minecraft:channeling", "minecraft:riptide"]
  ]
}
```

## Documentation

- [Building and GameTests](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/GRADLE_RUN_TASKS.md)
- [Releases](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/RELEASE.md)
- [Modrinth publishing](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/MODRINTH.md)
- [CurseForge publishing](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/CURSEFORGE.md)
- [Development](docs/DEVELOPMENT.md) - BrainageLib setup for local builds and the rankings file tests
