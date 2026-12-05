$ErrorActionPreference = 'Stop'
$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Add-Type -AssemblyName System.IO.Compression.FileSystem

$Descriptors = @(
    'fabric.mod.json',
    'META-INF/mods.toml',
    'META-INF/neoforge.mods.toml',
    'mcmod.info'
)

$Jars = Get-ChildItem -LiteralPath $Root -Recurse -File -Filter '*.jar' |
    Where-Object {
        $_.FullName -match '[\\/]build[\\/]libs[\\/]' -and
        $_.Name -notmatch 'sources|dev'
    } | Sort-Object FullName

if (-not $Jars) { throw '没有找到 build/libs 产物，请先执行 .\build-all.ps1' }

$Failed = [System.Collections.Generic.List[string]]::new()

foreach ($Jar in $Jars) {
    $Relative = $Jar.FullName.Substring($Root.Length + 1)
    $Zip = $null
    try {
        $Zip = [System.IO.Compression.ZipFile]::OpenRead($Jar.FullName)
        $Names = $Zip.Entries | ForEach-Object FullName
        $Descriptor = $Descriptors | Where-Object { $Names -contains $_ } | Select-Object -First 1
        if (-not $Descriptor) {
            throw '缺少加载器元数据文件'
        }

        $Entry = $Zip.GetEntry($Descriptor)
        $Reader = [System.IO.StreamReader]::new($Entry.Open())
        try { $Text = $Reader.ReadToEnd() } finally { $Reader.Dispose() }
        if ($Text -match '\$\{') {
            throw "元数据仍包含未展开占位符: $Descriptor"
        }
        if (-not ($Names -contains 'notkillable.png')) {
            throw '缺少模组图标 notkillable.png'
        }
        if ($Text -notmatch 'notkillable\.png') {
            throw "元数据未引用模组图标: $Descriptor"
        }

        $SelfKillClasses = @(
            'top/meali/notkillable/KillCommandOverride.class',
            'top/meali/notkillable/SelfKillContext.class'
        )
        foreach ($ClassEntry in $SelfKillClasses) {
            if (-not ($Names -contains $ClassEntry)) {
                throw "缺少 selfkillable 支持类: $ClassEntry"
            }
        }

        if ($Descriptor -eq 'fabric.mod.json') {
            if (-not ($Names -contains 'notkillable.mixins.json')) {
                throw '缺少 notkillable.mixins.json'
            }
            if ($Relative -notmatch 'fabric-26\.3') {
                if (-not ($Names -contains 'notkillable-refmap.json') -and -not ($Names -contains 'notkillable.refmap.json')) {
                    throw 'Fabric 1.14.4-1.21.11 产物缺少 Mixin refmap'
                }
            }
        }

        Write-Host "[OK] $Relative ($Descriptor)" -ForegroundColor Green
    }
    catch {
        $Failed.Add("$Relative : $($_.Exception.Message)")
        Write-Host "[FAIL] $Relative : $($_.Exception.Message)" -ForegroundColor Red
    }
    finally {
        if ($Zip) { $Zip.Dispose() }
    }
}

if ($Failed.Count -gt 0) {
    throw "产物校验失败:`n$($Failed -join "`n")"
}
Write-Host "`n共校验 $($Jars.Count) 个产物，全部通过。" -ForegroundColor Green



