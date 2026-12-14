# Development

This page covers only what differs from [Building and GameTests](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/GRADLE_RUN_TASKS.md).

The GameTests use BrainageLib's test fixtures (`brainagelib-gametest`), which are not on Maven Central. `ci_prepare_siblings` in `gradle.properties` makes CI clone BrainageLib at commit `d783aa0a761aa6523fbf3ed291d7b5ca288fbffc` (the `v2.0.0` tag) beside the checkout, as `../BrainageLib`, and publish it to its local repo. A local build needs the same:

```shell
git clone --branch v2.0.0 https://github.com/brainage04/BrainageLib.git ../BrainageLib
../BrainageLib/gradlew -p ../BrainageLib publishAllPublicationsToLocalRepository
```

Production GameTests validate entrypoint initialization, gameplay mixins, and commands on each loader. The shared GameTest bodies live in `common/src/gametest` and are compiled into each loader's GameTest source set.

## Config file

`config/admintoolkit.json` loads through BrainageLib's `ConfigFile`, which refuses to save after a failed load. Every write is atomic, so a reader sees either the old file or the complete new one. The file is written when it is missing and whenever a config command or `/setupgamerules` changes a toggle. A document is rejected unless it is an object with an `enchantment_rankings` array of unique, valid enchantment IDs and every toggle present is a boolean. Missing toggles stay off. A file that fails to load stays as it is. The manager keeps the reason, `/maxenchant` and `/kit` fail with it, `/admintoolkit config` reports it, and a successful reload clears it.

`AdminToolkitConfigManagerTest` (`:fabric:test`) covers the created defaults, the round trip, rejected documents at start and on reload, and a failed save. The GameTests run against a throwaway config directory, so they never write the server's own file, and `operatorConfigCommandsChangeSettingsAndReload` drives the config commands and a reload through the dispatcher.
