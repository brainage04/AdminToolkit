---
name: verify-admintoolkit
description: Check AdminToolkit stack filling, healing and flight commands against server-side player state.
---

# Verify AdminToolkit

## Doctor

Read `skill://verify-admintoolkit/features/README.md`. Use a disposable checkout and one shell for both blocks. Require a ready node with room for the 12G GameTest gate in `~/agent-work/verify/repos/AdminToolkit.toml`. Repeat after any failure.

```bash
lib=/srv/agent-ssd1/verify-siblings/brainagelib-1.3.0-fix/BrainageLib
test -x "$lib/gradlew" && test -x ./gradlew && test ! -e utility.xml && nomad-heavy --status
```

## Launch

```bash
proof=~/agent-work/AdminToolkit/verify/utility/$(date +%s)
mkdir -p "$proof"
nomad-heavy --mem 12G --checkout "$PWD" --sibling "$lib" --cleanup -- bash -ec '
  (cd ../BrainageLib && ./gradlew --no-daemon --console=plain -q publishAllPublicationsToLocalRepository)
  JAVA_TOOL_OPTIONS="-Dfabric-api.gametest.report-file=$PWD/utility.xml" ./gradlew --no-daemon --console=plain :fabric:runProductionServerGameTest
  cat utility.xml
' > "$proof/utility.log" 2>&1
```

## Drive

Wait for `Started game test server`. The first case runs `/more` and `/heal`. The second runs `/fly` across game modes. Follow `AdminToolkitGameTests.java:600-629,686-734`.

## Evidence

Require exit zero, `required tests passed` and `BUILD SUCCESSFUL`. The log ends with the full XML. Require a self-closing `<testcase .../>` for each name:

- `admintoolkit-gametest:admin_toolkit_game_test_player_commands_affect_their_targets`
- `admintoolkit-gametest:admin_toolkit_game_test_flight_and_enchanting_abilities_follow_menu_and_game_mode`

## Cleanup

Wait for `Game test server shutting down`. Nomad cleans the mirror. Discard only the disposable checkout. Reopen `"$proof/utility.log"` and confirm the XML survived.
