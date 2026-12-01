<#
  Llama a los GET de la API y guarda cada respuesta en resultados\<Nombre>\.
  Solo hace consultas: no modifica datos.

  Uso:  .\scripts\pruebas\capturar.ps1 antes
#>
param(
    [Parameter(Mandatory = $true)][string]$Nombre,
    [string]$BaseUrl = "http://localhost:8080",
    [string]$Fecha
)

$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"

# nombre del archivo = ruta
$endpoints = [ordered]@{
    "viaje-findall"               = "/viaje/findall"
    "viaje-findpage"              = "/viaje/findpage"
    "viaje-findpage-pagina1"      = "/viaje/findpage?page=1"
    "viaje-entre-fechas"          = "/viaje/getentrefecha/2000-01-01/2100-01-01?size=50"
    "viaje-en-fecha"              = "/viaje/getenfecha/{fecha}?size=50"
    "viaje-por-id"                = "/viaje/getporid/3"
    "viaje-por-id-inexistente"    = "/viaje/getporid/9999"
    "viaje-por-chofer"            = "/viaje/getpageporchofer/1"
    "viaje-por-cliente"           = "/viaje/getpageporidcliente/1"
    "viaje-por-empresa-1"         = "/viaje/getpageporidempresa/1"
    "viaje-por-empresa-2"         = "/viaje/getpageporidempresa/2"
    "viaje-rendidos-chofer1"      = "/viaje/getallrendicionporchofer/1/true"
    "viaje-sin-rendir-chofer1"    = "/viaje/getallrendicionporchofer/1/false"
    "viaje-sin-rendir-chofer2"    = "/viaje/getallrendicionporchofer/2/false"
    "chofer-getall"               = "/chofer/getall"
    "chofer-getpage"              = "/chofer/getpage"
    "chofer-por-id"               = "/chofer/getporid/1"
    "chofer-por-id-inexistente"   = "/chofer/getporid/9999"
    "cliente-por-id"              = "/cliente/getporid/1"
    "cliente-sin-empresa"         = "/cliente/getporid/3"
    "cliente-por-id-inexistente"  = "/cliente/getporid/9999"
    "cliente-por-empresa"         = "/cliente/getporempresa/1"
    "cliente-empresa-inexistente" = "/cliente/getporempresa/9999"
    "empresa-getall"              = "/empresa/getall"
    "empresa-por-id"              = "/empresa/getporid/1"
    "empresa-por-id-inexistente"  = "/empresa/getporid/9999"
    "vehiculo-getall"             = "/vehiculo/getall"
    "vehiculo-por-id"             = "/vehiculo/getporid/2"
    "vehiculo-por-id-inexistente" = "/vehiculo/getporid/9999"
    "vehiculo-por-patente"        = "/vehiculo/getporpatente/GHI789"
    "vehiculo-por-tipo"           = "/vehiculo/getportipo?tipo=1"
    "rendicion-getall"            = "/rendicionxchofer/getall"
    "rendicion-findpage"          = "/rendicionxchofer/findpage"
    "rendicion-por-id"            = "/rendicionxchofer/getporid/1"
    "rendicion-por-id-inexistente" = "/rendicionxchofer/getporid/9999"
    "rendicion-por-chofer"        = "/rendicionxchofer/getpagexchofer/1"
}

function Invoke-Consulta([string]$url) {
    try {
        $r = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 30
        $texto = [System.Text.Encoding]::UTF8.GetString($r.RawContentStream.ToArray())
        return @{ Estado = [int]$r.StatusCode; Cuerpo = $texto }
    }
    catch {
        $respuesta = $_.Exception.Response
        if ($null -eq $respuesta) {
            return @{ Estado = 0; Cuerpo = $_.Exception.Message }
        }
        $texto = ""
        if ($_.ErrorDetails -and $_.ErrorDetails.Message) {
            $texto = $_.ErrorDetails.Message
        }
        elseif ($respuesta.PSObject.Methods.Name -contains "GetResponseStream") {
            $flujo = $respuesta.GetResponseStream()
            if ($flujo.CanSeek) { $flujo.Position = 0 }
            $texto = (New-Object System.IO.StreamReader($flujo)).ReadToEnd()
        }
        return @{ Estado = [int]$respuesta.StatusCode; Cuerpo = $texto }
    }
}

# Convierte el JSON en lineas "ruta = valor", con las propiedades ordenadas.
# Asi un cambio en el orden de las propiedades no cuenta como diferencia.
function Add-Lineas($valor, [string]$ruta, $lineas) {
    $etiqueta = $ruta
    if ($etiqueta -eq "") { $etiqueta = "(respuesta)" }

    if ($null -eq $valor) {
        $lineas.Add("$etiqueta = null")
    }
    elseif ($valor -is [string]) {
        $texto = ($valor -replace '^@@', '') -replace "`r", '\r' -replace "`n", '\n'
        $lineas.Add("$etiqueta = `"$texto`"")
    }
    elseif ($valor -is [bool]) {
        $lineas.Add("$etiqueta = " + $valor.ToString().ToLower())
    }
    elseif ($valor -is [System.Array]) {
        if ($valor.Count -eq 0) { $lineas.Add("$etiqueta = []") }
        for ($i = 0; $i -lt $valor.Count; $i++) {
            Add-Lineas $valor[$i] "$ruta[$i]" $lineas
        }
    }
    elseif ($valor.GetType().Name -eq "PSCustomObject") {
        $nombres = [string[]]@($valor.PSObject.Properties | ForEach-Object { $_.Name })
        if ($nombres.Count -eq 0) { $lineas.Add("$etiqueta = {}"); return }
        [System.Array]::Sort($nombres, [System.StringComparer]::Ordinal)
        foreach ($n in $nombres) {
            $hija = $n
            if ($ruta -ne "") { $hija = "$ruta.$n" }
            Add-Lineas $valor.PSObject.Properties[$n].Value $hija $lineas
        }
    }
    else {
        $lineas.Add("$etiqueta = " + [System.Convert]::ToString($valor, [System.Globalization.CultureInfo]::InvariantCulture))
    }
}

$raiz = Join-Path $PSScriptRoot "resultados"
$destino = Join-Path $raiz $Nombre

# Antes de escribir nada, comprobar que la API responde
$prueba = Invoke-Consulta "$BaseUrl/empresa/getall"
if ($prueba.Estado -eq 0) {
    Write-Host "No se pudo conectar con $BaseUrl. Esta levantada la aplicacion?" -ForegroundColor Red
    Write-Host $prueba.Cuerpo
    exit 1
}

New-Item -ItemType Directory -Force -Path $destino | Out-Null
Get-ChildItem -Path $destino -Filter *.txt | Remove-Item

# La fecha se guarda la primera vez, para consultar la misma en todas las corridas
$archivoFecha = Join-Path $raiz "fecha.txt"
if (-not $Fecha) {
    if (Test-Path $archivoFecha) { $Fecha = (Get-Content $archivoFecha -TotalCount 1).Trim() }
    else { $Fecha = Get-Date -Format "yyyy-MM-dd" }
}
Set-Content -Path $archivoFecha -Value $Fecha
Write-Host "Fecha usada en viaje-en-fecha: $Fecha"

$utf8 = New-Object System.Text.UTF8Encoding($false)
$resumen = @{}

foreach ($clave in $endpoints.Keys) {
    $ruta = $endpoints[$clave].Replace("{fecha}", $Fecha)
    $res = Invoke-Consulta "$BaseUrl$ruta"

    $lineas = New-Object System.Collections.Generic.List[string]
    $lineas.Add("HTTP $($res.Estado)")

    if ([string]::IsNullOrWhiteSpace($res.Cuerpo)) {
        $lineas.Add("(sin cuerpo)")
    }
    else {
        try {
            # Marcar las fechas para que PowerShell no les cambie el formato
            $protegido = $res.Cuerpo -replace '"(\d{4}-\d{2}-\d{2}T)', '"@@$1'
            $json = ('{"r":' + $protegido + '}') | ConvertFrom-Json
            Add-Lineas $json.r "" $lineas
        }
        catch {
            $lineas.Add($res.Cuerpo)
        }
    }

    # La hora de los errores cambia en cada corrida
    if ($res.Estado -ge 400) {
        $filtradas = [string[]]@($lineas | Where-Object { $_ -notlike "timestamp = *" })
        $lineas = New-Object System.Collections.Generic.List[string]
        $lineas.AddRange($filtradas)
    }

    [System.IO.File]::WriteAllLines((Join-Path $destino "$clave.txt"), $lineas, $utf8)
    $resumen[$res.Estado] = 1 + $resumen[$res.Estado]
    Write-Host ("{0,3}  {1}" -f $res.Estado, $ruta)
}

Write-Host ""
Write-Host "Guardado en $destino"
foreach ($estado in ($resumen.Keys | Sort-Object)) {
    Write-Host "  HTTP $estado : $($resumen[$estado])"
}
