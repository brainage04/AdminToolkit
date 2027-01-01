# Restore a player

Healing clears adverse conditions while keeping Speed.

## Sub-features

- `restore` restores health, food, saturation and air.
- `effects` removes poison, fire and freezing.

## How to get to it (user POV)

Run `/heal` without a target.

## Driving it with the Fabric server

Preconditions: The player case lowers health and food and applies both Poison and Speed.

- **Recover.** Check the player case for full health and air, food and saturation at 20 and zero frozen ticks.
- **Compare.** The same case requires Speed to remain after fire and Poison clear.

## Gotchas

The fixture supplies the initial effects. This run does not exercise the command on another player.
