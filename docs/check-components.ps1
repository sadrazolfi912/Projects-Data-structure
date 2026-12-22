# Run from a clone with the original Alireza-DS package available alongside it.
param([string]$Source = (Join-Path $PSScriptRoot '../../Alireza-DS/Source'))
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$out = Join-Path $root ('target/audit-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $out | Out-Null
Write-Output "Isolated outputs in $out"
$pom = Get-Content -Raw (Join-Path $root 'Maze/pom.xml')
foreach ($name in 'H-Tree', 'Gas-Station') {
    $project = Join-Path $out $name
    New-Item -ItemType Directory -Path $project | Out-Null
    Copy-Item -LiteralPath (Join-Path $Source "$name/src") -Destination $project -Recurse
    # Carry over JDK, compiler, JUnit and Surefire only. No project imports Maze code.
    $testPom = $pom -replace '<artifactId>maze</artifactId>', "<artifactId>$name</artifactId>" -replace '(?m)^.*org.openjfx.*$', ''
    Set-Content -LiteralPath "$project/pom.xml" -Value $testPom -Encoding utf8
    mvn -B -f "$project/pom.xml" test
    if ($LASTEXITCODE -ne 0) { throw "$name tests failed" }
}
git -C $root archive --format=zip -o "$out/sadra.zip" fb18b4a558a3c14be3048e60078a94078055621f Gas-Station
if ($LASTEXITCODE -ne 0) { throw 'Fetch origin/feature/sadra-tasks first.' }
Expand-Archive -LiteralPath "$out/sadra.zip" -DestinationPath "$out/sadra"
mvn -B -f "$out/sadra/Gas-Station/pom.xml" test
if ($LASTEXITCODE -ne 0) { throw 'Pump tests failed' }
