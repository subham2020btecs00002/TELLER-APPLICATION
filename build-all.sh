#!/bin/bash

# Build and start all services
echo "Building and starting all microservices..."

# Build the docker images and start the containers
docker-compose up --build -d

echo "All services are being built and started!"
