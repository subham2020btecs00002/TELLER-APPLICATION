# Build and start all services
Write-Host "Building and starting all microservices..." -ForegroundColor Green

# Check if Docker is running
try {
    docker info | Out-Null
}
catch {
    Write-Host "Error: Docker is not running. Please start Docker Desktop and try again." -ForegroundColor Red
    exit 1
}

# Function to check if a port is in use
function Test-PortInUse {
    param (
        [int]$Port
    )
    
    $connections = netstat -ano | Select-String -Pattern "LISTEN"
    foreach ($conn in $connections) {
        if ($conn -match ":$Port\s+.*LISTEN") {
            return $true
        }
    }
    return $false
}

# Check if critical ports are already in use
$criticalPorts = @(8082, 8083, 8088, 8761, 3307)
$portConflicts = @()

foreach ($port in $criticalPorts) {
    if (Test-PortInUse -Port $port) {
        $portConflicts += $port
    }
}

if ($portConflicts.Count -gt 0) {
    Write-Host "Warning: The following ports are already in use:" -ForegroundColor Yellow
    foreach ($port in $portConflicts) {
        Write-Host "  - Port $port" -ForegroundColor Yellow
    }
    
    $proceed = Read-Host "Do you want to proceed anyway? (y/n)"
    if ($proceed.ToLower() -ne "y") {
        Write-Host "Aborting deployment." -ForegroundColor Red
        exit 1
    }
    
    Write-Host "Proceeding with deployment despite port conflicts..." -ForegroundColor Yellow
}

# Stop and remove any existing containers
Write-Host "Stopping any existing containers..." -ForegroundColor Yellow
docker-compose down

# Clean up any dangling images
Write-Host "Cleaning up dangling images..." -ForegroundColor Yellow
docker image prune -f

# Build the docker images and start the containers
Write-Host "Building and starting the containers..." -ForegroundColor Green
docker-compose up --build -d

# Check if all services are running
Write-Host "Checking service status..." -ForegroundColor Yellow
Start-Sleep -Seconds 10
docker-compose ps

Write-Host "All services are being built and started!" -ForegroundColor Green
Write-Host "Access the services at:" -ForegroundColor Cyan
Write-Host "- Eureka: http://localhost:8761" -ForegroundColor White
Write-Host "- Auth Service: http://localhost:8082" -ForegroundColor White
Write-Host "- Bank Service: http://localhost:8083" -ForegroundColor White
Write-Host "- Gateway: http://localhost:8088" -ForegroundColor White
