# Sails and Airships Hotfix (Minecraft 26.1.2, Fabric)

A tiny mixin mod that fixes a disconnect bug in [Sails and Airships](https://modrinth.com/mod/sails-and-airships)
1.0.5 (mod id `magicdrive`). Unofficial; not affiliated with the Sails and Airships team.

## The bug

Opening a second single-player world in the same session, or joining a server after `/reload`, disconnects you:

```
Failed to encode packet 'clientbound/minecraft:custom_payload' (fabric:recipe_sync)
Caused by: java.lang.IllegalStateException: Can't encode 'net.sailsandblimps.mod.recipe.SailBulkDyeRecipe@…',
           expected 'net.sailsandblimps.mod.recipe.SailBulkDyeRecipe@…'
```

`SailBulkDyeRecipe` and `FlagCraftingRecipe` use `StreamCodec.unit(new …())` as their network codec, which only accepts
a value equal to that one instance, but every data load creates new recipe instances and the classes have no
`equals()`. The hotfix gives both (stateless) classes an `equals()`/`hashCode()` that treats all instances as equal.

## Install

Put the jar next to Sails and Airships on **both** the server and clients (single player runs its own server). It has
no content or network changes, so a client without it can still join a server with it. Without Sails and Airships it
does nothing. Remove it once Sails and Airships ships its own fix. The log says `Patched recipe sync for …` at startup.

## Build and test

Copy `sailsandairships-1.0.5+26.1.2.jar` into `libs/` (not redistributed), then `./gradlew build gametestJar`.

The game tests (`src/gametest`) cannot run under `runGameTest`: Sails and Airships registers entity data serializers
the vanilla way, which Fabric API refuses in development environments only. Run them on a plain Fabric 26.1.2 server
instead, with `mods/` holding Fabric API, `fabric-gametest-api-v1` (4.0.18), Sails and Airships, this mod and the
`-gametest` jar:

```sh
java -Dfabric-api.gametest -jar fabric-server-launch.jar nogui
```

Expected: `All 4 required tests passed`. Without this mod, the three hotfix tests fail with the `Can't encode` error.
