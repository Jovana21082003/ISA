# Quick Start Script for Cluster Testing
# This script helps you quickly build and start the cluster

Write-Host "===============================================" -ForegroundColor Cyan
Write-Host "  Youtubic Cluster - Quick Start Script" -ForegroundColor Cyan
Write-Host "===============================================" -ForegroundColor Cyan
Write-Host ""

# Check if Docker is running
Write-Host "Checking Docker..." -ForegroundColor Yellow
$dockerRunning = docker ps 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Docker is not running. Please start Docker Desktop first." -ForegroundColor Red
    exit 1
}
Write-Host "[OK] Docker is running" -ForegroundColor Green
Write-Host ""

# Build the application
Write-Host "Step 1: Building Spring Boot application..." -ForegroundColor Yellow
Set-Location "C:\Users\Korisnik\IdeaProjects\Youtubic-ISA\spring-security-example"
mvn clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Build failed!" -ForegroundColor Red
    exit 1
}
Write-Host "[OK] Build successful" -ForegroundColor Green
Write-Host ""

# Return to root directory
Set-Location "C:\Users\Korisnik\IdeaProjects\Youtubic-ISA"

# Start Docker Compose
Write-Host "Step 2: Starting Docker Compose - this may take a few minutes..." -ForegroundColor Yellow
docker-compose up --build -d

if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Docker Compose failed!" -ForegroundColor Red
    exit 1
}
Write-Host "[OK] Docker Compose started" -ForegroundColor Green
Write-Host ""

# Wait for services to be ready
Write-Host "Step 3: Waiting for services to start - 40 seconds..." -ForegroundColor Yellow
Start-Sleep -Seconds 40

# Test the cluster
Write-Host ""
Write-Host "Step 4: Testing cluster..." -ForegroundColor Yellow
Write-Host ""

for ($i = 1; $i -le 5; $i++) {
    Write-Host "Test request $i..." -ForegroundColor Cyan
    try {
        $response = Invoke-RestMethod -Uri "http://localhost/api/cluster/info" -Method Get
        Write-Host "  Replica: $($response.replicaId)" -ForegroundColor Green
        Write-Host "  Hostname: $($response.hostname)" -ForegroundColor Green
    } catch {
        Write-Host "  Request failed: $_" -ForegroundColor Red
    }
    Start-Sleep -Seconds 1
}

Write-Host ""
Write-Host "===============================================" -ForegroundColor Cyan
Write-Host "  Cluster is running!" -ForegroundColor Cyan
Write-Host "===============================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Services available at:" -ForegroundColor Yellow
Write-Host "  - Load Balancer:  http://localhost" -ForegroundColor White
Write-Host "  - Replica 1:      http://localhost:8081" -ForegroundColor White
Write-Host "  - Replica 2:      http://localhost:8082" -ForegroundColor White
Write-Host "  - Health Check:   http://localhost/actuator/health" -ForegroundColor White
Write-Host "  - Cluster Info:   http://localhost/api/cluster/info" -ForegroundColor White
Write-Host ""
Write-Host "To view logs: docker-compose logs -f" -ForegroundColor Yellow
Write-Host "To stop: docker-compose down" -ForegroundColor Yellow
Write-Host ""
Write-Host "See CLUSTER_TESTING.md for detailed test scenarios." -ForegroundColor Cyan

