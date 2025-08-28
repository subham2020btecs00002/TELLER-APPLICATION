# TELLER APPLICATION CONTAINERIZATION

This document describes how to containerize and deploy the Teller Application microservices using Docker.

## Microservices

The application consists of the following microservices:

1. **Auth-Authorize** (springboot3-security 0.0.1-SNAPSHOT)
   - Authentication and Authorization service
   - Port: 8082

2. **Bank** (springboot3-security 0.0.1-SNAPSHOT)
   - Banking operations service
   - Port: 8083

3. **Eureka** (Eureka 0.0.1-SNAPSHOT)
   - Service Discovery
   - Port: 8761

4. **Gateway** (gateway 0.0.1-SNAPSHOT)
   - API Gateway
   - Port: 8088

5. **MySQL Database**
   - Database for the application
   - Port: 3307 (Host) -> 3306 (Container)

## Prerequisites

- Docker and Docker Compose installed on your system
- Java 17
- Maven

## Containerization

Each microservice has its own Dockerfile:

- `Dockerfile.auth` - For Auth-Authorize service
- `Dockerfile.bank` - For Bank service
- `Dockerfile.eureka` - For Eureka service
- `Dockerfile.gateway` - For Gateway service

The `docker-compose.yml` file orchestrates all the services together.

## How to Build and Run

### Using PowerShell (Windows)

```powershell
# Navigate to the project directory
cd "c:\Users\E1536912\Documents\TELLER APP\TELLER-APPLICATION"

# Run the build script
.\build-all.ps1
```

### Using Bash (Linux/macOS)

```bash
# Navigate to the project directory
cd "path/to/TELLER-APPLICATION"

# Make the script executable
chmod +x build-all.sh

# Run the build script
./build-all.sh
```

### Manual Deployment

```bash
# Build and start all containers
docker-compose up --build -d

# To stop all services
docker-compose down

# To view logs
docker-compose logs -f
```

## Accessing the Services

- Eureka Dashboard: http://localhost:8761
- Auth Service: http://localhost:8082
- Bank Service: http://localhost:8083
- Gateway: http://localhost:8088

## Container Dependencies

The services are started in the following order:
1. MySQL Database
2. Eureka Service (Service Discovery)
3. Auth Service
4. Bank Service
5. Gateway Service

## Environment Configuration

Each service has Docker-specific application properties in:
- `auth-authorize/src/main/resources/application-docker.properties`
- `bank/src/main/resources/application-docker.properties`
- `Eureka/src/main/resources/application-docker.yml`
- `gateway/src/main/resources/application-docker.yml`

These files contain configuration specific to the Docker environment, such as service URLs and database connections.

## Troubleshooting

### Common Issues

1. **Port conflicts**:
   - If you see an error like "listen tcp 0.0.0.0:3306: bind: Only one usage of each socket address...", it means the port is already in use.
   - We've changed the MySQL port mapping to 3307:3306 to avoid conflict with a locally running MySQL instance.
   - If you encounter conflicts with other ports, edit the docker-compose.yml file and change the host port (the first number in the port mapping).

2. **Dependency errors during build**:
   - Check the pom.xml for each service to ensure all dependencies are properly specified
   - For the Bank service, ensure the iTextPDF dependencies are correctly included

2. **Services not starting in the correct order**:
   - Check the `depends_on` configuration in docker-compose.yml
   - Verify healthcheck configurations

3. **Connection issues between services**:
   - Ensure the Eureka service is properly registered
   - Check that services are using the correct hostnames within the Docker network
   - Verify the Docker network is properly configured

4. **Database connection issues**:
   - Ensure the MySQL container is running
   - Check the MySQL credentials in the application-docker.properties files
   - Verify that the database schema is properly initialized

### Viewing Logs

To view logs for a specific service:

```bash
# View logs for a specific service
docker-compose logs -f <service-name>

# Examples
docker-compose logs -f auth-service
docker-compose logs -f bank-service
docker-compose logs -f eureka-service
```

### Rebuilding a Specific Service

If you need to rebuild a specific service:

```bash
# Rebuild and restart a single service
docker-compose up -d --build <service-name>

# Example
docker-compose up -d --build bank-service
```

### Inspecting Containers

To inspect the running containers:

```bash
# List all running containers
docker-compose ps

# Access a container's shell
docker-compose exec <service-name> /bin/bash

# Example
docker-compose exec bank-service /bin/bash
```
