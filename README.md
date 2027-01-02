# AdminToolkit

AdminToolkit is a server-side Fabric and NeoForge mod for Minecraft 26.4.1 that adds kits, utility commands and settings for durability, hunger, enchanting and more.

## Features

- **Settings**: on/off settings for durability, consumption, hunger, enchanting, cooldowns and Night Vision, listed under Config. The defaults leave the game as it is
- **Free enchanting and free anvils on vanilla clients**: with `free_enchanting` on, unmodified clients can click any enchanting-table option, even with an empty lapis slot, and with `free_anvils` on they can take any anvil result, except one that shows "Too Expensive!" while `too_expensive_limit` is on
- **Kits**: Unbreakable equipment enchanted as by `/maxenchant`, a starter kit and six PvP kits
- **Kits ready to use**: armor goes on, and every kit fills the hotbar in one order. What you wore or held there moves to the last inventory slots, or drops at your feet when the inventory is full
- **Player utility commands**: `/maxenchant`, `/heal`, `/fly`, `/more`, `/nightvision` and the setup commands
- **Objectives**: Health, Deaths, Kills and Diamond Ore Mined (both ore types, excluding Silk Touch)
- **Enchantment rankings**: `/maxenchant` and the Netherite, Diamond, Ranged and Elytra kits resolve conflicts by command preferences, then rankings, then enchantment ID. When ID order decides, `/maxenchant` reports its choice and how to override it, e.g. `/maxenchant @s minecraft:silk_touch`
- **Safe config file**: saving replaces the file atomically, and a file that cannot be read is never overwritten: the server starts with the defaults and the log says why

## Requirements

- Minecraft 26.4.1
- Java 25+
- Fabric Loader 0.20.0+ w/ [Fabric API](https://modrinth.com/mod/fabric-api) or NeoForge 26.4.0.0-beta+
- [BrainageLib](https://github.com/brainage04/BrainageLib) 1.0.0+ and below 2.0.0 ([download the latest release](https://github.com/brainage04/BrainageLib/releases/latest))

## Commands

Anyone can use `/admintoolkit help` (or `/admintoolkit`) and `/nightvision`. The help page lists the operator commands you have permission to use. The other commands are for operators (level 2 or higher). In single-player, you can use the `config` commands in your own world with cheats off. Command blocks and functions cannot use them, nor `/setupgamerules survival` and `/setupgamerules sandbox`, which change the same settings. `[targets]` defaults to the player running the command.

- `/maxenchant [targets] [preferred...]` - replaces the enchantments on each target's held item with every applicable non-curse enchantment at its maximum level, and up to eight preferred enchantments may follow the targets, winning any conflict in the order given, and explicit preferences can include curses
- `/kit <netherite|diamond|ranged|elytra> [targets]` - gives unbreakable gear enchanted as by `/maxenchant`, where `netherite` and `diamond` are full armor, sword, spear, mace, pickaxe, axe, shovel and shield, `ranged` is bow, crossbow, trident and 64 arrows, and `elytra` is elytra and 64 flight-duration-3 rockets without explosions
- `/kit <starter|barebones|bow|classic|instant_crossbow|instant_firework_crossbow|uhc> [targets]` - BrainageKits: gives stone tools, leather armor and food (starter) or a PvP kit, using the loot tables in `admintoolkit:kits/`
- Hotbar order of every kit: sword, axe or fishing rod, shovel or bow, pickaxe, food, best food, lava, blocks, water
    - In a kit with both, the fishing rod and the bow keep their slot, and the axe or shovel takes a free one of the first four or goes above
    - Firework rockets take the pickaxe's slot when it is free, then the free ones
    - Bookshelves stay beside the enchanting table
    - Spear, mace, crossbow and trident take the first free slots, the shield goes in the off hand, and arrows stay in the inventory
    - More lava, blocks and water go above their slot
    - Armor with Curse of Binding stays on, except in creative mode
- `/heal [targets]` - restores health, hunger, saturation and air, puts out fire, thaws, and removes harmful effects
- `/fly [targets] [true|false]` - toggles, or sets, flight for survival and adventure players, and changing game mode resets it, as in vanilla
- `/more [targets]` - fills each target's held stack to its maximum stack size
- `/nightvision` - BrainageUtilities: toggles infinite Night Vision for yourself, even after death or drinking milk
- `/setupgamerules <survival|sandbox>` - applies the server's preferred vanilla gamerules, where `survival` keeps vanilla damage and gives every setting its default, and `sandbox` gives every setting the other value and disables fall, fire, drowning and freezing damage
- `/setupgamerules brainage` - BrainageGamerules: sets Hard difficulty, keeps inventory, sets sleep to 10% and respawn radius to 0, disables mob griefing, mob and block explosion drop decay, the locator bar, player and elytra movement checks and phantoms, and shows Health in the player list, Deaths below names and Diamond Ore Mined in the sidebar while tracking Kills
- `/setupscoreboard` - creates and displays Health, Deaths and Kills objectives
- `/admintoolkit config [status]` - shows every on/off setting
- `/admintoolkit config <setting> [status|enable|disable|toggle]` - shows or changes one on/off setting and saves the change
- `/admintoolkit config enchantment_rankings` - shows the enchantment rankings
- `/admintoolkit config reload` - re-reads `config/admintoolkit.json`

## Config

`config/admintoolkit.json` holds every setting and applies to every world. `/admintoolkit config reload` applies hand edits. On/off settings:

- `allow_night_vision` (default `false`) - lets players use `/nightvision`
- `durability` (default `true`) - tools, weapons and armor wear out
- `use_up_items` (default `true`) - using an item or firing ammunition takes one from the stack. While it is off, fired arrows cannot be picked up, which prevents duplication
- `use_up_buckets` (default `true`) - filling a bucket uses up the empty one
- `instant_consume` (default `false`) - reduces food, drink and other consumable use time to one tick
- `hunger` (default `true`) - players get hungry. While it is off, hunger stays full and saturation does not drain
- `free_enchanting` (default `false`) - enchanting tables need no levels and no lapis
- `free_anvils` (default `false`) - anvils need no levels and keep your repair material. Enchanted books and the second item of two are still used up
- `too_expensive_limit` (default `true`) - anvils refuse costs of 40 levels or more as "Too Expensive!". While it is off, those costs are capped at 39, and stacked inputs are still refused
- `item_cooldowns` (default `true`) - items such as ender pearls, wind charges, chorus fruit and goat horns have to cool down, and axes can disable shields

`enchantment_rankings` lists enchantments from most to least preferred in each ranking, and an enchantment may appear in only one ranking. The default file:

```json
{
  "durability": true,
  "use_up_items": true,
  "use_up_buckets": true,
  "instant_consume": false,
  "hunger": true,
  "free_enchanting": false,
  "free_anvils": false,
  "too_expensive_limit": true,
  "item_cooldowns": true,
  "allow_night_vision": false,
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
- [Development](docs/DEVELOPMENT.md) - BrainageLib setup for local builds and the config file tests
