# NotKillable

> 让指定玩家不再受原版 `/kill` 命令影响。  
> Keep selected players safe from the vanilla `/kill` command.

**服务端模组 · 仅 OP 可管理 · 状态持久化 · 每个 Minecraft 大版本线一个 jar**

---

## 中文介绍

NotKillable 是一个轻量的服务端 Minecraft 模组。管理员可以为玩家开启 `/kill` 保护，使目标玩家不会被原版 `/kill` 命令杀死。

需要自杀的受保护玩家也可以单独开启权限。启用后，只有玩家本人通过 `/kill` 杀死自己时才会生效；其他玩家、控制台和命令方块仍然无法绕过保护。

### 功能

- 保护指定玩家，不受原版 `/kill` 影响。
- 支持显式开启和关闭保护。
- 支持单独的“允许自杀”开关。
- `/notkillable` 与 `/selfkillable` 均仅 OP / permission level 2 / `COMMANDS_GAMEMASTER` 可用。
- 状态使用实体持久标签 / NBT 保存，服务器重启后仍然保留。
- 只拦截原版 `/kill` 路径，不影响摔伤、岩浆、怪物、PvP 等普通死亡来源。
- 服务端安装即可，客户端无需安装。
- 支持 Fabric、Forge 和 NeoForge 的多个 Minecraft 大版本线。

### 命令

```text
/notkillable <玩家>
/notkillable <玩家> true
/notkillable <玩家> false

/selfkillable <玩家>
/selfkillable <玩家> true
/selfkillable <玩家> false
```

| 命令 | 作用 |
|---|---|
| `/notkillable <玩家>` | 开启 `/kill` 保护 |
| `/notkillable <玩家> true` | 显式开启 `/kill` 保护 |
| `/notkillable <玩家> false` | 关闭 `/kill` 保护 |
| `/selfkillable <玩家>` | 允许目标玩家自杀 |
| `/selfkillable <玩家> true` | 显式允许目标玩家自杀 |
| `/selfkillable <玩家> false` | 禁止目标玩家自杀 |

### 使用示例

保护 Steve：

```text
/notkillable Steve
```

允许 Steve 自杀：

```text
/selfkillable Steve true
```

此时：

- Steve 使用 `/kill Steve` 可以死亡。
- 其他玩家或控制台执行 `/kill Steve` 仍然无法杀死 Steve。
- 如果关闭 `selfkillable`，Steve 自己也无法通过 `/kill` 死亡。

### 重要行为说明

- `notkillable` 和 `selfkillable` 是两个独立开关。
- 只有 `notkillable=true` 且 `selfkillable=true` 时，玩家才可以自我 `/kill`。
- 单独开启 `selfkillable` 不会提供 `/kill` 保护。
- 保护不会阻止普通伤害死亡，只针对原版 `/kill`。
- 受保护玩家的状态保存在服务器玩家数据中，重启后不会丢失。
- 同一服务器只需安装对应加载器和 Minecraft 版本线的一个 jar，不要同时放置多个变体。

---

## 兼容矩阵

选择与服务器加载器、Minecraft 大版本线对应的一个 jar 即可。

| 加载器 | Minecraft |
|---|---|
| Fabric | 1.14.x、1.15.x、1.16.x、1.17.x、1.18.x、1.19.x、1.20.x、1.21.x、26.x |
| NeoForge | 1.21.x、26.x |
| Forge | 1.7.10、1.12.2、1.14.x、1.15.x、1.16.x、1.17.x、1.18.x、1.19.x、1.20.x、1.21.x |

每个大版本线只发布一个 jar，例如：

- `notkillable-fabric-1.20.x-1.1.0.jar`
- `notkillable-forge-1.21.x-1.1.0.jar`
- `notkillable-neoforge-26.x-1.1.0.jar`

### 安装

1. 安装对应的 Fabric Loader、Forge 或 NeoForge 服务端。
2. 在 Modrinth 的版本列表中选择匹配加载器和 Minecraft 大版本线的 jar。
3. 将 jar 放入服务器的 `mods/` 目录。
4. 重启服务器。
5. 以 OP 身份执行 `/notkillable` 或 `/selfkillable`。

客户端通常不需要安装；单人游戏使用内置服务端时也可以安装。

---

## English

NotKillable is a lightweight server-side Minecraft mod that prevents the vanilla `/kill` command from killing selected players.

### Features

- Protect selected players from the vanilla `/kill` command.
- Allow a protected player to kill themselves when explicitly enabled.
- `/notkillable` and `/selfkillable` require OP / permission level 2 / `COMMANDS_GAMEMASTER`.
- Protection and self-kill permission persist across server restarts.
- Only the vanilla `/kill` path is blocked; normal damage sources still work.
- Server-side installation only; clients do not normally need the mod.
- One jar per Minecraft major-version line.

### Commands

```text
/notkillable <player> [true|false]
/selfkillable <player> [true|false]
```

With both `notkillable` and `selfkillable` enabled, only the player themself can use `/kill` on themself. Other players, the console, and command blocks cannot bypass the protection.

### Compatibility

- Fabric: 1.14.x-1.21.x, 26.x
- NeoForge: 1.21.x, 26.x
- Forge: 1.7.10, 1.12.2, 1.14.x-1.21.x

Choose the single jar matching your loader and Minecraft major-version line.

---

## 兼容说明与支持

- Java 根包：`top.meali.notkillable`
- Maven group：`top.meali`
- 许可证：MPL-2.0
- 每个大版本线使用代表性 Minecraft / 加载器版本构建，并在 metadata 中声明整条版本线范围。
- CI 会检查 jar 元数据、入口类、Java 字节码版本、图标和 Mixin refmap。
- 尚未对版本线内每个补丁版本逐一进行真实服务器启动测试。

遇到问题时，请在 GitHub Issues 中提供：

- 加载器与完整版本号
- Minecraft 完整版本号
- 使用的 jar 文件名
- 服务端启动日志和相关报错

- GitHub：[voidcatcn/notkillable](https://github.com/voidcatcn/notkillable)
- Releases：[下载页面](https://github.com/voidcatcn/notkillable/releases)
