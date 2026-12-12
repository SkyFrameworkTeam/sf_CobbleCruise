# Design — CobbleCruise

This file only contains what is recorded in the code and in my project notes. Sections marked TODO are for me to write.

## Why this mod exists (the problem it solves on my server)

TODO(Javi): explain what was missing on your server and why you wanted it.

## Key design decisions

- Cruise control for Cobblemon mounts: a toggle key (default U; R clashes with Cobblemon's throw key).
- Turning it on locks the direction you are pressing; pressing another direction re-locks; only the key (or dismounting, changing dimension, disconnecting) turns it off.
- Implemented on the client by holding the movement input (mixin on `KeyboardInput.tick`), because Cobblemon simulates riding on the client.

## Permissions

No commands. TODO(Javi): describe any other permission rules (owner checks, claims, config).

## Naming and versioning

- Naming: every SkyFramework mod starts with `sf_` (project folder, mod id and jar name). Rule set on 2026-10-28.
- Versioning: `mod_version` in `gradle.properties`.
- Jar names follow `sf_<id>-<loader>-<minecraft>-<version>.jar` in the newer mods.

## More detailed notes

- [README.md](README.md)
