param(
    [string]$GradleUserHome = (Join-Path $env:TEMP 'notkillable-gradle-home'),
    [string]$Java8Home = $env:JAVA8_HOME,
    [string]$Java21Home = $env:JAVA21_HOME,
    [string]$Java25Home = $env:JAVA25_HOME
)

$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$CommonArgs = @('--no-daemon', '--no-configuration-cache', '--max-workers=2')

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
    param([int]$Major, [string]$Override)
    $Candidates = [System.Collections.Generic.List[string]]::new()
    if ($Override) { $Candidates.Add($Override) }
    foreach ($Name in @("JAVA${Major}_HOME", 'JAVA_HOME')) {
        $Value = [Environment]::GetEnvironmentVariable($Name)
        if ($Value) { $Candidates.Add($Value) }
    }

    $SearchRoots = @(
        (Join-Path $env:ProgramFiles 'Java'),
        (Join-Path $env:ProgramFiles 'Eclipse Adoptium'),
        (Join-Path $env:LOCALAPPDATA 'Programs\Eclipse Adoptium')
    ) | Where-Object { $_ -and (Test-Path -LiteralPath $_) }

    foreach ($SearchRoot in $SearchRoots) {
        Get-ChildItem -LiteralPath $SearchRoot -Directory -ErrorAction SilentlyContinue |
            ForEach-Object { $Candidates.Add($_.FullName) }
    }

    foreach ($Candidate in $Candidates | Select-Object -Unique) {
        if ((Get-JdkMajor -Path $Candidate) -eq $Major) { return (Resolve-Path -LiteralPath $Candidate).Path }
    }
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
        21 { $script:ResolvedJdk21 }
        25 { $script:ResolvedJdk25 }
        default { throw "未配置 JDK $JavaMajor" }
    }

    $OldJavaHome = $env:JAVA_HOME
    $OldPath = $env:Path
    $OldGradleHome = $env:GRADLE_USER_HOME
    Push-Location -LiteralPath $Directory
    try {
        $env:JAVA_HOME = $JavaHome
        $env:Path = "$JavaHome\bin;$OldPath"
        $env:GRADLE_USER_HOME = $GradleUserHome
        Write-Host "`n==> $Directory [$($Tasks -join ', ')] (JDK $JavaMajor)" -ForegroundColor Cyan
        & .\gradlew.bat @Tasks @CommonArgs
        if ($LASTEXITCODE -ne 0) { throw "构建失败: $Directory, exit=$LASTEXITCODE" }
    }
    finally {
        Pop-Location
        $env:JAVA_HOME = $OldJavaHome
        $env:Path = $OldPath
        $env:GRADLE_USER_HOME = $OldGradleHome
    }
}

$script:ResolvedJdk8 = Find-Jdk -Major 8 -Override $Java8Home
$script:ResolvedJdk21 = Find-Jdk -Major 21 -Override $Java21Home
$script:ResolvedJdk25 = Find-Jdk -Major 25 -Override $Java25Home

Write-Host "JDK 8 : $script:ResolvedJdk8"
Write-Host "JDK 21: $script:ResolvedJdk21"
Write-Host "JDK 25: $script:ResolvedJdk25"
Write-Host "Gradle cache: $GradleUserHome"

Invoke-SubBuild -Directory $Root -JavaMajor 21 -Tasks @(
    ':fabric:1.14.4:build',
    ':fabric:1.16.5:build',
    ':fabric:1.18.2:build',
    ':fabric:1.20.1:build',
    ':fabric:1.21.1:build'
)
Invoke-SubBuild -Directory (Join-Path $Root 'fabric-loom-1.21.11') -JavaMajor 21 -Tasks @(':1.21.11:build')
Invoke-SubBuild -Directory (Join-Path $Root 'fabric-loom') -JavaMajor 25 -Tasks @(':26.3:build')
Invoke-SubBuild -Directory (Join-Path $Root 'forge-legacy-modern') -JavaMajor 8 -Tasks @(':1.14.4:build', ':1.16.5:build')
Invoke-SubBuild -Directory (Join-Path $Root 'forge-modern') -JavaMajor 21 -Tasks @(':1.18.2:build', ':1.20.1:build', ':1.21.1:build')
Invoke-SubBuild -Directory (Join-Path $Root 'legacy/forge-1.12.2') -JavaMajor 8 -Tasks @('build')
Invoke-SubBuild -Directory (Join-Path $Root 'legacy/forge-1.7.10') -JavaMajor 8 -Tasks @('build')
Invoke-SubBuild -Directory (Join-Path $Root 'neoforge-modern') -JavaMajor 21 -Tasks @(':1.21.1:build', ':1.21.11:build')
Invoke-SubBuild -Directory (Join-Path $Root 'neoforge-modern') -JavaMajor 25 -Tasks @(':26.3:build')

& (Join-Path $Root 'scripts/validate-artifacts.ps1')

Write-Host "`n构建完成，产物：" -ForegroundColor Green
Get-ChildItem -LiteralPath $Root -Recurse -File -Filter '*.jar' |
    Where-Object { $_.FullName -match '[\\/]build[\\/]libs[\\/]' -and $_.Name -notmatch 'sources|dev' } |
    ForEach-Object { $_.FullName.Substring($Root.Length + 1) }

