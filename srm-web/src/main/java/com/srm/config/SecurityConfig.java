package com.srm.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Spring Security configuration for SRM platform.
 * RBAC roles: ADMIN, PROCUREMENT_MANAGER, PROCUREMENT_OFFICER,
 *             QUALITY_INSPECTOR, WAREHOUSE_OPERATOR, SUPPLIER_PORTAL_USER (FR-2).
 * JWT stateless authentication with BCrypt password encoding.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;

    private final PasswordEncoder passwordEncoder;

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        // Supplier portal - registration is public
                        .requestMatchers("/api/v1/supplier-portal/register").permitAll()
                        // Supplier portal - accessible by suppliers and admins
                        .requestMatchers("/api/v1/supplier-portal/**").hasAnyRole(
                                "ADMIN", "SUPPLIER_PORTAL_USER", "PROCUREMENT_MANAGER")
                        // Notifications
                        .requestMatchers("/api/v1/notifications/**").authenticated()
                        // Dashboard
                        .requestMatchers("/api/v1/dashboard/**").authenticated()
                        // Batch import
                        .requestMatchers("/api/v1/batch/**").hasAnyRole("ADMIN", "PROCUREMENT_MANAGER")
                        // Supplier management
                        .requestMatchers("/api/v1/suppliers/**").hasAnyRole(
                                "ADMIN", "PROCUREMENT_MANAGER", "PROCUREMENT_OFFICER")
                        // Purchase order management
                        .requestMatchers("/api/v1/purchase-orders/**").hasAnyRole(
                                "ADMIN", "PROCUREMENT_MANAGER", "PROCUREMENT_OFFICER")
                        // Goods receiving
                        .requestMatchers("/api/v1/goods-receiving/**").hasAnyRole(
                                "ADMIN", "WAREHOUSE_OPERATOR", "PROCUREMENT_MANAGER")
                        // Quality inspection
                        .requestMatchers("/api/v1/quality-inspections/**").hasAnyRole(
                                "ADMIN", "QUALITY_INSPECTOR", "PROCUREMENT_MANAGER")
                        // System management — admin only
                        .requestMatchers("/api/v1/sys/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:3000"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
