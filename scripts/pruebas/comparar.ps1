<#
  Compara dos capturas hechas con capturar.ps1.

  Uso:  .\scripts\pruebas\comparar.ps1 antes despues
#>
param(
    [Parameter(Mandatory = $true)][string]$Antes,
    [Parameter(Mandatory = $true)][string]$Despues
)

$ErrorActionPreference = "Stop"
$raiz = Join-Path $PSScriptRoot "resultados"
$dirA = Join-Path $raiz $Antes
$dirD = Join-Path $raiz $Despues

foreach ($d in @($dirA, $dirD)) {
    if (-not (Test-Path $d)) {
        Write-Host "No existe la captura: $d" -ForegroundColor Red
        exit 2
    }
}

$nombres = @(Get-ChildItem $dirA, $dirD -Filter *.txt | ForEach-Object { $_.Name } | Sort-Object -Unique)
if ($nombres.Count -eq 0) {
    Write-Host "Las capturas estan vacias." -ForegroundColor Red
    exit 2
}

$informe = New-Object System.Collections.Generic.List[string]
$iguales = 0
$distintos = 0

# Quita las posiciones de las listas para detectar cambios que son solo de orden
function Get-SinPosiciones($lineas) {
    return (@($lineas | ForEach-Object { $_ -replace '\[\d+\]', '[]' } | Sort-Object -CaseSensitive) -join "`n")
}

foreach ($nombre in $nombres) {
    $a = Join-Path $dirA $nombre
    $d = Join-Path $dirD $nombre
    $caso = $nombre -replace '\.txt$', ''

    if (-not (Test-Path $a) -or -not (Test-Path $d)) {
        $distintos++
        $informe.Add("=== $caso : falta en una de las capturas")
        Write-Host "FALTA     $caso" -ForegroundColor Yellow
        continue
    }

    $lineasA = @(Get-Content $a -Encoding UTF8)
    $lineasD = @(Get-Content $d -Encoding UTF8)

    if (($lineasA -join "`n") -ceq ($lineasD -join "`n")) {
        $iguales++
        continue
    }

    $distintos++
    $nota = ""
    if ((Get-SinPosiciones $lineasA) -ceq (Get-SinPosiciones $lineasD)) {
        $nota = " (posiblemente solo cambio el orden)"
    }
    Write-Host "DISTINTO  $caso$nota" -ForegroundColor Yellow
    $informe.Add("=== $caso$nota")
    $informe.Add("    antes:   $($lineasA[0])")
    $informe.Add("    despues: $($lineasD[0])")

    foreach ($c in @(Compare-Object $lineasA $lineasD -CaseSensitive)) {
        $signo = "+"
        if ($c.SideIndicator -eq "<=") { $signo = "-" }
        $informe.Add("  $signo $($c.InputObject)")
    }
    $informe.Add("")
}

Write-Host ""
Write-Host "Iguales: $iguales   Distintos: $distintos"

$archivo = Join-Path $raiz "diferencias.txt"
if ($distintos -gt 0) {
    [System.IO.File]::WriteAllLines($archivo, $informe, (New-Object System.Text.UTF8Encoding($false)))
    Write-Host "Detalle en $archivo  (- estaba antes, + aparece despues)"
    exit 1
}
if (Test-Path $archivo) { Remove-Item $archivo }
Write-Host "Sin diferencias." -ForegroundColor Green
exit 0
