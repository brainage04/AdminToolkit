# Fill a stack

The selected stack fills without switching slots.

## Sub-features

- `fill` increases the held apple count.
- `permission` checks command availability.

## How to get to it (user POV)

Hold an apple and enter `/more` as a game master.

## Driving it with the Fabric server

Preconditions: The first case selects the apple slot.

- **Fill.** The server checks for 64 apples in the main hand.
- **Restrict.** The flight case parses `more` without permissions and finds no executable command.

## Gotchas

The permission check parses the command. It does not submit a second request.
