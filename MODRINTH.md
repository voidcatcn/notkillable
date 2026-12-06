<p align="center">
  <img src="https://raw.githubusercontent.com/voidcatcn/notkillable/main/platforms/fabric/src/main/resources/notkillable.png" width="180" alt="NotKillable icon">
</p>

<h1 align="center">NotKillable</h1>

<p align="center"><strong>Keep selected players safe from the vanilla <code>/kill</code> command.</strong></p>

<p align="center">
  <img src="https://img.shields.io/badge/server--side-required-brightgreen" alt="Server-side required">
  <img src="https://img.shields.io/badge/client--side-not%20required-blue" alt="Client-side not required">
  <img src="https://img.shields.io/badge/license-MPL--2.0-orange" alt="MPL-2.0">
</p>

<p align="center">
  <a href="https://github.com/voidcatcn/notkillable"><img src="https://img.shields.io/badge/GitHub-Repository-181717?logo=github&logoColor=white" alt="GitHub"></a>
  <a href="https://github.com/voidcatcn/notkillable/releases"><img src="https://img.shields.io/badge/GitHub-Releases-181717?logo=github&logoColor=white" alt="Downloads"></a>
  <a href="https://modrinth.com/mod/notkillable"><img src="https://img.shields.io/badge/Modrinth-NotKillable-00AF5C?logo=modrinth&logoColor=white" alt="Modrinth"></a>
</p>

<br>

---

## About

**NotKillable** is a lightweight server-side Minecraft mod that prevents the vanilla `/kill` command from killing selected players.

Administrators can protect any player with a single command. A separate self-kill permission allows a protected player to die through `/kill` only when they execute the command on themselves. Other players, the console, and command blocks still cannot bypass the protection.

The mod focuses on one job: make `/kill` respect a persistent, per-player safety setting without changing normal survival gameplay.

<br>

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

<br>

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

<br>

---

## Compatibility & Dependencies

| Minecraft | Loader | Status | Jar |
|---|---|---|---|
| 1.14.x, 1.15.x, 1.16.x, 1.17.x, 1.18.x, 1.19.x, 1.20.x, 1.21.x, 26.x | Fabric | ✅ Supported | One jar per major-version line |
| 1.21.x, 26.x | NeoForge | ✅ Supported | One jar per major-version line |
| 1.7.10, 1.12.2, 1.14.x, 1.15.x, 1.16.x, 1.17.x, 1.18.x, 1.19.x, 1.20.x, 1.21.x | Forge | ✅ Supported | One jar per major-version line |

Choose the single jar matching both your **loader** and **Minecraft major-version line**.

Examples:

- `notkillable-fabric-1.20.x-1.1.0.jar`
- `notkillable-forge-1.21.x-1.1.0.jar`
- `notkillable-neoforge-26.x-1.1.0.jar`

Do not install multiple NotKillable variants on the same server.

<br>

---

## Installation

1. Install the matching Fabric Loader, Forge, or NeoForge server.
2. Download the NotKillable jar for your loader and Minecraft major-version line.
3. Place the jar in the server's `mods/` directory.
4. Restart the server.
5. Run `/notkillable` or `/selfkillable` as an operator.

NotKillable is normally server-side only. It can also be installed in a single-player world that uses the integrated server.

<br>

---

## Important Behavior

- `notkillable` and `selfkillable` are independent settings.
- A player can self-kill only when both settings are enabled.
- Enabling `selfkillable` alone does not provide protection from `/kill`.
- Protection only applies to the vanilla `/kill` command.
- The console and other operators cannot bypass protection with `/kill`.
- Protection state survives server restarts.

<br>

---

## Known Limitations

- NotKillable does not prevent ordinary damage deaths.
- Each Minecraft major-version line is built against a representative loader and Minecraft version, with metadata declaring the full supported line.
- Not every individual patch release within a version line has been tested with a real server startup.
- Mixing jars from multiple loaders or Minecraft version lines is not supported.

<br>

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

<br>

---

## Support

When reporting an issue, include:

- Loader and full loader version
- Full Minecraft version
- NotKillable jar filename
- Server startup log and relevant errors
- Steps to reproduce the problem

- GitHub: [voidcatcn/notkillable](https://github.com/voidcatcn/notkillable)
- Issues: [Report an issue](https://github.com/voidcatcn/notkillable/issues)
- Releases: [Download page](https://github.com/voidcatcn/notkillable/releases)

<br>

---

## Credits & License

- Author: **voidcatcn**
- Java root package: `top.meali.notkillable`
- Maven group: `top.meali`
- License: **MPL-2.0**

Thank you for using NotKillable!
