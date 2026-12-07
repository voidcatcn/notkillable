#Requires -Version 7.0
param(
    [string]$Root = (Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)),
    [string]$OutputDirectory = '',
    [string]$InputDirectory = ''
)

$ErrorActionPreference = 'Stop'
$RootFull = [System.IO.Path]::GetFullPath($Root).TrimEnd([System.IO.Path]::DirectorySeparatorChar)
if (-not $OutputDirectory) {
    $OutputDirectory = Join-Path $RootFull 'dist'
}
$OutputFull = [System.IO.Path]::GetFullPath($OutputDirectory)
$InputFull = if ($InputDirectory) { [System.IO.Path]::GetFullPath($InputDirectory) } else { $null }
$RootPrefix = $RootFull + [System.IO.Path]::DirectorySeparatorChar
if (-not $OutputFull.StartsWith($RootPrefix, [System.StringComparison]::OrdinalIgnoreCase)) {
    throw "输出目录必须位于仓库内: $OutputFull"
}

$Manifest = Get-Content -LiteralPath (Join-Path $RootFull 'scripts/artifacts.json') -Raw | ConvertFrom-Json
$Version = [string]$Manifest.version
$Artifacts = @($Manifest.artifacts)
if ($Artifacts.Count -ne 23) {
    throw "产物清单应包含 23 项，实际为 $($Artifacts.Count) 项。"
}

if (-not (Test-Path -LiteralPath $OutputFull)) {
    New-Item -ItemType Directory -Path $OutputFull | Out-Null
}

$ExpectedNames = [System.Collections.Generic.HashSet[string]]::new([System.StringComparer]::OrdinalIgnoreCase)
foreach ($Artifact in $Artifacts) {
    [void]$ExpectedNames.Add((Split-Path -Leaf ([string]$Artifact.path)))
}
$UnexpectedFiles = @(
    Get-ChildItem -LiteralPath $OutputFull -File |
        Where-Object { $_.Name -ne 'SHA256SUMS.txt' -and -not $ExpectedNames.Contains($_.Name) }
)
if ($UnexpectedFiles.Count -gt 0) {
    throw "输出目录包含清单之外的文件，请清理后重试:`n$($UnexpectedFiles.FullName -join "`n")"
}

$Names = [System.Collections.Generic.HashSet[string]]::new([System.StringComparer]::OrdinalIgnoreCase)
foreach ($Artifact in $Artifacts) {
    $FileName = Split-Path -Leaf ([string]$Artifact.path)
    if ($InputFull) {
        $Source = Join-Path $InputFull $FileName
    }
    else {
        $Relative = ([string]$Artifact.path).Replace('/', [System.IO.Path]::DirectorySeparatorChar)
        $Source = [System.IO.Path]::GetFullPath((Join-Path $RootFull $Relative))
        if (-not $Source.StartsWith($RootPrefix, [System.StringComparison]::OrdinalIgnoreCase)) {
            throw "产物路径超出仓库目录: $Source"
        }
    }
    if (-not (Test-Path -LiteralPath $Source -PathType Leaf)) {
        throw "缺少产物: $($Artifact.path)"
    }

    if (-not $Names.Add($FileName)) {
        throw "产物文件名重复: $FileName"
    }
    $Destination = Join-Path $OutputFull $FileName
    if (-not [string]::Equals($Source, $Destination, [System.StringComparison]::OrdinalIgnoreCase)) {
        Copy-Item -LiteralPath $Source -Destination $Destination -Force
    }
}

$HashLines = Get-ChildItem -LiteralPath $OutputFull -File -Filter '*.jar' |
    Sort-Object Name |
    ForEach-Object {
        $Hash = (Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant()
        "$Hash  $($_.Name)"
    }

if ($HashLines.Count -ne $Artifacts.Count) {
    throw "dist 中应有 $($Artifacts.Count) 个 jar，实际为 $($HashLines.Count) 个。"
}

$SumsPath = Join-Path $OutputFull 'SHA256SUMS.txt'
[System.IO.File]::WriteAllText($SumsPath, (($HashLines -join "`n") + "`n"), [System.Text.UTF8Encoding]::new($false))

Write-Host "已收集 $($Artifacts.Count) 个 $Version 产物到 $OutputFull" -ForegroundColor Green
Get-ChildItem -LiteralPath $OutputFull -File | Sort-Object Name | Select-Object Name, Length
