# Ejecuta consultas_validacion.sql contra la base minimusic de YugabyteDB y guarda la salida.
# Uso: .\consultar-bd.ps1 -Credenciales "C:\ruta\credentials.txt"
param(
    [string]$DbHost = 'us-east-1.b7f4a9d1-8159-4acf-8554-941414fcaa41.aws.yugabyte.cloud',
    [string]$Usuario = 'admin',
    [string]$Credenciales,
    [string]$Salida = (Join-Path $PSScriptRoot 'informe\evidencias\yb_consultas.txt')
)
$ErrorActionPreference = 'Stop'

if ($Credenciales) {
    $lineas = Get-Content $Credenciales
    $Usuario = (($lineas | Where-Object { $_ -like 'YSQL Username*' }) -split ':', 2)[1].Trim()
    $env:PGPASSWORD = (($lineas | Where-Object { $_ -like 'YSQL Password*' }) -split ':', 2)[1].Trim()
} else {
    $seguro = Read-Host "Contrasena YSQL de $Usuario" -AsSecureString
    $env:PGPASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($seguro))
}

$dir = Join-Path $PSScriptRoot 'backend\src\main\resources\db'
try {
    $res = docker run --rm -e PGPASSWORD -v "${dir}:/sql:ro" postgres:16 psql "host=$DbHost port=5433 user=$Usuario dbname=minimusic sslmode=require connect_timeout=20" -P pager=off -f /sql/consultas_validacion.sql
    $res | Set-Content -Encoding utf8 $Salida
    $res
} finally {
    Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
}
