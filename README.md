# NotKillable

- Maven group：`top.meali`
- Java 根包：`top.meali.notkillable`
- 模组图标：使用 Minecraft 原版命令方块、barrier 纹理和原版 ascii 字体生成

一个服务端 Minecraft 模组：让指定玩家不再被原版 `/kill` 命令杀死。

## 功能

- `/notkillable <player>`：开启 `/kill` 保护。
- `/notkillable <player> true`：显式开启保护。
- `/notkillable <player> false`：关闭保护。
- `/selfkillable <player>`：允许目标玩家通过 `/kill` 杀死自己。
- `/selfkillable <player> true`：显式允许自杀。
- `/selfkillable <player> false`：禁止目标玩家自杀。
- 两条命令都仅 OP / permission level 2 或对应的 `COMMANDS_GAMEMASTER` 权限可执行。
- 保护与自杀许可写入实体持久标签 / 持久 NBT，重启服务器后仍保留。
- `selfkillable` 不会解除 `/notkillable` 保护：只豁免“执行者就是目标玩家”的自我 `/kill`，其他玩家或控制台仍无法杀死受保护玩家。
- 只拦截原版 `/kill` 路径，不取消摔伤、岩浆、怪物等普通死因。

## 兼容矩阵

由于 Minecraft 的映射、命令 API 与加载器 API 在不同大版本之间不兼容，本项目按版本分别产出 jar，不提供“一个 jar 通吃所有版本”的假兼容。

| 加载器 | Minecraft 版本 | 构建目录 |
|---|---|---|
| Fabric | 1.14.4, 1.16.5, 1.18.2, 1.20.1, 1.21.1 | `fabric/` |
| Fabric | 1.21.11 | `fabric-loom-1.21.11/` |
| Fabric | 26.3 | `fabric-loom/` |
| NeoForge | 1.21.1, 1.21.11, 26.3 | `neoforge-modern/` |
| Forge | 1.7.10 | `legacy/forge-1.7.10/` |
| Forge | 1.12.2 | `legacy/forge-1.12.2/` |
| Forge | 1.14.4, 1.16.5 | `forge-legacy-modern/` |
| Forge | 1.18.2, 1.20.1, 1.21.1 | `forge-modern/` |

> 请求中的版本区间需要按版本分别构建；Minecraft 1.14.4 到 1.21.1 之间存在多次二进制/API 断裂，尤其 1.14/1.16 的官方映射名与 1.17+ 不同。

## 构建

推荐使用仓库根目录的脚本，它会按构建目录选择 JDK，并把产物路径打印出来：

```powershell
.\build-all.ps1
```

构建后可统一校验全部 jar 的元数据、Mixin refmap 与占位符：

```powershell
.\scripts\validate-artifacts.ps1
```

也可以单独构建某一项。示例：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot'
$env:GRADLE_USER_HOME = Join-Path $env:TEMP 'notkillable-gradle-home'
.\gradlew.bat buildAll --no-daemon --no-configuration-cache --max-workers=2
```

各子构建的产物位于对应目录的 `build/libs/` 下，例如：

- `fabric/1.21.1/build/libs/notkillable-fabric-1.21.1-1.0.0.jar`
- `neoforge-modern/26.3/build/libs/notkillable-neoforge-26.3-1.0.0.jar`
- `forge-modern/1.21.1/build/libs/notkillable-forge-1.21.1-1.0.0.jar`
- `legacy/forge-1.7.10/build/libs/notkillable-forge-1.7.10-1.0.0.jar`

### JDK 要求

- Forge 1.7.10 / 1.12.2 / 1.14.4 / 1.16.5：JDK 8。
- Fabric 1.14.4–1.21.11、Forge 1.18.2–1.21.1、NeoForge 1.21.1/1.21.11：JDK 21。
- Fabric / NeoForge 26.3：JDK 25。
- `build-all.ps1` 会自动从常见安装目录查找对应 JDK，也支持 `JAVA8_HOME`、`JAVA21_HOME`、`JAVA25_HOME` 环境变量。

如果本机 Gradle 全局 `init.d` 有错误的本地 Maven 仓库 URL，使用隔离的 `GRADLE_USER_HOME`：

```powershell
$env:GRADLE_USER_HOME = Join-Path $env:TEMP 'notkillable-gradle-home'
```

## 实现方式

- 1.13+：Brigadier 命令标签作为持久保护状态。
- 1.14.4/1.16.5：使用对应版本的官方映射源文件和 Forge 事件适配。
- Fabric：命令注册与 `/kill` 拦截使用 Mixin。
- Forge/NeoForge 1.17+：注册命令并监听 `LivingDeathEvent`，只识别 `genericKill` / `outOfWorld` 伤害来源。
- 1.7.10/1.12.2：使用各自时代的 `ICommand` / `FMLServerStartingEvent` 与 `LivingDeathEvent`。
- 所有版本都会重新注册 `/kill` 执行逻辑；仅当执行者与 protected 目标相同且 `selfkillable=true` 时传递线程级豁免标记。

## 测试状态

以下 17 个产物均已成功构建并通过 `scripts/validate-artifacts.ps1`：

- Fabric 1.14.4、1.16.5、1.18.2、1.20.1、1.21.1、1.21.11、26.3
- NeoForge 1.21.1、1.21.11、26.3
- Forge 1.7.10、1.12.2、1.14.4、1.16.5、1.18.2、1.20.1、1.21.1

## 图标生成

```powershell
python .\scripts\generate-icon.py --client-jar <Minecraft客户端jar> --output <输出png>
```

脚本会直接读取客户端 jar 中的原版命令方块、barrier 和字体资源。

## 许可证

