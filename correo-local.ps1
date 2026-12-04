# Reinicia el contenedor local mm-app (imagen minimusic:test, puerto 8090) con la cuenta de Gmail,
# para probar el envio por SMTP desde tu equipo. Las contrasenas se piden ocultas y no se guardan.
param([string]$Correo)
$ErrorActionPreference = 'Stop'
if (-not $Correo) { $Correo = Read-Host 'Cuenta de Gmail remitente' }
$seguro = Read-Host "Contrasena de aplicacion de $Correo" -AsSecureString
$env:MAIL_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($seguro))
$env:MAIL_USER = $Correo
try {
    docker rm -f mm-app 2>$null | Out-Null
    docker run -d --name mm-app -p 8090:8080 -e DB_INIT=always -e PUBLIC_URL=http://localhost:8090 `
        -e DB_URL=jdbc:postgresql://host.docker.internal:55432/minimusic -e DB_USER=postgres -e DB_PASSWORD=devpass `
        -e MAIL_USER -e MAIL_PASSWORD minimusic:test | Out-Null
    Write-Host 'mm-app reiniciado con Gmail configurado en http://localhost:8090' -ForegroundColor Green
} finally {
    Remove-Item Env:MAIL_PASSWORD, Env:MAIL_USER -ErrorAction SilentlyContinue
}
