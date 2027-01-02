param(
  [string]$Repository = (Join-Path $HOME '.m2/repository'),
  [ValidateSet('Maze','Gas-Station','H-Tree')][string[]]$Project = @('Maze','Gas-Station','H-Tree'),
  [ValidateSet('1','1.25','1.5')][string[]]$Scale = @('1','1.25','1.5')
)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$cache = (Resolve-Path -LiteralPath $Repository).Path
foreach ($name in $Project) {
  Push-Location (Join-Path $root $name)
  try {
    $maze = $name -eq 'Maze'
    $jar = Get-Item -Path 'target/*-SNAPSHOT.jar'
    $modules = @('base','graphics','controls')
    $add = 'javafx.controls'
    $source = 'scripts/VisualCheck.java'
    $driver = @('application.VisualCheck')
    $libraries = @($jar.FullName)
    if ($maze) {
      $modules += 'fxml'
      $add += ',javafx.fxml'
      $source = 'scripts/SceneCheck.java'
      $driver = @('SceneCheck','ir.maze.MazeApplication')
      foreach ($lib in 'annotations','core','databind') {
        $version = if ($lib -eq 'annotations') { '2.23' } else { '2.23.1' }
        $libraries += (Get-Item "$cache/com/fasterxml/jackson/core/jackson-$lib/$version/jackson-$lib-$version.jar").FullName
      }
    }
    $fx = foreach ($part in $modules) {
      (Get-Item "$cache/org/openjfx/javafx-$part/21.0.13/javafx-$part-21.0.13-win.jar").FullName
    }
    $moduleArgs = @('--module-path',($fx -join ';'),'--add-modules',$add)
    $probe = (New-Item -ItemType Directory -Force 'target/probe').FullName
    & javac -encoding UTF-8 @moduleArgs -cp ($libraries -join ';') -d $probe $source
    if ($LASTEXITCODE) { throw "Cannot compile $name desktop test" }
    foreach ($dpi in $Scale) {
      $path = (New-Item -ItemType Directory -Path ("target/check-$dpi-" + [guid]::NewGuid())).FullName
      foreach ($sub in 'performance','evidence','screenshots','exported-svg','exported-png') {
        New-Item -ItemType Directory -Path (Join-Path $path $sub) | Out-Null
      }
      [string[]]$options = if ($maze) { "$path/screenshots" } else { $path, $dpi }
      & java '-Xmx512m' "-Dglass.win.uiScale=$dpi" @moduleArgs -cp (($libraries + $probe) -join ';') @driver @options
      if ($LASTEXITCODE) { throw "$name failed at $dpi" }
    }
  } finally { Pop-Location }
}
