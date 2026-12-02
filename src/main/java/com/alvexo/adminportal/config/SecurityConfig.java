package com.alvexo.adminportal.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import lombok.RequiredArgsConstructor;

/**
 * Real JWT admin auth: every endpoint requires a valid admin token except
 * /api/auth/login and API docs. Role-specific restrictions (e.g. Operations
 * Admin / Super Admin only) are applied per-controller via @PreAuthorize —
 * this class only decides authenticated-vs-not.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    // Spring Security ignores CORS entirely unless a security filter chain
    // explicitly enables it — without this, the dashboard-frontend dev
    // server (a different origin) gets its requests blocked by the browser.
    @Value("${cors.allowed-origins:http://localhost:4200,http://localhost:4300,https://dev-api.alvexotech.com}")
    private List<String> allowedOrigins;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .anyRequest().authenticated())
                // No token, an expired one, or a disabled admin: 401, so the
                // portal signs the admin out. (With no login mechanism
                // configured, Spring's default is 403, which reads as "wrong role".)
                .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(withHttpsVariants(allowedOrigins));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        // Lets the browser read the report export's file name.
        configuration.setExposedHeaders(List.of("Content-Disposition"));

        // The portal is served from the same host as this API (nginx, https). Behind the proxy the
        // API sees plain http, so the browser's https Origin looked cross-site and was refused
        // unless listed. A page from the API's own host (Host header) is always allowed.
        return request -> {
            String origin = request.getHeader("Origin");
            if (origin != null && isSameHost(origin, request.getHeader("Host"))) {
                CorsConfiguration sameHost = new CorsConfiguration(configuration);
                sameHost.addAllowedOrigin(origin);
                return sameHost;
            }
            return configuration;
        };
    }

    /** True when the Origin (scheme://host[:port]) names the same host[:port] as the request's Host header. */
    static boolean isSameHost(String origin, String hostHeader) {
        if (origin == null || hostHeader == null || hostHeader.isBlank()) {
            return false;
        }
        try {
            java.net.URI uri = java.net.URI.create(origin.trim());
            if (uri.getHost() == null || !("http".equals(uri.getScheme()) || "https".equals(uri.getScheme()))) {
                return false;
            }
            String host = hostHeader.trim().toLowerCase(java.util.Locale.ROOT);
            String originHost = uri.getHost().toLowerCase(java.util.Locale.ROOT);
            if (uri.getPort() > 0) {
                return host.equals(originHost + ":" + uri.getPort());
            }
            return host.equals(originHost) || host.equals(originHost + ":80") || host.equals(originHost + ":443");
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * The allowed origins plus the https:// form of every non-local http:// origin. The server's
     * CORS_ALLOWED_ORIGINS lists http://dev-api.alvexotech.com, but browsers open the portal over
     * https (the site sends HSTS), so logins were refused with 403. https is the same site, secured.
     */
    static List<String> withHttpsVariants(List<String> origins) {
        java.util.LinkedHashSet<String> result = new java.util.LinkedHashSet<>();
        for (String origin : origins) {
            String o = origin == null ? "" : origin.trim();
            if (o.isEmpty()) {
                continue;
            }
            result.add(o);
            if (o.startsWith("http://") && !o.startsWith("http://localhost") && !o.startsWith("http://127.0.0.1")) {
                result.add("https://" + o.substring("http://".length()));
            }
        }
        return List.copyOf(result);
    }
}
