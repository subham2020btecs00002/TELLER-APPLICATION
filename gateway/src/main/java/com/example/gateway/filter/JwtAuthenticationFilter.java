package com.example.gateway.filter;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.example.gateway.util.JwtUtil;

import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {

    @Autowired
    private JwtUtil jwtUtil;
    
    private static final List<String> EXCLUDED_PATHS = List.of("/auth/login", "/auth/register");

    public JwtAuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();
            
            System.out.println("Gateway - Processing request for path: " + path);
            
            // Skip authentication for excluded paths
            if (EXCLUDED_PATHS.stream().anyMatch(path::startsWith)) {
                System.out.println("Gateway - Skipping authentication for excluded path: " + path);
                return chain.filter(exchange);
            }
            
            // Check for authorization header
            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                System.out.println("Gateway - No Authorization header found");
                return onError(exchange, "No Authorization header", HttpStatus.UNAUTHORIZED);
            }
            
            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                System.out.println("Gateway - Invalid Authorization header format");
                return onError(exchange, "Invalid Authorization header format", HttpStatus.UNAUTHORIZED);
            }
            
            String token = authHeader.substring(7);
            System.out.println("Gateway - Found JWT token: " + token.substring(0, 10) + "...[truncated]");
            
            try {
                // Validate the token
                if (!jwtUtil.validateToken(token)) {
                    System.out.println("Gateway - Invalid JWT token");
                    return onError(exchange, "Invalid JWT token", HttpStatus.UNAUTHORIZED);
                }
                System.out.println("Gateway - JWT token validated successfully");
                
                // Extract roles for authorization
                String roles = jwtUtil.extractRole(token);
                String email = jwtUtil.extractEmail(token);
                System.out.println("Gateway - Extracted user info - Email: " + email + ", Roles: " + roles);
                
                // Add the roles and user email as a header to propagate to downstream services
                ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-User-Roles", roles)
                    .header("X-User-Email", email)
                    .build();
                
                System.out.println("Gateway - Added headers: X-User-Roles=" + roles + ", X-User-Email=" + email);
                
                // Pass the modified request to the next filter
                System.out.println("Gateway - Forwarding request to next filter");
                return chain.filter(exchange.mutate().request(modifiedRequest).build());
            } catch (Exception ex) {
                System.out.println("Gateway - Error processing JWT token: " + ex.getMessage());
                return onError(exchange, "Error processing JWT token: " + ex.getMessage(), HttpStatus.UNAUTHORIZED);
            }
        };
    }
    
    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        return response.setComplete();
    }
    
    public static class Config {
        // Put configuration properties here if needed
    }
}
