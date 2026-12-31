# start-dev.ps1 - launch backend in local admin-dev mode (H2 + dev login)
# Usage:
#   powershell -ExecutionPolicy Bypass -File .\tools\start-dev.ps1
#   powershell -ExecutionPolicy Bypass -File .\tools\start-dev.ps1 -Port 8081 -AdminOpenids "dev-admin,real-openid"
param(
    [int]$Port = 8080,
    [string]$AdminOpenids = 'dev-admin,dev-admin2'
)

$ErrorActionPreference = 'Stop'
$repo = Split-Path $PSScriptRoot -Parent
$jar  = Join-Path $repo 'target\wx-login-demo-1.0.0.jar'
$javaHome = 'C:\Program Files\Java\jdk1.8.0_144'
$mvn = 'C:\Users\18084\dev\apache-maven-3.9.16\bin\mvn.cmd'

if (-not (Test-Path $javaHome)) { throw "JDK not found: $javaHome" }

if (-not (Test-Path $jar)) {
    if (-not (Test-Path $mvn)) { throw "Jar missing and maven not found: $mvn" }
    Write-Host "[build] packaging..."
    & $mvn -B -DskipTests clean package -f (Join-Path $repo 'pom.xml')
    if ($LASTEXITCODE -ne 0) { throw "maven build failed" }
}

$env:JAVA_HOME = $javaHome
$env:WX_ADMIN_OPENIDS = $AdminOpenids

Write-Host "[run] profile=dev port=$Port adminOpenids=$AdminOpenids"
Write-Host "[run] dev login: POST http://127.0.0.1:$Port/api/auth/dev-login  {""openid"":""dev-admin""}"
& (Join-Path $javaHome 'bin\java.exe') -jar $jar '--spring.profiles.active=dev' "--server.port=$Port"
