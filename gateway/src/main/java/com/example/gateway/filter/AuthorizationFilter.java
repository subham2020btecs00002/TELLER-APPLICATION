package com.example.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

@Component
public class AuthorizationFilter extends AbstractGatewayFilterFactory<AuthorizationFilter.Config> {

    public AuthorizationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getPath().value();
            HttpMethod method = request.getMethod();
            
            System.out.println("AuthorizationFilter - Checking authorization for path: " + path + ", method: " + method);
            
            // Get user roles from the headers set by the JwtAuthenticationFilter
            String roles = request.getHeaders().getFirst("X-User-Roles");
            System.out.println("AuthorizationFilter - Roles from header: " + roles);
            
            if (roles == null) {
                System.out.println("AuthorizationFilter - Missing role information");
                return onError(exchange, "Missing role information", HttpStatus.FORBIDDEN);
            }
            
            List<String> userRoles = Arrays.asList(roles.replace("[", "").replace("]", "").split(","));
            userRoles = userRoles.stream().map(String::trim).toList();
            System.out.println("AuthorizationFilter - Parsed user roles: " + userRoles);
            
            // Check if the user has the required role for the requested endpoint
            boolean authorized = isAuthorized(path, method, userRoles);
            System.out.println("AuthorizationFilter - Authorization result: " + (authorized ? "AUTHORIZED" : "UNAUTHORIZED"));
            
            if (!authorized) {
                return onError(exchange, "Insufficient permissions", HttpStatus.FORBIDDEN);
            }
            
            System.out.println("AuthorizationFilter - Request authorized, proceeding to service");
            return chain.filter(exchange);
        };
    }
    
    private boolean isAuthorized(String path, HttpMethod method, List<String> roles) {
        System.out.println("AuthorizationFilter - Checking authorization rules for path: " + path);
        
        // POST /api/customers - ROLE_MAKER
        if (path.startsWith("/api/customers") && method == HttpMethod.POST) {
            System.out.println("AuthorizationFilter - Rule: POST /api/customers requires ROLE_MAKER");
            boolean hasRole = roles.contains("ROLE_MAKER");
            System.out.println("AuthorizationFilter - User has ROLE_MAKER: " + hasRole);
            return hasRole;
        }
        
        // POST /api/accounts - ROLE_MAKER
        if (path.startsWith("/api/accounts") && method == HttpMethod.POST) {
            System.out.println("AuthorizationFilter - Rule: POST /api/accounts requires ROLE_MAKER");
            boolean hasRole = roles.contains("ROLE_MAKER");
            System.out.println("AuthorizationFilter - User has ROLE_MAKER: " + hasRole);
            return hasRole;
        }
        
        // GET /api/accounts/customer/** - ROLE_MAKER
        if (path.matches("/api/accounts/customer/.*") && method == HttpMethod.GET) {
            System.out.println("AuthorizationFilter - Rule: GET /api/accounts/customer/** requires ROLE_MAKER");
            boolean hasRole = roles.contains("ROLE_MAKER");
            System.out.println("AuthorizationFilter - User has ROLE_MAKER: " + hasRole);
            return hasRole;
        }
        
        // POST /api/transactions - ROLE_MAKER
        if (path.startsWith("/api/transactions") && method == HttpMethod.POST) {
            System.out.println("AuthorizationFilter - Rule: POST /api/transactions requires ROLE_MAKER");
            boolean hasRole = roles.contains("ROLE_MAKER");
            System.out.println("AuthorizationFilter - User has ROLE_MAKER: " + hasRole);
            return hasRole;
        }
        
        // GET /api/transactions/pending - ROLE_AUTHORIZER or ROLE_CHECKER
        if (path.equals("/api/transactions/pending") && method == HttpMethod.GET) {
            System.out.println("AuthorizationFilter - Rule: GET /api/transactions/pending requires ROLE_AUTHORIZER or ROLE_CHECKER");
            boolean hasRole = roles.contains("ROLE_AUTHORIZER") || roles.contains("ROLE_CHECKER");
            System.out.println("AuthorizationFilter - User has required role: " + hasRole);
            return hasRole;
        }
        
        // PUT /api/transactions/{id}/approve - ROLE_AUTHORIZER
        if (path.matches("/api/transactions/.*/approve") && method == HttpMethod.PUT) {
            System.out.println("AuthorizationFilter - Rule: PUT /api/transactions/{id}/approve requires ROLE_AUTHORIZER");
            boolean hasRole = roles.contains("ROLE_AUTHORIZER");
            System.out.println("AuthorizationFilter - User has ROLE_AUTHORIZER: " + hasRole);
            return hasRole;
        }
        
        // Allow all other authenticated requests
        System.out.println("AuthorizationFilter - No specific rule for this path, allowing access");
        return true;
    }
    
    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        return response.setComplete();
    }
    
    public static class Config {
        // Configuration properties if needed
    }
}
