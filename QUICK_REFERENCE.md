# 🚀 QUICK REFERENCE - Cluster Commands

## Start Cluster
```powershell
.\quick-start.ps1
```
OR
```powershell
cd spring-security-example
mvn clean package -DskipTests
cd ..
docker-compose up --build
```

## Test Commands

### Load Balancing Test
```powershell
# Run multiple times - see different replicas
curl http://localhost/api/cluster/info
```

### Health Check
```powershell
curl http://localhost/actuator/health
```

### Test Replica Failure
```powershell
docker-compose stop app-replica-1
curl http://localhost/api/cluster/info  # Still works!
```

### Test Replica Restart
```powershell
docker-compose start app-replica-1
Start-Sleep -Seconds 40
curl http://localhost/api/cluster/info  # Load balancing resumed
```

## Monitoring

### View Logs
```powershell
docker-compose logs -f              # All services
docker-compose logs -f app-replica-1  # Just replica 1
docker-compose logs -f nginx          # Just NGINX
```

### Check Status
```powershell
docker ps                           # Running containers
docker-compose ps                   # Service status
```

## Stop/Cleanup

### Stop Services
```powershell
docker-compose stop                 # Stop (can restart)
docker-compose down                 # Stop and remove containers
docker-compose down -v              # Stop and remove volumes
```

## Endpoints

| URL | What it does |
|-----|--------------|
| `http://localhost/api/cluster/info` | Load balanced cluster info |
| `http://localhost/actuator/health` | Load balanced health check |
| `http://localhost:8081/api/cluster/info` | Direct to replica 1 |
| `http://localhost:8082/api/cluster/info` | Direct to replica 2 |

## Troubleshooting

### Ports in use?
```powershell
# Check what's using port 80
netstat -ano | findstr :80
```

### Containers won't start?
```powershell
# Check logs
docker-compose logs app-replica-1

# Restart from scratch
docker-compose down
docker-compose up --build
```

### Can't connect to database?
- Make sure PostgreSQL is running on localhost:5432
- Database name: spring-security
- User: postgres / Password: root

### Can't connect to RabbitMQ?
- Make sure RabbitMQ is running on localhost:5672
- Default guest/guest credentials

## Files Overview

```
Youtubic-ISA/
├── docker-compose.yml         ← Orchestrates everything
├── nginx.conf                 ← Load balancer config
├── quick-start.ps1           ← Automated start script
├── CLUSTER_TESTING.md        ← Full test guide
└── spring-security-example/
    ├── Dockerfile            ← App container
    └── src/main/resources/
        └── application-docker.yml  ← Docker config
```

