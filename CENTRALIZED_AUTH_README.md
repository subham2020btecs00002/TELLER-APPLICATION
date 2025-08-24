# Centralized Authentication Implementation

## Overview

This project implements a centralized authentication system at the API Gateway level for a microservices architecture. The authentication is now handled entirely by the gateway service, removing the need for each microservice to implement its own authentication logic.

## Key Components

### Gateway Service

1. **JwtUtil**: Utility class for JWT token validation, extraction of claims, etc.
2. **JwtAuthenticationFilter**: Filter that validates JWT tokens and adds user information as headers to the request.
3. **AuthorizationFilter**: Filter that handles role-based authorization based on the JWT claims.
4. **FilterConfig**: Configuration class that sets up routes with the JWT authentication and authorization filters.

### Bank Microservice

The Bank microservice has been simplified:

1. Removed JWT token validation logic
2. Updated to use headers passed from the gateway (X-User-Email, X-User-Roles)
3. Simplified SecurityConfig to permit all requests, as security is handled at the gateway level

## Benefits

1. **Centralized Security**: All security-related concerns are managed in one place.
2. **Simplified Microservices**: Microservices can focus on their core business logic without duplicating security code.
3. **Consistent Authentication**: Ensures consistent authentication and authorization across all microservices.
4. **Easier Maintenance**: Changes to security policies only need to be implemented in one place.

## Flow

1. Client sends a request with a JWT token to the API Gateway
2. Gateway validates the token using JwtAuthenticationFilter
3. If valid, user info is extracted and added as headers
4. AuthorizationFilter checks if the user has the required role for the requested endpoint
5. If authorized, the request is forwarded to the appropriate microservice
6. Microservice processes the request using the user info from the headers
