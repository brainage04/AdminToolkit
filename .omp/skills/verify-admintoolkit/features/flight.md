# Control flight

Players can toggle flight or set an explicit state for their current mode.

## Sub-features

- `toggle` enables survival flight.
- `mode` distinguishes adventure and creative.

## How to get to it (user POV)

Use `/fly`, `/fly @s true` and `/fly @s false`.

## Driving it with the Fabric server

Preconditions: Start the flight case in survival.

- **Toggle.** `/fly` enables flight. After the menu closes, `/fly @s false` revokes permission and stops active flight.
- **Change mode.** Enable in adventure and disable in creative. Creative retains flight. Returning to survival clears it.

## Gotchas

The fixture sets active flight. It does not verify keyboard takeoff.
