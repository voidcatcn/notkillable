# NotKillable

> Protect selected players from vanilla `/kill` with persistent, OP-managed settings and optional self-kill permissions.

**Server-side · OP-managed · Persistent state · One jar per Minecraft major-version line**

[GitHub](https://github.com/voidcatcn/notkillable) · [Releases](https://github.com/voidcatcn/notkillable/releases) · [Modrinth](https://modrinth.com/mod/notkillable)

---

## Overview

**NotKillable** is a lightweight server-side Minecraft mod that prevents the vanilla `/kill` command from killing selected players.

Administrators can protect any player with a single command. A separate self-kill permission allows a protected player to die through `/kill` only when they execute the command on themselves. Other players, the console, and command blocks still cannot bypass the protection.

The mod focuses on one job: make `/kill` respect a persistent, per-player safety setting without changing normal survival gameplay.

---

## Features

### Persistent Player Protection

- Protect selected players from the vanilla `/kill` command.
- Enable or disable protection explicitly.
- Protection is stored in persistent player data and survives server restarts.

### Optional Self-Kill Permission

- A separate `/selfkillable` setting controls whether a protected player may kill themselves.
- Self-kill works only when the player is both protected and self-killable.
- Enabling self-kill permission does not remove protection from other players or the console.

### OP-Only Management

- `/notkillable` and `/selfkillable` require OP / permission level 2 / `COMMANDS_GAMEMASTER`.
- Regular players cannot change protection settings.

### Focused and Server-Side

- Only the vanilla `/kill` path is blocked.
- Falling, lava, mobs, PvP, and other normal damage sources continue to work normally.
- Clients do not normally need to install the mod.
- One jar is provided for each supported Minecraft major-version line.

---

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
| `/selfkillable <player> true` | Explicitly allow self-kill |
| `/selfkillable <player> false` | Prevent self-kill |

### Example

Protect Steve:

```text
/notkillable Steve
```

Allow Steve to kill himself:

```text
/selfkillable Steve true
```

Result:

- Steve can die by running `/kill Steve` himself.
- Other players and the console still cannot kill Steve with `/kill`.
- If `selfkillable` is disabled, Steve cannot self-kill through `/kill` either.

---

## Compatibility

Choose the jar matching both your loader and exact Minecraft API line. 1.21.1 and 1.21.11 use separate jars.

| Loader | Minecraft lines | Status |
|---|---|---|
| Fabric | 1.14.x, 1.15.x, 1.16.x, 1.17.x, 1.18.x, 1.19.x, 1.20.x, 1.21.1, 1.21.11, 26.x | Supported |
| NeoForge | 1.21.1, 1.21.11, 26.x | Supported |
| Forge | 1.7.10, 1.12.2, 1.14.x, 1.15.x, 1.16.x, 1.17.x, 1.18.x, 1.19.x, 1.20.x, 1.21.1 | Supported |

Example jar names:

- `notkillable-fabric-1.20.x-1.1.1.jar`
- `notkillable-forge-1.21.1-1.1.1.jar`
- `notkillable-neoforge-26.x-1.1.1.jar`

Do not install multiple NotKillable variants on the same server.

---

## Installation

1. Install the matching Fabric Loader, Forge, or NeoForge server.
2. Download the NotKillable jar for your loader and Minecraft major-version line.
3. Place the jar in the server's `mods/` directory.
4. Restart the server.
5. Run `/notkillable` or `/selfkillable` as an operator.

NotKillable is normally server-side only. It can also be installed in a single-player world that uses the integrated server.

---

## Important Behavior

- `notkillable` and `selfkillable` are independent settings.
- A player can self-kill only when both settings are enabled.
- Enabling `selfkillable` alone does not provide protection from `/kill`.
- Protection only applies to the vanilla `/kill` command.
- The console and other operators cannot bypass protection with `/kill`.
- Protection state survives server restarts.

---

## Known Limitations

- NotKillable does not prevent ordinary damage deaths.
- Each Minecraft major-version line is built against a representative loader and Minecraft version, with metadata declaring the full supported line.
- Not every individual patch release within a version line has been tested with a real server startup.
- Mixing jars from multiple loaders or Minecraft version lines is not supported.

---

## FAQ

### Does this need to be installed on the client?

No. NotKillable is designed as a server-side mod. Clients do not normally need it.

### Does `/selfkillable` remove protection?

No. It only allows the protected player to kill themselves when they execute `/kill` on themselves. Other players and the console remain blocked.

### Does NotKillable block other deaths?

No. It only targets the vanilla `/kill` command. Falling, lava, mobs, PvP, and other normal damage sources are unaffected.

### Does protection survive a restart?

Yes. Protection and self-kill settings are stored in persistent player data.

### Can the console or another OP kill a protected player?

No. Only the protected player can bypass protection through the self-kill setting, and only when targeting themselves.

### Which jar should I download?

Download the jar matching your loader and Minecraft major-version line. See the compatibility table above.

---

## Support

When reporting an issue, include:

- Loader and full loader version
- Full Minecraft version
- NotKillable jar filename
- Server startup log and relevant errors
- Steps to reproduce the problem

Links:

- [GitHub repository](https://github.com/voidcatcn/notkillable)
- [Issue tracker](https://github.com/voidcatcn/notkillable/issues)
- [Release downloads](https://github.com/voidcatcn/notkillable/releases)

---

## Credits and License

- Author: **voidcatcn**
- Java root package: `top.meali.notkillable`
- Maven group: `top.meali`
- License: **MPL-2.0**

Thank you for using NotKillable!
