#Requires -Version 7.0
param(
    [string]$Root = (Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)),
    [string]$ArtifactDirectory = ''
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem

$ManifestPath = Join-Path $Root 'scripts/artifacts.json'
$Manifest = Get-Content -LiteralPath $ManifestPath -Raw | ConvertFrom-Json
$Version = [string]$Manifest.version
$Artifacts = @($Manifest.artifacts)

if ($Artifacts.Count -ne 23) {
    throw "产物清单应包含 23 项，实际为 $($Artifacts.Count) 项。"
}

foreach ($Artifact in $Artifacts) {
    if ([string]$Artifact.loader -eq 'fabric' -and [string]$Artifact.minecraftRange -match '^\s*[\[(]') {
        throw "Fabric Minecraft 范围必须使用版本谓词语法，不能使用 Maven 区间: $($Artifact.minecraftRange)"
    }
}

$RootFull = [System.IO.Path]::GetFullPath($Root).TrimEnd([System.IO.Path]::DirectorySeparatorChar)
$ArtifactDirectoryFull = if ($ArtifactDirectory) { [System.IO.Path]::GetFullPath($ArtifactDirectory) } else { $null }
$PropertiesText = Get-Content -LiteralPath (Join-Path $RootFull 'gradle.properties') -Raw
$VersionMatch = [regex]::Match($PropertiesText, '(?m)^version=([^\r\n]+)')
if (-not $VersionMatch.Success -or $VersionMatch.Groups[1].Value.Trim() -ne $Version) {
    throw "gradle.properties 与 scripts/artifacts.json 的版本不一致。"
}

$CommonClasses = @(
    'top/meali/notkillable/KillCommandOverride.class',
    'top/meali/notkillable/NotKillableCommand.class',
    'top/meali/notkillable/NotKillableKillSource.class',
    'top/meali/notkillable/NotKillableState.class',
    'top/meali/notkillable/SelfKillContext.class'
)

function Get-ArtifactPath {
    param([object]$Artifact)
    if ($ArtifactDirectoryFull) {
        return Join-Path $ArtifactDirectoryFull (Split-Path -Leaf ([string]$Artifact.path))
    }
    $Relative = ([string]$Artifact.path).Replace('/', [System.IO.Path]::DirectorySeparatorChar)
    return [System.IO.Path]::GetFullPath((Join-Path $RootFull $Relative))
}

function Assert-InsideRoot {
    param([string]$Path)
    $Prefix = $RootFull + [System.IO.Path]::DirectorySeparatorChar
    if (-not $Path.StartsWith($Prefix, [System.StringComparison]::OrdinalIgnoreCase)) {
        throw "产物路径超出仓库目录: $Path"
    }
}

function Assert-ZipEntry {
    param([object]$Names, [string]$Name)
    if (-not $Names.Contains($Name)) {
        throw "缺少文件: $Name"
    }
}

function Read-ZipText {
    param([object]$Zip, [string]$Name)
    $Entry = $Zip.GetEntry($Name)
    $Reader = [System.IO.StreamReader]::new($Entry.Open())
    try { return $Reader.ReadToEnd() } finally { $Reader.Dispose() }
}

function Get-ExpectedClassMajor {
    param([string]$Series)
    if ($Series -eq '26.x') { return 69 }
    if ($Series -in @('1.21.1', '1.21.11')) { return 65 }
    if ($Series -in @('1.18.x', '1.19.x', '1.20.x')) { return 61 }
    if ($Series -eq '1.17.x') { return 60 }
    return 52
}

function Get-MinecraftTomlRange {
    param([string]$Text)
    $Match = [regex]::Match(
        $Text,
        '(?s)modId\s*=\s*"minecraft".*?versionRange\s*=\s*"([^"]+)"'
    )
    if (-not $Match.Success) { throw '元数据中未找到 minecraft 依赖范围' }
    return $Match.Groups[1].Value
}

function Get-NeoForgeTomlRange {
    param([string]$Text)
    $Match = [regex]::Match(
        $Text,
        '(?s)modId\s*=\s*"neoforge".*?versionRange\s*=\s*"([^"]+)"'
    )
    if (-not $Match.Success) { throw '元数据中未找到 neoforge 依赖范围' }
    return $Match.Groups[1].Value
}

$ExpectedPaths = [System.Collections.Generic.HashSet[string]]::new([System.StringComparer]::OrdinalIgnoreCase)
foreach ($Artifact in $Artifacts) {
    $Path = Get-ArtifactPath -Artifact $Artifact
    Assert-InsideRoot -Path $Path
    [void]$ExpectedPaths.Add($Path)
}

if ($ArtifactDirectoryFull) {
    if (-not (Test-Path -LiteralPath $ArtifactDirectoryFull -PathType Container)) {
        throw "产物目录不存在: $ArtifactDirectoryFull"
    }
    $AllVersionJars = @(
        Get-ChildItem -LiteralPath $ArtifactDirectoryFull -File -Filter '*.jar' |
            Where-Object { $_.Name -notmatch 'sources|dev' }
    )
}
else {
    $AllVersionJars = @(
        Get-ChildItem -LiteralPath $RootFull -Recurse -File -Filter "*-$Version.jar" |
            Where-Object {
                $_.FullName -match '[\\/]build[\\/]libs[\\/]' -and
                $_.Name -notmatch 'sources|dev'
            }
    )
}
$ExtraJars = @($AllVersionJars | Where-Object { -not $ExpectedPaths.Contains($_.FullName) })
if ($ExtraJars.Count -gt 0) {
    throw "发现清单之外的产物:`n$($ExtraJars.FullName -join "`n")"
}

$Failures = [System.Collections.Generic.List[string]]::new()

foreach ($Artifact in $Artifacts) {
    $JarPath = Get-ArtifactPath -Artifact $Artifact
    $Relative = if ($ArtifactDirectoryFull) { Split-Path -Leaf $JarPath } else { [System.IO.Path]::GetRelativePath($RootFull, $JarPath).Replace('\', '/') }
    $Zip = $null
    try {
        if (-not (Test-Path -LiteralPath $JarPath -PathType Leaf)) {
            throw '产物不存在'
        }

        $Zip = [System.IO.Compression.ZipFile]::OpenRead($JarPath)
        $Names = [System.Collections.Generic.HashSet[string]]::new([System.StringComparer]::Ordinal)
        foreach ($Entry in $Zip.Entries) { [void]$Names.Add($Entry.FullName) }

        Assert-ZipEntry -Names $Names -Name ([string]$Artifact.descriptor)
        Assert-ZipEntry -Names $Names -Name ([string]$Artifact.entryClass)
        Assert-ZipEntry -Names $Names -Name 'notkillable.png'

        $EntryStream = $Zip.GetEntry([string]$Artifact.entryClass).Open()
        try {
            $ClassHeader = [byte[]]::new(8)
            $BytesRead = $EntryStream.Read($ClassHeader, 0, $ClassHeader.Length)
        }
        finally {
            $EntryStream.Dispose()
        }
        if ($BytesRead -ne 8 -or $ClassHeader[0] -ne 0xCA -or $ClassHeader[1] -ne 0xFE -or
                $ClassHeader[2] -ne 0xBA -or $ClassHeader[3] -ne 0xBE) {
            throw '入口类不是有效 class 文件'
        }
        $ActualClassMajor = [int]$ClassHeader[7]
        $ExpectedClassMajor = Get-ExpectedClassMajor -Series ([string]$Artifact.series)
        if ($ActualClassMajor -ne $ExpectedClassMajor) {
            throw "入口类 major version 应为 $ExpectedClassMajor，实际为 $ActualClassMajor"
        }
        $RequiredClasses = if ([string]$Artifact.descriptor -eq 'mcmod.info') {
            @(
                'top/meali/notkillable/KillCommandOverride.class',
                'top/meali/notkillable/NotKillableCommand.class',
                'top/meali/notkillable/SelfKillableCommand.class',
                'top/meali/notkillable/SelfKillContext.class'
            )
        }
        else {
            $CommonClasses
        }
        foreach ($ClassEntry in $RequiredClasses) {
            Assert-ZipEntry -Names $Names -Name $ClassEntry
        }

        $DescriptorText = Read-ZipText -Zip $Zip -Name ([string]$Artifact.descriptor)
        if ($DescriptorText -match '\$\{') {
            throw "元数据仍包含未展开占位符: $($Artifact.descriptor)"
        }
        if ($DescriptorText -notmatch 'notkillable\.png') {
            throw "元数据未引用模组图标: $($Artifact.descriptor)"
        }

        switch ([string]$Artifact.loader) {
            'fabric' {
                $Metadata = $DescriptorText | ConvertFrom-Json
                if ([string]$Metadata.id -ne 'notkillable') { throw 'Fabric mod id 不是 notkillable' }
                if ([string]$Metadata.version -ne $Version) { throw "Fabric 版本不是 $Version" }
                if ([string]$Metadata.icon -ne 'notkillable.png') { throw 'Fabric 图标字段不是 notkillable.png' }
                if (@($Metadata.mixins) -notcontains 'notkillable.mixins.json') { throw 'Fabric 未声明 notkillable.mixins.json' }
                if ([string]$Metadata.depends.minecraft -ne [string]$Artifact.minecraftRange) {
                    throw "Fabric Minecraft 范围应为 $($Artifact.minecraftRange)，实际为 $($Metadata.depends.minecraft)"
                }
                if ([string]$Metadata.depends.fabricloader -ne [string]$Artifact.fabricLoaderRange) {
                    throw "Fabric Loader 范围应为 $($Artifact.fabricLoaderRange)，实际为 $($Metadata.depends.fabricloader)"
                }
                if (@($Metadata.entrypoints.main) -notcontains 'top.meali.notkillable.NotKillableFabric') {
                    throw 'Fabric 入口类不正确'
                }
                Assert-ZipEntry -Names $Names -Name 'notkillable.mixins.json'
                Assert-ZipEntry -Names $Names -Name 'top/meali/notkillable/mixin/CommandsMixin.class'
                Assert-ZipEntry -Names $Names -Name 'top/meali/notkillable/mixin/EntityKillMixin.class'
                $MixinMetadata = (Read-ZipText -Zip $Zip -Name 'notkillable.mixins.json') | ConvertFrom-Json
                if ([string]$MixinMetadata.package -ne 'top.meali.notkillable.mixin') {
                    throw 'Mixin package 配置不正确'
                }
                if (@($MixinMetadata.mixins) -notcontains 'CommandsMixin') {
                    throw 'Mixin 配置缺少 CommandsMixin'
                }
                if (@($MixinMetadata.mixins) -notcontains 'EntityKillMixin') {
                    throw 'Mixin 配置缺少 EntityKillMixin'
                }
                if ([bool]$Artifact.requiresRefmap) {
                    $Refmap = [string]$MixinMetadata.refmap
                    if ([string]::IsNullOrWhiteSpace($Refmap) -or -not $Names.Contains($Refmap)) {
                        throw 'Fabric 产物缺少或未引用 Mixin refmap'
                    }
                }
            }
            'forge' {
                if ([string]$Artifact.descriptor -eq 'mcmod.info') {
                    $Metadata = @($DescriptorText | ConvertFrom-Json)[0]
                    if ([string]$Metadata.modid -ne 'notkillable') { throw 'Forge modid 不是 notkillable' }
                    if ([string]$Metadata.version -ne $Version) { throw "Forge 版本不是 $Version" }
                    if ([string]$Metadata.logoFile -ne 'notkillable.png') { throw 'Forge logoFile 不是 notkillable.png' }
                    if ([string]$Metadata.mcversion -ne [string]$Artifact.minecraftRange) {
                        throw "Forge Minecraft 版本应为 $($Artifact.minecraftRange)"
                    }
                }
                else {
                    if ($DescriptorText -notmatch 'modId\s*=\s*"notkillable"') { throw 'Forge modId 不是 notkillable' }
                    if ($DescriptorText -notmatch 'logoFile\s*=\s*"notkillable\.png"') { throw 'Forge logoFile 不是 notkillable.png' }
                    $DeclaredVersion = [regex]::Match($DescriptorText, '(?m)^\s*version\s*=\s*"([^"]+)"')
                    if (-not $DeclaredVersion.Success -or $DeclaredVersion.Groups[1].Value -ne $Version) {
                        throw "Forge 版本不是 $Version"
                    }
                    $MinecraftRange = Get-MinecraftTomlRange -Text $DescriptorText
                    if ($MinecraftRange -ne [string]$Artifact.minecraftRange) {
                        throw "Forge Minecraft 范围应为 $($Artifact.minecraftRange)，实际为 $MinecraftRange"
                    }
                }
            }
            'neoforge' {
                if ($DescriptorText -notmatch 'modId\s*=\s*"notkillable"') { throw 'NeoForge modId 不是 notkillable' }
                $DeclaredVersion = [regex]::Match($DescriptorText, '(?m)^\s*version\s*=\s*"([^"]+)"')
                if (-not $DeclaredVersion.Success -or $DeclaredVersion.Groups[1].Value -ne $Version) {
                    throw "NeoForge 版本不是 $Version"
                }
                if ([string]$Artifact.series -eq '26.x') {
                    if ($DescriptorText -notmatch 'iconFile\s*=\s*"notkillable\.png"') { throw 'NeoForge iconFile 不是 notkillable.png' }
                } else {
                    if ($DescriptorText -notmatch 'logoFile\s*=\s*"notkillable\.png"') { throw 'NeoForge logoFile 不是 notkillable.png' }
                }
                $NeoForgeRange = Get-NeoForgeTomlRange -Text $DescriptorText
                if ($NeoForgeRange -ne [string]$Artifact.neoforgeRange) {
                    throw "NeoForge 版本范围应为 $($Artifact.neoforgeRange)，实际为 $NeoForgeRange"
                }
                $MinecraftRange = Get-MinecraftTomlRange -Text $DescriptorText
                if ($MinecraftRange -ne [string]$Artifact.minecraftRange) {
                    throw "NeoForge Minecraft 范围应为 $($Artifact.minecraftRange)，实际为 $MinecraftRange"
                }
            }
            default { throw "未知加载器: $($Artifact.loader)" }
        }

        Write-Host "[OK] $Relative" -ForegroundColor Green
    }
    catch {
        $Failures.Add("$Relative : $($_.Exception.Message)")
        Write-Host "[FAIL] $Relative : $($_.Exception.Message)" -ForegroundColor Red
    }
    finally {
        if ($Zip) { $Zip.Dispose() }
    }
}

if ($Failures.Count -gt 0) {
    throw "产物校验失败:`n$($Failures -join "`n")"
}

Write-Host "`n共校验 $($Artifacts.Count) 个 $Version 产物，全部通过。" -ForegroundColor Green
