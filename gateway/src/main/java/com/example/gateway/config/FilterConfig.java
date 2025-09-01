package com.example.gateway.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.gateway.filter.AuthorizationFilter;
import com.example.gateway.filter.JwtAuthenticationFilter;

@Configuration
public class FilterConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Autowired
    private AuthorizationFilter authorizationFilter;

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("springboot3-security-service", r -> r.path("/auth/**")
                .uri("lb://SPRINGBOOT3-SECURITY"))
            .route("bank-service", r -> r.path("/api/accounts/**")
                .filters(f -> f
                    .filter(jwtAuthenticationFilter.apply(new JwtAuthenticationFilter.Config()))
                    .filter(authorizationFilter.apply(new AuthorizationFilter.Config()))
                )
                .uri("lb://BANK"))
            .route("bank-service", r -> r.path("/api/customers/**")
                .filters(f -> f
                    .filter(jwtAuthenticationFilter.apply(new JwtAuthenticationFilter.Config()))
                    .filter(authorizationFilter.apply(new AuthorizationFilter.Config()))
                )
                .uri("lb://BANK"))
            .route("bank-service", r -> r.path("/api/transactions/**")
                .filters(f -> f
                    .filter(jwtAuthenticationFilter.apply(new JwtAuthenticationFilter.Config()))
                    .filter(authorizationFilter.apply(new AuthorizationFilter.Config()))
                )
                .uri("lb://BANK"))
            // Chatbot route, no authentication
            .route("chatbot-service", r -> r.path("/api/chat/stream")
                .uri("lb://CHATBOT"))
            .build();
    }
}
