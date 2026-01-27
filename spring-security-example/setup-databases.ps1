# Setup Databases for Multi-Replica Configuration
# This script creates separate PostgreSQL databases for each replica

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Multi-Replica Database Setup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# PostgreSQL connection details
$PGHOST = "localhost"
$PGPORT = "5432"
$PGUSER = "postgres"
$PGPASSWORD = "root"

# Set environment variable for password
$env:PGPASSWORD = $PGPASSWORD

# Database names
$databases = @("spring-security-replica1", "spring-security-replica2", "spring-security-replica3")

Write-Host "Creating databases for replicas..." -ForegroundColor Yellow
Write-Host ""

foreach ($db in $databases) {
    Write-Host "Creating database: $db" -ForegroundColor Green

    # Drop database if exists and create new one
    # Note: Database names with hyphens must be quoted in PostgreSQL
    $dropCmd = "DROP DATABASE IF EXISTS \`"$db\`";"
    $createCmd = "CREATE DATABASE \`"$db\`";"

    & psql -h $PGHOST -p $PGPORT -U $PGUSER -d postgres -c $dropCmd
    & psql -h $PGHOST -p $PGPORT -U $PGUSER -d postgres -c $createCmd

    if ($LASTEXITCODE -eq 0) {
        Write-Host "[OK] Database $db created successfully" -ForegroundColor Green
    } else {
        Write-Host "[ERROR] Failed to create database $db" -ForegroundColor Red
    }
    Write-Host ""
}

# Clear password from environment
Remove-Item Env:\PGPASSWORD

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Database setup completed!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Created databases:" -ForegroundColor Yellow
foreach ($db in $databases) {
    Write-Host "  - $db" -ForegroundColor White
}
Write-Host ""
Write-Host "You can now start the replicas using:" -ForegroundColor Yellow
Write-Host '  .\start-replicas.ps1' -ForegroundColor White
Write-Host ""

