# Load Distribution Test Script
# This script simulates distributing view-increment requests across multiple replicas

param(
    [int]$PostId = 1,
    [int]$TotalRequests = 30,
    [int]$ConcurrentThreads = 10
)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Load Distribution Test" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Configuration:" -ForegroundColor Yellow
Write-Host "  Post ID: $PostId" -ForegroundColor White
Write-Host "  Total Requests: $TotalRequests" -ForegroundColor White
Write-Host "  Concurrent Threads: $ConcurrentThreads" -ForegroundColor White
Write-Host ""

# Replica URLs
$replicas = @(
    "http://localhost:8091",
    "http://localhost:8092",
    "http://localhost:8093"
)

# Check if replicas are online
Write-Host "Checking replica availability..." -ForegroundColor Yellow
$availableReplicas = @()

foreach ($replica in $replicas) {
    try {
        $response = Invoke-WebRequest -Uri "$replica/api/replicas/info" -Method Get -TimeoutSec 5 -ErrorAction Stop
        $info = $response.Content | ConvertFrom-Json
        Write-Host "$($info.replicaId) is online at $replica" -ForegroundColor Green
        $availableReplicas += $replica
    } catch {
        Write-Host "Replica at $replica is offline" -ForegroundColor Red
    }
}

if ($availableReplicas.Count -eq 0) {
    Write-Host ""
    Write-Host "ERROR: No replicas are online!" -ForegroundColor Red
    Write-Host "Please start replicas using: .\start-replicas.ps1" -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "Found $($availableReplicas.Count) online replica(s)" -ForegroundColor Green
Write-Host ""

# Initialize counters
$successCount = 0
$failureCount = 0
$replicaStats = @{}
foreach ($replica in $availableReplicas) {
    $replicaStats[$replica] = 0
}

Write-Host "Distributing $TotalRequests requests across replicas..." -ForegroundColor Yellow
Write-Host ""

# Create script block for parallel execution
$scriptBlock = {
    param($Url, $PostId)

    try {
        $response = Invoke-WebRequest -Uri $Url -Method Post -TimeoutSec 10 -ErrorAction Stop
        $result = $response.Content | ConvertFrom-Json
        return @{
            Success = $true
            ReplicaUrl = $Url
            ReplicaId = $result.replicaId
            LocalViewCount = $result.localViewCount
        }
    } catch {
        return @{
            Success = $false
            ReplicaUrl = $Url
            Error = $_.Exception.Message
        }
    }
}

# Distribute requests using round-robin
$jobs = @()
$startTime = Get-Date

for ($i = 0; $i -lt $TotalRequests; $i++) {
    # Round-robin selection
    $replicaIndex = $i % $availableReplicas.Count
    $replicaUrl = $availableReplicas[$replicaIndex]
    $url = "$replicaUrl/api/replicas/videos/$PostId/view"

    # Start job
    $job = Start-Job -ScriptBlock $scriptBlock -ArgumentList $url, $PostId
    $jobs += @{ Job = $job; ReplicaUrl = $replicaUrl }

    # Limit concurrent jobs
    while ((Get-Job -State Running).Count -ge $ConcurrentThreads) {
        Start-Sleep -Milliseconds 100
    }

    # Show progress
    if (($i + 1) % 5 -eq 0) {
        Write-Host "  Sent $($i + 1)/$TotalRequests requests..." -ForegroundColor Cyan
    }
}

# Wait for all jobs to complete
Write-Host ""
Write-Host "Waiting for all requests to complete..." -ForegroundColor Yellow

$jobs | ForEach-Object {
    $result = Wait-Job -Job $_.Job | Receive-Job

    if ($result.Success) {
        $successCount++
        $replicaStats[$_.ReplicaUrl]++
    } else {
        $failureCount++
        Write-Host "Request failed: $($result.Error)" -ForegroundColor Red
    }

    Remove-Job -Job $_.Job
}

$endTime = Get-Date
$duration = ($endTime - $startTime).TotalSeconds

# Display results
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Test Results" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Total Requests: $TotalRequests" -ForegroundColor White
Write-Host "Successful: $successCount" -ForegroundColor Green
Write-Host "Failed: $failureCount" -ForegroundColor Red
Write-Host "Duration: $([math]::Round($duration, 2)) seconds" -ForegroundColor White
Write-Host "Requests per second: $([math]::Round($TotalRequests / $duration, 2))" -ForegroundColor White
Write-Host ""
Write-Host "Distribution across replicas:" -ForegroundColor Yellow

foreach ($replica in $availableReplicas) {
    $count = $replicaStats[$replica]
    $percentage = [math]::Round(($count / $TotalRequests) * 100, 1)
    Write-Host ("  {0} : {1} requests ({2}%%)" -f $replica, $count, $percentage) -ForegroundColor White

}

# Query final view counts from each replica
Write-Host ""
Write-Host "Final local view counts on each replica:" -ForegroundColor Yellow

foreach ($replica in $availableReplicas) {
    try {
        $response = Invoke-WebRequest -Uri "$replica/api/replicas/videos/$PostId/view" -Method Get -TimeoutSec 5 -ErrorAction Stop
        $data = $response.Content | ConvertFrom-Json
        Write-Host "  $($data.replicaId): $($data.localViewCount) views" -ForegroundColor Cyan
    } catch {
        Write-Host "  $replica : Failed to get view count" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Test completed!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan

