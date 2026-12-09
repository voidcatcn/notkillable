# NotKillable

一个服务端 Minecraft 模组：让指定玩家不再被原版 `/kill` 命令杀死。

- Maven group：`top.meali`
- Java 根包：`top.meali.notkillable`
- 当前发布版本：`1.1.2`
- 图标：使用 Minecraft 原版命令方块、barrier 纹理和 ascii 字体生成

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

每个受支持的 Minecraft API 线发布一个 jar；1.21.x 因 API 变化拆为 1.21.1 与 1.21.11。

| 加载器 | Minecraft | jar 名称前缀 |
|---|---|---|
| Fabric | 1.14.x、1.15.x、1.16.x、1.17.x、1.18.x、1.19.x、1.20.x、1.21.1、1.21.11、26.x | `notkillable-fabric-<系列>-1.1.2.jar` |
| NeoForge | 1.21.1、1.21.11、26.x | `notkillable-neoforge-<系列>-1.1.2.jar` |
| Forge | 1.7.10、1.12.2、1.14.x、1.15.x、1.16.x、1.17.x、1.18.x、1.19.x、1.20.x、1.21.1 | `notkillable-forge-<系列>-1.1.2.jar` |

合计 23 个发布产物。`scripts/artifacts.json` 是产物路径、版本范围和入口类的校验与发布清单。

> 新版本使用各版本线内的代表性 Minecraft / 加载器版本构建，并在 metadata 中声明整条版本线范围。CI 会检查 jar 元数据和字节码入口；尚未对版本线内每个补丁版本逐一进行实机启动测试。

## 下载

前往 [GitHub Releases](https://github.com/voidcatcn/notkillable/releases) 下载对应的加载器和 Minecraft 大版本线 jar。每个 Release 同时提供 `SHA256SUMS.txt`。

1.21.x 是例外：1.21.1 与 1.21.11 分别使用不同 jar。

## 构建

> 构建与发布脚本需要 PowerShell 7+（`pwsh`）。

构建全部 23 个产物：

```powershell
.\build-all.ps1
```

CI 使用 `-Group` 把构建拆成 9 个并行任务；本地也可以只构建某一组，例如：

```powershell
.\build-all.ps1 -Group fabric-26 -Java25Home 'C:\Java\jdk25'
```

脚本会按构建目录切换 JDK。需要：

- JDK 8：Forge 1.7.10、1.12.2、1.14.x-1.16.x
- JDK 16：Fabric 1.17.x 的映射工具链；也可由 Gradle 自动下载，但建议预装
- JDK 21：Fabric 1.14.x-1.21.x、Forge 1.17.x-1.21.1、NeoForge 1.21.1/1.21.11
- JDK 25：Fabric / NeoForge 26.x

可显式传入 JDK 路径：

```powershell
.\build-all.ps1 `
  -Java8Home 'C:\Java\jdk8' `
  -Java16Home 'C:\Java\jdk16' `
  -Java21Home 'C:\Java\jdk21' `
  -Java25Home 'C:\Java\jdk25'
```

若本机 Gradle 全局 `init.d` 有错误的本地 Maven 仓库 URL，可使用独立的 Gradle 缓存目录：

```powershell
.\build-all.ps1 -GradleUserHome (Join-Path $env:TEMP 'notkillable-gradle-home')
```

构建完成后：

- `scripts/validate-artifacts.ps1` 校验全部 23 个 jar、版本范围、图标、入口类、Java 字节码版本和 Mixin refmap。
- `scripts/collect-artifacts.ps1` 把普通 jar 收集到 `dist/` 并生成 `SHA256SUMS.txt`。

## GitHub Actions

工作流位于 `.github/workflows/release.yml`，全部构建与发布均在 GitHub Actions 中完成。

- push 到 `main`、pull request、手动运行：在 9 个独立 Windows runner 上并行构建各版本组。
- `Test kill context` job：编译并运行 `SelfKillContext` 回归测试，验证嵌套上下文、自杀死豁免和线程泄漏。
- 汇总 job：下载全部矩阵产物，强制校验恰好 23 个 jar，生成 `SHA256SUMS.txt`，再上传 `dist/` artifact。
- push `v*` tag：构建、汇总和校验成功后创建或更新对应 GitHub Release。
- 手动运行并开启 `publish`：使用 `gradle.properties` 中的版本创建或更新 `v<version>` Release。
- tag 名必须与项目版本一致，例如项目版本为 `1.1.2` 时必须推送 `v1.1.2`。
- Release 上传 23 个 jar 和 `SHA256SUMS.txt`，不会上传 sources/dev jar。

## Modrinth 自动上传

GitHub Actions 可在 GitHub Release 发布后自动向 Modrinth 上传 23 个版本条目。

首次配置：

1. 在 Modrinth 创建项目并确定项目 ID 或 slug。
2. 创建具有 `PROJECT_READ`、`VERSION_READ`、`VERSION_CREATE` 权限的 Modrinth PAT。
3. 在 GitHub 仓库添加 Actions Secret：`MODRINTH_TOKEN`。
4. 在 GitHub 仓库添加 Actions Variable：`MODRINTH_PROJECT_ID`，值为项目 ID 或 slug。

配置命令：

```powershell
$env:MODRINTH_TOKEN | gh secret set MODRINTH_TOKEN --repo voidcatcn/notkillable
gh variable set MODRINTH_PROJECT_ID --repo voidcatcn/notkillable --body <项目ID或slug>
```

本地预演，不会上传：

```powershell
.\scripts\upload-modrinth.ps1 `
  -Project <项目ID或slug> `
  -Version 1.1.2 `
  -ArtifactDirectory .\dist `
  -DryRun
```

发布 tag 或手动运行工作流并开启 `publish` 时，会自动创建缺失的 Modrinth version。已存在的 `version_number` 会跳过，因此失败后可以安全重跑。

## 实现方式

- 1.13+：Brigadier 命令标签作为持久保护状态。
- Fabric：命令注册与 `/kill` 拦截使用 Mixin，并直接拦截 `LivingEntity.kill`。
- Forge/NeoForge 1.17+：以最低优先级注册命令，并增加 `LivingDamageEvent` 检测；现代版本直接识别 `genericKill`，`outOfWorld` 只在命令上下文内识别。
- Forge 1.14.x-1.16.x：命令覆盖 + `LivingDamageEvent` 命令上下文检测。
- 1.7.10 / 1.12.2：命令覆盖 + `LivingHurtEvent` / `LivingDamageEvent` 命令上下文检测。
- 所有命令击杀都会记录线程级目标上下文；只有显式 `selfkillable=true` 的自我击杀允许通过，虚空等普通 `outOfWorld` 伤害不会被误判。

## 图标生成

```powershell
python .\scripts\generate-icon.py --client-jar <Minecraft客户端jar> --output <输出png>
```

脚本会直接读取客户端 jar 中的原版命令方块、barrier 和字体资源。

## 许可证

MPL-2.0
