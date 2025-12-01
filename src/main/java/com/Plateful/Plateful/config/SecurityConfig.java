package com.Plateful.Plateful.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Security Configuration for Spring Security
 * Configures JWT-based authentication and authorization
 * Follows Dependency Inversion Principle: depends on abstractions (filters,
 * encoders)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @Value("${app.cors.allowed-origins:http://localhost:3000}")
    private List<String> allowedCorsOrigins;

    /**
     * Configure security filter chain
     * Defines which endpoints are public and which require authentication
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/customer/**").permitAll()
                        .requestMatchers("/api/kitchen/**").permitAll()
                        // KDS auth status check endpoint (no JWT required)
                        .requestMatchers("/api/kitchen/auth/status").permitAll()
                        // KDS PIN verification endpoint (no JWT required - PIN-based login)
                        .requestMatchers("/api/kitchen/pin/verify").permitAll()
                        .requestMatchers("/api/branches/*/kitchen/pin/verify").permitAll()
                        // Branch-scoped kitchen endpoints (auth handled by KitchenEndpointAccessGuard -
                        // supports JWT or KDS token)
                        .requestMatchers("/api/branches/*/kitchen/orders/**").permitAll()
                        // Debug endpoints for KDS token diagnostics (development only)
                        .requestMatchers("/api/branches/*/kitchen/debug/**").permitAll()
                        .requestMatchers("/api/debug/kds/**").permitAll()
                        .requestMatchers("/api/qr/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/menu").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/menu/{menuItemId}").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/orders").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/orders/**").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/orders/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/orders/*/cancel").permitAll()
                        .requestMatchers("/dev/**").permitAll()

                        .requestMatchers("/api/admin/reports").hasAuthority("ROLE_SUPERADMIN")
                        .requestMatchers("/api/admin/admins/**").hasAuthority("ROLE_SUPERADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/menu/admin/all")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/menu").hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/menu/**")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/menu/**")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN")
                        .requestMatchers("/api/waiter/orders/**")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN")
                        .requestMatchers("/api/payments/**")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN", "ROLE_WAITER")
                        .requestMatchers(HttpMethod.PATCH, "/api/orders/*/status")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/users/me").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/users/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/users/branches/*/waiters")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/users").hasAnyAuthority("ROLE_SUPERADMIN", "ROLE_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/users/*")
                        .hasAnyAuthority("ROLE_SUPERADMIN", "ROLE_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/users").hasAnyAuthority("ROLE_SUPERADMIN", "ROLE_ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/users/*")
                        .hasAnyAuthority("ROLE_SUPERADMIN", "ROLE_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/users/*")
                        .hasAnyAuthority("ROLE_SUPERADMIN", "ROLE_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/tables")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/tables")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/tables/**")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/tables/**")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN")

                        .requestMatchers("/api/superadmin/**").hasAuthority("ROLE_SUPERADMIN")
                        .requestMatchers("/api/admin/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN")
                        // Kitchen PIN management endpoints (require ADMIN/SUPERADMIN, enforced by
                        // @PreAuthorize)
                        .requestMatchers("/api/branches/*/kitchen/pin").hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN")
                        .requestMatchers("/api/branches/*/kitchen/pin/generate")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPERADMIN")

                        .anyRequest().authenticated())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * PasswordEncoder bean - always uses BCrypt (no profile limitation)
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Authentication manager bean
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedCorsOrigins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration
                .setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "Origin", "X-Requested-With",
                        "X-KDS-Token"));
        configuration.setExposedHeaders(List.of("Authorization", "Content-Disposition"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
