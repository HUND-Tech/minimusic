# Arranca el API MiniMusic en local contra la base de datos en la nube (YugabyteDB / Supabase).
# Pide las contrasenas de forma oculta; no quedan escritas en ningun archivo.
#   .\run-local.ps1 -DbUrl "jdbc:postgresql://<host>:5433/yugabyte?sslmode=require" -DbUser admin -Correo tu_correo@gmail.com
param(
    [Parameter(Mandatory = $true)][string]$DbUrl,
    [string]$DbUser = "admin",
    [string]$Correo = "",
    [switch]$CargarScript   # ejecuta db/minimusic.sql al arrancar (BORRA y vuelve a poblar las tablas)
)

function Read-Secreto([string]$texto) {
    $s = Read-Host $texto -AsSecureString
    [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($s))
}

$env:DB_URL = $DbUrl
$env:DB_USER = $DbUser
$env:DB_PASSWORD = Read-Secreto "Contrasena de la base de datos"
if ($Correo) {
    $env:MAIL_USER = $Correo
    $env:MAIL_PASSWORD = (Read-Secreto "Contrasena de aplicacion de Gmail") -replace '\s', ''
}
$env:DB_INIT = if ($CargarScript) { "always" } else { "never" }
if (-not $env:JAVA_HOME) { $env:JAVA_HOME = "$env:USERPROFILE\.jdks\temurin-25.0.4.1" }

Set-Location "$PSScriptRoot\backend"
Write-Host "API en http://localhost:8080/swagger-ui.html" -ForegroundColor Green
& .\mvnw.cmd -q spring-boot:run
