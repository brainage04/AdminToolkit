# AdminToolkit verification map

Launch `skill://verify-admintoolkit` with the BrainageLib revision in `gradle.properties:32`. The server runs commands as an embedded player with elevated permissions and suppressed output. Pair each command with the case that checks player state. Neither client chat nor remote targets are covered. Investigate rankings errors separately from the utility results.

## Features

- Fill a stack: `skill://verify-admintoolkit/features/stack.md`
- Restore a player: `skill://verify-admintoolkit/features/heal.md`
- Control flight: `skill://verify-admintoolkit/features/flight.md`
