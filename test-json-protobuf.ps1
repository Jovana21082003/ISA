# Quick Start Script for JSON vs Protobuf Performance Testing

Write-Host "=================================================" -ForegroundColor Cyan
Write-Host "  JSON vs Protobuf Performance Test" -ForegroundColor Cyan
Write-Host "=================================================" -ForegroundColor Cyan
Write-Host ""

# Check if application is running
Write-Host "Checking if application is running..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/actuator/health" -Method Get -TimeoutSec 2 -ErrorAction Stop
    if ($response.StatusCode -eq 200) {
        Write-Host "[OK] Application is running" -ForegroundColor Green
    }
} catch {
    Write-Host "[ERROR] Application is not running!" -ForegroundColor Red
    Write-Host ""
    Write-Host "Please start the application first:" -ForegroundColor Yellow
    Write-Host "  cd C:\Users\Korisnik\IdeaProjects\Youtubic-ISA\spring-security-example" -ForegroundColor White
    Write-Host "  mvn spring-boot:run" -ForegroundColor White
    Write-Host ""
    exit 1
}

Write-Host ""
Write-Host "Running performance test with 50 messages..." -ForegroundColor Yellow
Write-Host ""

try {
    $results = Invoke-RestMethod -Uri "http://localhost:8080/api/mq/performance-test?messageCount=50" -Method Post

    Write-Host "=================================================" -ForegroundColor Cyan
    Write-Host "  Test Results" -ForegroundColor Cyan
    Write-Host "=================================================" -ForegroundColor Cyan
    Write-Host ""

    foreach ($result in $results) {
        Write-Host "Format: $($result.formatName)" -ForegroundColor White
        Write-Host "  Avg Serialization Time:   $($result.avgSerializationTimeMs) ms" -ForegroundColor Green
        Write-Host "  Avg Deserialization Time: $($result.avgDeserializationTimeMs) ms" -ForegroundColor Green
        Write-Host "  Avg Message Size:         $($result.avgMessageSizeBytes) bytes" -ForegroundColor Green
        Write-Host "  Message Count:            $($result.messageCount)" -ForegroundColor Green
        Write-Host ""
    }

    # Calculate improvements
    $jsonResult = $results | Where-Object { $_.formatName -eq "JSON" }
    $protobufResult = $results | Where-Object { $_.formatName -eq "PROTOBUF" }

    if ($jsonResult -and $protobufResult) {
        Write-Host "=================================================" -ForegroundColor Cyan
        Write-Host "  Protobuf Improvements" -ForegroundColor Cyan
        Write-Host "=================================================" -ForegroundColor Cyan
        Write-Host ""

        $serializationImprovement = [math]::Round(($jsonResult.avgSerializationTimeMs / $protobufResult.avgSerializationTimeMs), 2)
        $deserializationImprovement = [math]::Round(($jsonResult.avgDeserializationTimeMs / $protobufResult.avgDeserializationTimeMs), 2)
        $sizeReduction = [math]::Round((($jsonResult.avgMessageSizeBytes - $protobufResult.avgMessageSizeBytes) / $jsonResult.avgMessageSizeBytes * 100), 1)

        Write-Host "  Serialization:   ${serializationImprovement}x faster" -ForegroundColor Yellow
        Write-Host "  Deserialization: ${deserializationImprovement}x faster" -ForegroundColor Yellow
        Write-Host "  Message Size:    ${sizeReduction}% smaller" -ForegroundColor Yellow
        Write-Host ""
    }

    Write-Host "=================================================" -ForegroundColor Cyan
    Write-Host "  Test completed successfully!" -ForegroundColor Green
    Write-Host "=================================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "To run more tests:" -ForegroundColor Yellow
    Write-Host "  Invoke-RestMethod -Uri 'http://localhost:8080/api/mq/performance-test?messageCount=100' -Method Post" -ForegroundColor White
    Write-Host ""

} catch {
    Write-Host "[ERROR] Test failed: $_" -ForegroundColor Red
    Write-Host ""
    Write-Host "Check that:" -ForegroundColor Yellow
    Write-Host "  1. Application is running on port 8080" -ForegroundColor White
    Write-Host "  2. RabbitMQ is running on port 5672" -ForegroundColor White
    Write-Host "  3. PostgreSQL is running on port 5432" -ForegroundColor White
    exit 1
}

