#Requires -Version 7.0
param(
    [Parameter(Mandatory)]
    [string]$Project,

    [Parameter(Mandatory)]
    [string]$Version,

    [Parameter(Mandatory)]
    [string]$ArtifactDirectory,

    [switch]$DryRun
)

$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$ApiBase = 'https://api.modrinth.com/v2'
$RepositoryUrl = 'https://github.com/voidcatcn/notkillable'
$UserAgent = 'notkillable-ci/1.0 (https://github.com/voidcatcn/notkillable)'
$Token = $env:MODRINTH_TOKEN

$Manifest = Get-Content -LiteralPath (Join-Path $Root 'scripts/artifacts.json') -Raw | ConvertFrom-Json
if ([string]$Manifest.version -ne $Version) {
    throw "Artifact manifest version $($Manifest.version) does not match $Version"
}

$ArtifactDirectoryFull = [System.IO.Path]::GetFullPath($ArtifactDirectory)
if (-not (Test-Path -LiteralPath $ArtifactDirectoryFull -PathType Container)) {
    throw "Artifact directory does not exist: $ArtifactDirectoryFull"
}

$Headers = @{
    'User-Agent' = $UserAgent
}
if ($Token) {
    $Headers['Authorization'] = $Token
}

function Get-MinecraftGameVersions {
    param([string]$Series)

    if ($Series.EndsWith('.x')) {
        $Prefix = $Series.Substring(0, $Series.Length - 2)
        $Pattern = '^' + [regex]::Escape($Prefix) + '(?:\.|$)'
    }
    else {
        $Pattern = '^' + [regex]::Escape($Series) + '$'
    }

    $Versions = @(
        $script:GameVersionTags |
            Where-Object {
                $_.version_type -eq 'release' -and [string]$_.version -match $Pattern
            } |
            Select-Object -ExpandProperty version
    )
    if ($Versions.Count -eq 0) {
        throw "No Modrinth release game versions matched series $Series"
    }
    return $Versions | Sort-Object
}

function Get-LoaderName {
    param([string]$Loader)
    switch ($Loader) {
        'fabric' { return 'Fabric' }
        'forge' { return 'Forge' }
        'neoforge' { return 'NeoForge' }
        default { throw "Unsupported loader: $Loader" }
    }
}

$script:GameVersionTags = Invoke-RestMethod -Uri "$ApiBase/tag/game_version" -Headers $Headers -Method Get
$GameVersionCache = @{}
$Plans = [System.Collections.Generic.List[object]]::new()

foreach ($Artifact in @($Manifest.artifacts)) {
    $Series = [string]$Artifact.series
    if (-not $GameVersionCache.ContainsKey($Series)) {
        $GameVersionCache[$Series] = @(Get-MinecraftGameVersions -Series $Series)
    }

    $FilePath = Join-Path $ArtifactDirectoryFull (Split-Path -Leaf ([string]$Artifact.path))
    if (-not (Test-Path -LiteralPath $FilePath -PathType Leaf)) {
        throw "Missing artifact file: $FilePath"
    }

    $LoaderName = Get-LoaderName -Loader ([string]$Artifact.loader)
    $VersionNumber = "$Version-$($Artifact.loader)-$Series"
    $Changelog = @"
NotKillable $Version for $LoaderName $Series.

See the GitHub release for checksums and full release notes:
$RepositoryUrl/releases/tag/v$Version
"@

    $Payload = [ordered]@{
        name = $Version
        version_number = $VersionNumber
        changelog = $Changelog
        dependencies = @()
        game_versions = @($GameVersionCache[$Series])
        version_type = 'release'
        loaders = @([string]$Artifact.loader)
        featured = $false
        status = 'listed'
        environment = 'server_only_client_optional'
        file_parts = @('file')
        primary_file = 'file'
    }

    $Plans.Add([pscustomobject]@{
        VersionNumber = $VersionNumber
        Loader = $LoaderName
        Series = $Series
        GameVersions = @($GameVersionCache[$Series])
        FilePath = $FilePath
        Payload = $Payload
    })
}

if ($Plans.Count -ne 23) {
    throw "Expected 23 Modrinth version plans, found $($Plans.Count)"
}

if ($DryRun) {
    foreach ($Plan in $Plans) {
        Write-Host ("[PLAN] {0,-28} loader={1,-8} game_versions={2,2} file={3}" -f `
                $Plan.VersionNumber, $Plan.Loader, $Plan.GameVersions.Count, (Split-Path -Leaf $Plan.FilePath))
    }
    Write-Host "`nDry run complete: $($Plans.Count) Modrinth versions planned." -ForegroundColor Green
    return
}

if (-not $Token) {
    throw 'MODRINTH_TOKEN is required unless -DryRun is used.'
}

$ProjectLookup = [uri]::EscapeDataString($Project)
$ProjectInfo = Invoke-RestMethod -Uri "$ApiBase/project/$ProjectLookup" -Headers $Headers -Method Get
$ProjectId = [string]$ProjectInfo.id
if (-not $ProjectId) {
    throw "Could not resolve Modrinth project: $Project"
}

$ExistingResponse = Invoke-WebRequest -UseBasicParsing -Uri "$ApiBase/project/$ProjectId/version" -Headers $Headers -Method Get
$ExistingVersions = $ExistingResponse.Content | ConvertFrom-Json
$ExistingNumbers = [System.Collections.Generic.HashSet[string]]::new([System.StringComparer]::Ordinal)
foreach ($Existing in @($ExistingVersions)) {
    [void]$ExistingNumbers.Add([string]$Existing.version_number)
}

$Uploaded = 0
$Skipped = 0
foreach ($Plan in $Plans) {
    if ($ExistingNumbers.Contains($Plan.VersionNumber)) {
        Write-Host "[SKIP] $($Plan.VersionNumber) already exists"
        $Skipped++
        continue
    }

    $Payload = [ordered]@{}
    foreach ($Key in $Plan.Payload.Keys) {
        $Payload[$Key] = $Plan.Payload[$Key]
    }
    $Payload['project_id'] = $ProjectId

    $Form = [ordered]@{
        data = ($Payload | ConvertTo-Json -Compress -Depth 20)
        file = Get-Item -LiteralPath $Plan.FilePath
    }

    Write-Host "[UPLOAD] $($Plan.VersionNumber) <- $(Split-Path -Leaf $Plan.FilePath)"
    $Response = Invoke-RestMethod -Uri "$ApiBase/version" -Headers $Headers -Method Post -Form $Form
    Write-Host "[OK] https://modrinth.com/mod/$($ProjectInfo.slug)/version/$($Response.id)" -ForegroundColor Green
    $Uploaded++
    Start-Sleep -Milliseconds 500
}

Write-Host "`nModrinth upload complete: uploaded=$Uploaded skipped=$Skipped" -ForegroundColor Green
