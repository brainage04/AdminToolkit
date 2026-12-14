# AdminToolkit

AdminToolkit is a server-side Fabric and NeoForge mod for Minecraft 26.3 that adds kits, utility commands and config toggles for durability, hunger, enchanting and more.

## Features

- **Config toggles**: toggles for durability, consumption, hunger, enchanting and cooldowns, all off by default and listed under Config
- **Free enchanting on vanilla clients**: with `free_enchanting` on, unmodified clients can click any enchanting-table option and take any anvil result, and an anvil costing 40 levels or more still shows "Too Expensive!" unless `disable_too_expensive` caps it
- **Kits**: unbreakable equipment kits, enchanted as by `/maxenchant`
- **Player utility commands**: `/maxenchant`, `/heal`, `/fly`, `/more` and the setup commands
- **Objectives**: Health, Deaths and Kills objectives
- **Enchantment rankings**: `/maxenchant` and `/kit` decide between mutually exclusive enchantments from the rankings in `config/admintoolkit.json`, and conflicts are resolved in this order, the preferred enchantments passed to the command, then the rankings, then enchantment ID. When a conflict falls through to ID order, `/maxenchant` says which enchantment it kept and how to prefer the other, for example `/maxenchant @s minecraft:silk_touch`
- **Safe rankings file**: saving replaces the config file atomically
- **Config commands**: operators change every toggle in game with tab-completion, and changes save and apply at once

## Requirements

- Minecraft 26.3
- Java 25+
- Fabric Loader 0.19.5+ w/ [Fabric API](https://modrinth.com/mod/fabric-api) or NeoForge 26.3.0.99+
- [BrainageLib](https://github.com/brainage04/BrainageLib) 2.0.0+ and below 3.0.0 ([download the latest release](https://github.com/brainage04/BrainageLib/releases/latest))

## Commands

`/admintoolkit` and `/admintoolkit help` are open to everyone, `/admintoolkit config` and every other command need game master permission (level 2), and `[targets]` defaults to the player running the command.

- `/admintoolkit [help]` - lists the commands
- `/maxenchant [targets] [preferred...]` - replaces the enchantments on each target's held item with every applicable non-curse enchantment at its maximum level, and up to eight preferred enchantments may follow the targets, winning any conflict in the order given, and explicit preferences can include curses
- `/kit <netherite|ranged|elytra> [targets]` - gives unbreakable gear enchanted as by `/maxenchant`, where `netherite` is full armour, sword, spear, mace, pickaxe, axe, shovel and shield, `ranged` is bow, crossbow, trident and 64 arrows, and `elytra` is elytra and 64 flight-duration-3 rockets without explosions
- `/heal [targets]` - restores health, hunger, saturation and air, puts out fire, thaws, and removes harmful effects
- `/fly [targets] [true|false]` - toggles, or sets, flight for survival and adventure players, and changing game mode resets it, as in vanilla
- `/more [targets]` - fills each target's held stack to its maximum stack size
- `/setupgamerules <survival|sandbox>` - applies the server's preferred vanilla gamerules to this world, where `survival` keeps vanilla damage and turns every config toggle off, and `sandbox` turns every config toggle on and disables fall, fire, drowning and freezing damage, and the toggles are saved to `config/admintoolkit.json`
- `/setupscoreboard` - creates and displays Health, Deaths and Kills objectives
- `/admintoolkit config [status]` - shows every setting
- `/admintoolkit config <setting> [status]` - shows one toggle
- `/admintoolkit config <setting> <enable|disable|toggle>` - changes a toggle, saves it and applies it at once
- `/admintoolkit config rankings [status]` - shows the enchantment rankings
- `/admintoolkit config reload` - re-reads `config/admintoolkit.json`

Listed in [BrainageLib's](https://github.com/brainage04/BrainageLib#commands) `/servermods` help and first-join notice.

## Config

`config/admintoolkit.json` holds every setting and is global, shared by all worlds. Edits apply with `/admintoolkit config reload`. A file that fails to load is never overwritten, and `/maxenchant` and `/kit` fail until it loads.

Toggles, all `false` by default:

- `disable_durability` - prevents durability damage to item stacks
- `disable_item_decrement` - prevents ordinary item and ammunition consumption, and fired arrows cannot be picked up, preventing duplication
- `disable_bucket_decrement` - preserves the source bucket when creating a filled bucket result
- `instant_consume` - reduces food, drink and other consumable use time to one tick
- `disable_hunger` - keeps hunger full and stops saturation from draining
- `free_enchanting` - enchanting tables and anvils cost no levels and have no level requirement, and lapis and anvil materials are still used
- `disable_too_expensive` - anvil costs of 40 levels or more are capped at 39 instead of showing "Too Expensive!", and stacked inputs are still refused
- `disable_item_cooldowns` - removes item cooldowns (ender pearls, wind charges, chorus fruit, goat horns and similar), and shields can no longer be disabled by axes

`enchantment_rankings` lists enchantments from most to least preferred in each ranking, and an enchantment may appear in only one ranking. The default file:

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
  ],
  "disable_durability": false,
  "disable_item_decrement": false,
  "disable_bucket_decrement": false,
  "instant_consume": false,
  "disable_hunger": false,
  "free_enchanting": false,
  "disable_too_expensive": false,
  "disable_item_cooldowns": false
}
```

## Documentation

- [Building and GameTests](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/GRADLE_RUN_TASKS.md)
- [Releases](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/RELEASE.md)
- [Modrinth publishing](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/MODRINTH.md)
- [CurseForge publishing](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/CURSEFORGE.md)
- [Development](docs/DEVELOPMENT.md) - BrainageLib setup for local builds and the config tests
