package com.horizon.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;

@SpringBootApplication
@EnableWebFluxSecurity
public class ApiGatewayApplication {

        public static void main(String[] args) {
                SpringApplication.run(ApiGatewayApplication.class, args);
        }

        @Bean
        public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
                return builder.routes()
                                // Auth Service routes
                                .route("auth-service", r -> r
                                                .path("/api/auth/**")
                                                .uri("lb://auth-service"))

                                // Course Service routes
                                .route("course-service", r -> r
                                                .path("/api/courses/**")
                                                .uri("lb://course-service"))

                                // AI Service routes
                                .route("ai-service", r -> r
                                                .path("/api/ai/**")
                                                .uri("lb://ai-service"))

                                // Assessment Service routes
                                .route("assessment-service", r -> r
                                                .path("/api/assessments/**")
                                                .uri("lb://assessment-service"))

                                // Enrollment Service routes
                                .route("enrollment-service", r -> r
                                                .path("/api/enrollments/**")
                                                .uri("lb://enrollment-service"))

                                // Health check routes (public)
                                .route("health", r -> r
                                                .path("/actuator/health", "/actuator/info")
                                                .uri("lb://auth-service"))

                                .build();
        }

        @Bean
        public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
                return http
                                .csrf(csrf -> csrf.disable())
                                .authorizeExchange(exchanges -> exchanges
                                                .pathMatchers("/api/auth/register", "/api/auth/login",
                                                                "/api/auth/oauth/**",
                                                                "/api/auth/refresh", "/api/auth/verify-email",
                                                                "/api/auth/password/**", "/actuator/**")
                                                .permitAll()
                                                .pathMatchers(HttpMethod.GET, "/api/courses", "/api/courses/**")
                                                .permitAll()
                                                .anyExchange()
                                                .authenticated())
                                .oauth2ResourceServer(oauth2 -> oauth2
                                                .jwt(jwt -> jwt.jwtAuthenticationConverter(
                                                                new ReactiveJwtAuthenticationConverterAdapter(
                                                                                new JwtAuthenticationConverter()))))
                                .build();
        }
}