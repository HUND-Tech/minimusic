# Crea la base "minimusic" en YugabyteDB y ejecuta minimusic.sql (DDL + DML) usando psql en Docker.
# Uso: .\cargar-bd.ps1 -Credenciales "C:\ruta\credentials.txt"   (o sin parametro: pide la contrasena)
param(
    [string]$DbHost = 'us-east-1.b7f4a9d1-8159-4acf-8554-941414fcaa41.aws.yugabyte.cloud',
    [string]$Usuario = 'admin',
    [string]$Credenciales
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

$script = Join-Path $PSScriptRoot 'backend\src\main\resources\db'
$conn = "host=$DbHost port=5433 user=$Usuario sslmode=require connect_timeout=20"

try {
    $existe = docker run --rm -e PGPASSWORD postgres:16 psql "$conn dbname=yugabyte" -tAc "select 1 from pg_database where datname='minimusic'"
    if ($existe -ne '1') {
        docker run --rm -e PGPASSWORD postgres:16 psql "$conn dbname=yugabyte" -c "CREATE DATABASE minimusic"
    }
    docker run --rm -e PGPASSWORD -v "${script}:/sql:ro" postgres:16 psql "$conn dbname=minimusic" -v ON_ERROR_STOP=1 -q -f /sql/minimusic.sql
    docker run --rm -e PGPASSWORD postgres:16 psql "$conn dbname=minimusic" -c "select 'demo' tabla, count(*) from demo union all select 'persona', count(*) from persona union all select 'logs_estado', count(*) from logs_estado"
    Write-Host "Listo: base minimusic creada y poblada." -ForegroundColor Green
} finally {
    Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
}
