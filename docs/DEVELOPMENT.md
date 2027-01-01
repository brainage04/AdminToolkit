# Development

This page covers only what differs from [Building and GameTests](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/GRADLE_RUN_TASKS.md).

The GameTests use BrainageLib's test fixtures (`brainagelib-gametest`), which are not on Maven Central. `ci_prepare_siblings` in `gradle.properties` makes CI clone BrainageLib at commit `b80ce0807c303f8ec3f6f88a03e61431871fd0ee` (v3.3.0, as `brainagelib_version` says) beside the checkout, as `../BrainageLib`, and publish it to its local repo. A local build needs the same:

```shell
git clone https://github.com/brainage04/BrainageLib.git ../BrainageLib
git -C ../BrainageLib checkout b80ce0807c303f8ec3f6f88a03e61431871fd0ee
../BrainageLib/gradlew -p ../BrainageLib publishAllPublicationsToLocalRepository
```

Production GameTests validate entrypoint initialization, gameplay mixins, and commands on each loader. The shared GameTest bodies live in `common/src/gametest` and are compiled into each loader's GameTest source set.

## Config file

`config/admintoolkit.json` loads through BrainageLib's `ConfigFile`. A file that fails to load is never overwritten: the values in effect stay (the defaults at startup) and changes last for the session until a reload succeeds. A missing file is recreated with the defaults.

BrainageLib tests the shared config command, broken files included. The GameTests here cover every setting, the rankings and the presets.
