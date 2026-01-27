# Check Status of All Replicas
# Quick script to check if replicas are online and view their current state

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Replica Status Check" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$replicas = @(
    @{ Name = "Replica 1"; Url = "http://localhost:8091" },
    @{ Name = "Replica 2"; Url = "http://localhost:8092" },
    @{ Name = "Replica 3"; Url = "http://localhost:8093" }
)

$onlineCount = 0

foreach ($replica in $replicas) {
    Write-Host "$($replica.Name) ($($replica.Url)):" -ForegroundColor Yellow

    try {
        $response = Invoke-WebRequest -Uri "$($replica.Url)/api/replicas/info" -Method Get -TimeoutSec 3 -ErrorAction Stop
        $info = $response.Content | ConvertFrom-Json

        Write-Host "  Status: " -NoNewline -ForegroundColor White
        Write-Host "ONLINE" -ForegroundColor Green
        Write-Host "  Replica ID: $($info.replicaId)" -ForegroundColor White
        $onlineCount++

    } catch {
        Write-Host "  Status: " -NoNewline -ForegroundColor White
        Write-Host "OFFLINE" -ForegroundColor Red
    }

    Write-Host ""
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Summary: $onlineCount / $($replicas.Count) replicas online" -ForegroundColor $(if ($onlineCount -eq $replicas.Count) { "Green" } else { "Yellow" })
Write-Host "========================================" -ForegroundColor Cyan

if ($onlineCount -eq 0) {
    Write-Host ""
    Write-Host "No replicas are running. Start them with:" -ForegroundColor Yellow
    Write-Host "  .\start-replicas.ps1" -ForegroundColor White
}

