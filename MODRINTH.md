# NotKillable

> Keep selected players safe from the vanilla `/kill` command.

**Server-side · OP-managed · Persistent state · One jar per Minecraft major-version line**

---

## Overview

NotKillable is a lightweight server-side Minecraft mod that prevents the vanilla `/kill` command from killing selected players.

Administrators can enable protection for any player. A protected player may also be allowed to kill themselves when explicitly enabled. Other players, the console, and command blocks still cannot bypass the protection.

## Features

- Protects selected players from the vanilla `/kill` command.
- Supports explicitly enabling and disabling protection.
- Includes a separate self-kill permission.
- `/notkillable` and `/selfkillable` require OP / permission level 2 / `COMMANDS_GAMEMASTER`.
- Protection and self-kill permission persist across server restarts.
- Only the vanilla `/kill` path is blocked. Normal damage sources such as falling, lava, mobs, and PvP are unaffected.
- Server-side installation only; clients do not normally need the mod.
- Supports multiple Minecraft major-version lines across Fabric, Forge, and NeoForge.

## Commands

```text
/notkillable <player>
/notkillable <player> true
/notkillable <player> false

/selfkillable <player>
/selfkillable <player> true
/selfkillable <player> false
```

| Command | Description |
|---|---|
| `/notkillable <player>` | Enable `/kill` protection |
| `/notkillable <player> true` | Explicitly enable `/kill` protection |
| `/notkillable <player> false` | Disable `/kill` protection |
| `/selfkillable <player>` | Allow the target player to self-kill |
| `/selfkillable <player> true` | Explicitly allow the target player to self-kill |
| `/selfkillable <player> false` | Prevent the target player from self-killing |

## Usage Example

Protect Steve:

```text
/notkillable Steve
```

Allow Steve to kill himself:

```text
/selfkillable Steve true
```

With both options enabled:

- Steve can die by running `/kill Steve` himself.
- Other players and the console still cannot kill Steve with `/kill`.
- If `selfkillable` is disabled, Steve cannot self-kill through `/kill` either.

## Important Behavior

- `notkillable` and `selfkillable` are independent settings.
- A player can self-kill only when both `notkillable=true` and `selfkillable=true`.
- Enabling `selfkillable` alone does not provide protection from `/kill`.
- Protection only applies to the vanilla `/kill` command, not ordinary damage deaths.
- Protection state is stored in persistent player data and survives server restarts.
- Install only one jar matching your loader and Minecraft major-version line. Do not install multiple variants at the same time.

---

## Compatibility

Choose the single jar matching your server loader and Minecraft major-version line.

| Loader | Minecraft |
|---|---|
| Fabric | 1.14.x, 1.15.x, 1.16.x, 1.17.x, 1.18.x, 1.19.x, 1.20.x, 1.21.x, 26.x |
| NeoForge | 1.21.x, 26.x |
| Forge | 1.7.10, 1.12.2, 1.14.x, 1.15.x, 1.16.x, 1.17.x, 1.18.x, 1.19.x, 1.20.x, 1.21.x |

Each major-version line has one jar. Example filenames:

- `notkillable-fabric-1.20.x-1.1.0.jar`
- `notkillable-forge-1.21.x-1.1.0.jar`
- `notkillable-neoforge-26.x-1.1.0.jar`

## Installation

1. Install the appropriate Fabric Loader, Forge, or NeoForge server.
2. On Modrinth, download the jar matching your loader and Minecraft major-version line.
3. Place the jar in the server's `mods/` directory.
4. Restart the server.
5. Run `/notkillable` or `/selfkillable` as an operator.

The mod is normally server-side only. It can also be installed in single-player when using the integrated server.

---

## Compatibility Notes and Support

- Java root package: `top.meali.notkillable`
- Maven group: `top.meali`
- License: MPL-2.0
- Each major-version line is built against a representative Minecraft and loader version, with metadata declaring the full supported line.
- CI validates jar metadata, entry classes, Java bytecode versions, icons, and Mixin refmaps.
- Every patch release within each major-version line has not been individually tested with a real server startup.

When reporting an issue, please include:

- Loader and full loader version
- Full Minecraft version
- Jar filename
- Server startup log and relevant errors

- GitHub: [voidcatcn/notkillable](https://github.com/voidcatcn/notkillable)
- Releases: [Download page](https://github.com/voidcatcn/notkillable/releases)
