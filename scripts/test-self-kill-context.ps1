#Requires -Version 7.0
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$output = Join-Path ([System.IO.Path]::GetTempPath()) ("notkillable-selfkill-" + [Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $output | Out-Null

$javac = Join-Path $env:JAVA_HOME 'bin/javac'
$java = Join-Path $env:JAVA_HOME 'bin/java'
$context = Join-Path $root 'shared/common/src/main/java/top/meali/notkillable/SelfKillContext.java'
$test = Join-Path $PSScriptRoot 'fixtures/SelfKillContextTest.java'

& $javac -d $output $context $test
if ($LASTEXITCODE -ne 0) { throw 'SelfKillContext test compilation failed' }

& $java -cp $output top.meali.notkillable.SelfKillContextTest
if ($LASTEXITCODE -ne 0) { throw 'SelfKillContext test failed' }