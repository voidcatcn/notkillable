#Requires -Version 7.0
param(
    [string]$GradleUserHome = (Join-Path $env:TEMP 'notkillable-gradle-home'),
    [string]$Java8Home = $env:JAVA8_HOME,
    [string]$Java16Home = $env:JAVA16_HOME,
    [string]$Java21Home = $env:JAVA21_HOME,
    [string]$Java25Home = $env:JAVA25_HOME,
    [ValidateSet('all', 'fabric-core', 'fabric-1.21', 'fabric-26', 'forge-legacy-modern', 'forge-modern', 'forge-legacy-1.7.10', 'forge-legacy-1.12.2', 'neoforge-1.21', 'neoforge-26')]
    [string]$Group = 'all'
)

$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$CommonArgs = @(
    '--no-daemon',
    '--console=plain',
    '--max-workers=2'
)

function Get-JdkMajor {
    param([string]$Path)
    $Java = Join-Path $Path 'bin/java.exe'
    if (-not (Test-Path -LiteralPath $Java)) { return $null }
    $Text = (& $Java -version 2>&1 | Out-String)
    if ($Text -match 'version "1\.8') { return 8 }
    if ($Text -match 'version "(?<major>\d+)') { return [int]$Matches.major }
    return $null
}

function Find-Jdk {
    param([int]$Major, [string]$Override, [switch]$Optional)
    $Candidates = [System.Collections.Generic.List[string]]::new()
    if ($Override) { $Candidates.Add($Override) }
    foreach ($Name in @("JAVA${Major}_HOME", 'JAVA_HOME')) {
        $Value = [Environment]::GetEnvironmentVariable($Name)
        if ($Value) { $Candidates.Add($Value) }
    }

    $SearchRoots = @(
        (Join-Path $env:ProgramFiles 'Java'),
        (Join-Path $env:ProgramFiles 'Eclipse Adoptium'),
        (Join-Path $env:LOCALAPPDATA 'Programs\Eclipse Adoptium'),
        (Join-Path $GradleUserHome 'jdks')
    ) | Where-Object { $_ -and (Test-Path -LiteralPath $_) }

    foreach ($SearchRoot in $SearchRoots) {
        Get-ChildItem -LiteralPath $SearchRoot -Directory -ErrorAction SilentlyContinue |
            ForEach-Object { $Candidates.Add($_.FullName) }
    }

    foreach ($Candidate in $Candidates | Select-Object -Unique) {
        if ((Get-JdkMajor -Path $Candidate) -eq $Major) { return (Resolve-Path -LiteralPath $Candidate).Path }
    }
    if ($Optional) { return $null }
    throw "未找到 JDK $Major。请设置 JAVA${Major}_HOME，或传入 -Java${Major}Home。"
}

function Invoke-SubBuild {
    param(
        [string]$Directory,
        [string[]]$Tasks,
        [int]$JavaMajor
    )

    $JavaHome = switch ($JavaMajor) {
        8 { $script:ResolvedJdk8 }
        16 { $script:ResolvedJdk16 }
        21 { $script:ResolvedJdk21 }
        25 { $script:ResolvedJdk25 }
        default { throw "未配置 JDK $JavaMajor" }
    }

    $GradleArgs = @($CommonArgs)
    $WrapperProperties = Join-Path $Directory 'gradle/wrapper/gradle-wrapper.properties'
    $WrapperText = Get-Content -LiteralPath $WrapperProperties -Raw
    $GradleVersionMatch = [regex]::Match($WrapperText, 'gradle-(\d+)\.')
    if ($GradleVersionMatch.Success -and [int]$GradleVersionMatch.Groups[1].Value -ge 6) {
        $GradleArgs += '--no-configuration-cache'
    }
    if ($script:ResolvedJdk16) {
        $GradleArgs += '-Porg.gradle.java.installations.fromEnv=JAVA16_HOME'
    }

    $OldJavaHome = $env:JAVA_HOME
    $OldJava16Home = $env:JAVA16_HOME
    $OldPath = $env:Path
    $OldGradleHome = $env:GRADLE_USER_HOME
    Push-Location -LiteralPath $Directory
    try {
        $env:JAVA_HOME = $JavaHome
        if ($script:ResolvedJdk16) { $env:JAVA16_HOME = $script:ResolvedJdk16 }
        $env:Path = "$JavaHome\bin;$OldPath"
        $env:GRADLE_USER_HOME = $GradleUserHome
        Write-Host "`n==> $Directory [$($Tasks -join ', ')] (JDK $JavaMajor)" -ForegroundColor Cyan
        & .\gradlew.bat @Tasks @GradleArgs
        if ($LASTEXITCODE -ne 0) { throw "构建失败: $Directory, exit=$LASTEXITCODE" }
    }
    finally {
        Pop-Location
        $env:JAVA_HOME = $OldJavaHome
        $env:JAVA16_HOME = $OldJava16Home
        $env:Path = $OldPath
        $env:GRADLE_USER_HOME = $OldGradleHome
    }
}

$RequiredMajors = if ($Group -eq 'all') {
    @(8, 21, 25)
}
elseif ($Group -in @('fabric-core', 'fabric-1.21', 'forge-modern', 'neoforge-1.21')) {
    @(21)
}
elseif ($Group -in @('fabric-26', 'neoforge-26')) {
    @(25)
}
else {
    @(8)
}

$script:ResolvedJdk8 = $null
$script:ResolvedJdk16 = $null
$script:ResolvedJdk21 = $null
$script:ResolvedJdk25 = $null

if ($RequiredMajors -contains 8) {
    $script:ResolvedJdk8 = Find-Jdk -Major 8 -Override $Java8Home
    Write-Host "JDK 8 : $script:ResolvedJdk8"
}
if ($Group -in @('all', 'fabric-core')) {
    $script:ResolvedJdk16 = Find-Jdk -Major 16 -Override $Java16Home -Optional
    Write-Host "JDK 16: $(if ($script:ResolvedJdk16) { $script:ResolvedJdk16 } else { '由 Gradle 自动下载' })"
}
if ($RequiredMajors -contains 21) {
    $script:ResolvedJdk21 = Find-Jdk -Major 21 -Override $Java21Home
    Write-Host "JDK 21: $script:ResolvedJdk21"
}
if ($RequiredMajors -contains 25) {
    $script:ResolvedJdk25 = Find-Jdk -Major 25 -Override $Java25Home
    Write-Host "JDK 25: $script:ResolvedJdk25"
}
Write-Host "构建组: $Group"
Write-Host "Gradle cache: $GradleUserHome"

$Builds = @(
    @{
        Group = 'fabric-core'
        Directory = $Root
        JavaMajor = 21
        Tasks = @(
            ':fabric:1.14.4:build',
            ':fabric:1.15.2:build',
            ':fabric:1.16.5:build',
            ':fabric:1.17.1:build',
            ':fabric:1.18.2:build',
            ':fabric:1.19.4:build',
            ':fabric:1.20.1:build',
            ':fabric:1.21.1:build'
        )
    },
    @{ Group = 'fabric-1.21'; Directory = (Join-Path $Root 'fabric-loom-1.21.11'); JavaMajor = 21; Tasks = @(':1.21.11:build') },
    @{ Group = 'fabric-26'; Directory = (Join-Path $Root 'fabric-loom'); JavaMajor = 25; Tasks = @(':26.3:build') },
    @{ Group = 'forge-legacy-modern'; Directory = (Join-Path $Root 'forge-legacy-modern'); JavaMajor = 8; Tasks = @(':1.14.4:build', ':1.15.2:build', ':1.16.5:build') },
    @{ Group = 'forge-modern'; Directory = (Join-Path $Root 'forge-modern'); JavaMajor = 21; Tasks = @(':1.17.1:build', ':1.18.2:build', ':1.19.4:build', ':1.20.1:build', ':1.21.1:build') },
    @{ Group = 'forge-legacy-1.7.10'; Directory = (Join-Path $Root 'legacy/forge-1.7.10'); JavaMajor = 8; Tasks = @('build') },
    @{ Group = 'forge-legacy-1.12.2'; Directory = (Join-Path $Root 'legacy/forge-1.12.2'); JavaMajor = 8; Tasks = @('build') },
    @{ Group = 'neoforge-1.21'; Directory = (Join-Path $Root 'neoforge-modern'); JavaMajor = 21; Tasks = @(':1.21.1:build', ':1.21.11:build') },
    @{ Group = 'neoforge-26'; Directory = (Join-Path $Root 'neoforge-modern'); JavaMajor = 25; Tasks = @(':26.3:build') }
)

$SelectedBuilds = @($Builds | Where-Object { $Group -eq 'all' -or $_.Group -eq $Group })
if ($SelectedBuilds.Count -eq 0) {
    throw "未知构建组: $Group"
}
foreach ($Build in $SelectedBuilds) {
    Invoke-SubBuild -Directory $Build.Directory -JavaMajor $Build.JavaMajor -Tasks $Build.Tasks
}

if ($Group -eq 'all') {
    & (Join-Path $Root 'scripts/validate-artifacts.ps1')
    & (Join-Path $Root 'scripts/collect-artifacts.ps1')
    Write-Host "`n构建完成，发布目录：$Root\dist" -ForegroundColor Green
}
else {
    Write-Host "`n构建组 $Group 完成。" -ForegroundColor Green
}