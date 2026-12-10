# Development

This page covers only what differs from [Building and GameTests](https://github.com/brainage04/MinecraftModConventions/blob/main/docs/GRADLE_RUN_TASKS.md).

The GameTests use BrainageLib's test fixtures (`brainagelib-gametest`), which are not on Maven Central. `ci_prepare_siblings` in `gradle.properties` makes CI clone BrainageLib at commit `8961983d3b6fab6a61a46f6c9b0fe2d82953c800` (the 1.3.0 line, as `brainagelib_version` says) beside the checkout, as `../BrainageLib`, and publish it to its local repo. A local build needs the same:

```shell
git clone https://github.com/brainage04/BrainageLib.git ../BrainageLib
git -C ../BrainageLib checkout 8961983d3b6fab6a61a46f6c9b0fe2d82953c800
../BrainageLib/gradlew -p ../BrainageLib publishAllPublicationsToLocalRepository
```

Production GameTests validate entrypoint initialization, gameplay mixins, and commands on each loader. The shared GameTest bodies live in `common/src/gametest` and are compiled into each loader's GameTest source set.

## Rankings-file recovery

`config/brainageserverutils.json` loads through BrainageLib's `JsonFile`, whose default `KEEP_ORIGINAL` policy refuses to save after a failed load. The file is only written to create the defaults when it is missing, and that write goes through `AtomicFiles`, so a reader sees either the old file or the complete new one. Malformed JSON, a wrong shape and duplicate enchantment IDs are rejected rather than repaired. An unreadable file stays as it is. Commands that need the rankings fail with the reason, and a corrected file is picked up on the next use, since the file is read on every use.

GameTests cover the previous version's file format, the exact bytes of the recreated defaults, and an unreadable file surviving a command and a restart unchanged.
