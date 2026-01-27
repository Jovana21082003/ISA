# Start Multiple Replica Instances
# This script starts 3 Spring Boot replicas on different ports with separate databases

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Starting Multi-Replica Instances" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Get the directory where the script is located
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

# Check if Maven is available
$mavenCmd = Get-Command mvn -ErrorAction SilentlyContinue
if (-not $mavenCmd) {
    Write-Host "ERROR: Maven (mvn) not found in PATH" -ForegroundColor Red
    Write-Host "Please install Maven or use mvnw.cmd instead" -ForegroundColor Yellow
    exit 1
}

Write-Host "Starting replicas..." -ForegroundColor Yellow
Write-Host ""

# Replica configurations
$replicas = @(
    @{ Name = "Replica 1"; Profile = "replica1"; Port = 8091 },
    @{ Name = "Replica 2"; Profile = "replica2"; Port = 8092 },
    @{ Name = "Replica 3"; Profile = "replica3"; Port = 8093 }
)

$jobs = @()

foreach ($replica in $replicas) {
    $name = $replica.Name
    $profile = $replica.Profile
    $port = $replica.Port

    Write-Host "Starting $name on port $port (profile: $profile)..." -ForegroundColor Green

    # Start the Spring Boot application in a new PowerShell window
    $mavenCmd = "cd '$scriptDir'; Write-Host '========================================' -ForegroundColor Cyan; Write-Host '$name (Profile: $profile, Port: $port)' -ForegroundColor Cyan; Write-Host '========================================' -ForegroundColor Cyan; Write-Host ''; `$env:MAVEN_OPTS='-Dspring-boot.run.profiles=$profile'; mvn spring-boot:run"

    $job = Start-Process powershell -ArgumentList "-NoExit", "-Command", $mavenCmd -PassThru

    $jobs += @{ Process = $job; Name = $name }

    # Wait a bit before starting the next replica
    Start-Sleep -Seconds 3
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "All replicas started!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Replica endpoints:" -ForegroundColor Yellow
Write-Host "  - Replica 1: http://localhost:8091" -ForegroundColor White
Write-Host "  - Replica 2: http://localhost:8092" -ForegroundColor White
Write-Host "  - Replica 3: http://localhost:8093" -ForegroundColor White
Write-Host ""
Write-Host "Test endpoints:" -ForegroundColor Yellow
Write-Host "  - POST http://localhost:809X/api/replicas/videos/{id}/view" -ForegroundColor White
Write-Host "  - GET  http://localhost:809X/api/replicas/videos/{id}/view" -ForegroundColor White
Write-Host "  - GET  http://localhost:809X/api/replicas/info" -ForegroundColor White
Write-Host ""
Write-Host "To test load distribution, run:" -ForegroundColor Yellow
Write-Host "  .\test-load-distribution.ps1" -ForegroundColor White
Write-Host ""
Write-Host "Press any key to stop all replicas..." -ForegroundColor Red
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")

Write-Host ""
Write-Host "Stopping all replicas..." -ForegroundColor Yellow
foreach ($job in $jobs) {
    Write-Host "Stopping $($job.Name)..." -ForegroundColor Red
    Stop-Process -Id $job.Process.Id -Force -ErrorAction SilentlyContinue
}

Write-Host "All replicas stopped." -ForegroundColor Green

