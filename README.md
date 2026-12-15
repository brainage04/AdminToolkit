# AdminToolkit

AdminToolkit is a server-side Fabric and NeoForge mod for Minecraft 26.3 that adds utility gamerules, kits and commands.

## Features

- **Custom gamerules**: gamerules for durability, consumption, hunger, enchanting and cooldowns, all disabled by default and listed under Commands
- **Free enchanting on vanilla clients**: with `free_enchanting` on, unmodified clients can click any enchanting-table option and take any anvil result, and an anvil costing 40 levels or more still shows "Too Expensive!" unless `disable_too_expensive` caps it
- **Kits**: Unbreakable equipment enchanted as by `/maxenchant`, a starter kit and six PvP kits
- **Player utility commands**: `/maxenchant`, `/heal`, `/fly`, `/more`, `/nightvision` and the setup commands
- **Objectives**: Health, Deaths, Kills and Diamond Ore Mined (both ore types, excluding Silk Touch)
- **Enchantment rankings**: `/maxenchant` and the netherite, ranged and elytra kits resolve conflicts by command preferences, then rankings, then enchantment ID. When ID order decides, `/maxenchant` reports its choice and how to override it, e.g. `/maxenchant @s minecraft:silk_touch`
- **Safe rankings file**: saving replaces the file atomically, and a file that cannot be read is never overwritten, so `/maxenchant` and kits that use rankings change nothing and report the problem instead, and fixing the file takes effect on the next use

## Requirements

- Minecraft 26.3
- Java 25+
- Fabric Loader 0.19.5+ w/ [Fabric API](https://modrinth.com/mod/fabric-api) or NeoForge 26.3.0.99+
- [BrainageLib](https://github.com/brainage04/BrainageLib) 1.3.0+ ([download the latest release](https://github.com/brainage04/BrainageLib/releases/latest))

## Commands

Only `/nightvision` is available without game master permission (level 2). `[targets]` defaults to the player running the command.

- `/maxenchant [targets] [preferred...]` - replaces the enchantments on each target's held item with every applicable non-curse enchantment at its maximum level, and up to eight preferred enchantments may follow the targets, winning any conflict in the order given, and explicit preferences can include curses
- `/kit <netherite|ranged|elytra> [targets]` - gives unbreakable gear enchanted as by `/maxenchant`, where `netherite` is full armour, sword, spear, mace, pickaxe, axe, shovel and shield, `ranged` is bow, crossbow, trident and 64 arrows, and `elytra` is elytra and 64 flight-duration-3 rockets without explosions
- `/kit <starter|barebones|bow|classic|instant_crossbow|instant_firework_crossbow|uhc> [targets]` - BrainageKits: gives stone tools, leather armour and food (starter) or a PvP kit, using the loot tables in `admintoolkit:kits/`
- `/heal [targets]` - restores health, hunger, saturation and air, puts out fire, thaws, and removes harmful effects
- `/fly [targets] [true|false]` - toggles, or sets, flight for survival and adventure players, and changing game mode resets it, as in vanilla
- `/more [targets]` - fills each target's held stack to its maximum stack size
- `/nightvision` - BrainageUtilities: toggles infinite Night Vision for yourself, even after death or drinking milk
- `/setupgamerules <survival|sandbox>` - applies the server's preferred vanilla gamerules, where `survival` keeps vanilla damage and turns every rule below off, and `sandbox` turns every rule below on and disables fall, fire, drowning and freezing damage
- `/setupgamerules brainage` - BrainageGamerules: sets Hard difficulty, keeps inventory, sets sleep to 10% and respawn radius to 0, disables mob griefing, mob and block explosion drop decay, the locator bar, player and elytra movement checks and phantoms, and shows Health in the player list, Deaths below names and Diamond Ore Mined in the sidebar while tracking Kills
- `/setupscoreboard` - creates and displays Health, Deaths and Kills objectives
- `/gamerule admintoolkit:allow_night_vision` - lets players use `/nightvision`
- `/gamerule admintoolkit:disable_durability` - prevents durability damage to item stacks
- `/gamerule admintoolkit:disable_item_decrement` - prevents ordinary item and ammunition consumption, and fired arrows cannot be picked up, preventing duplication
- `/gamerule admintoolkit:disable_bucket_decrement` - preserves the source bucket when creating a filled bucket result
- `/gamerule admintoolkit:instant_consume` - reduces food, drink and other consumable use time to one tick
- `/gamerule admintoolkit:disable_hunger` - keeps hunger full and stops saturation from draining
- `/gamerule admintoolkit:free_enchanting` - enchanting tables and anvils cost no levels and have no level requirement, and lapis and anvil materials are still used
- `/gamerule admintoolkit:disable_too_expensive` - anvil costs of 40 levels or more are capped at 39 instead of showing "Too Expensive!", and stacked inputs are still refused
- `/gamerule admintoolkit:disable_item_cooldowns` - removes item cooldowns (ender pearls, wind charges, chorus fruit, goat horns and similar), and shields can no longer be disabled by axes

## Config

`config/admintoolkit.json` holds the enchantment rankings. Each ranking lists enchantments from most to least preferred, and an enchantment may appear in only one ranking. The file is created with these defaults and re-read on every use, so edits apply without a restart:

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
