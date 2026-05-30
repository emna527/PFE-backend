package com.energy.report.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    private static final String[] ALL_ADMINS =
        {"SUB_ADMIN", "ADMIN", "ADMIN_TUNISIE", "ADMIN_FRANCE", "ADMIN_AFRICA"};

    private static final String[] SITE_ADMINS =
        {"ADMIN", "ADMIN_TUNISIE", "ADMIN_FRANCE", "ADMIN_AFRICA"};

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                .requestMatchers("/api/ml/**").hasAnyAuthority(
                    "SUB_ADMIN", "ADMIN", "ADMIN_TUNISIE", "ADMIN_FRANCE", "ADMIN_AFRICA", "USER")

                // ── Energy USER ───────────────────────────────────────────
                .requestMatchers("/energy/zone/my").hasAnyAuthority("ADMIN", "ADMIN_FRANCE", "ADMIN_AFRICA", "USER")
                .requestMatchers("/energy/zone/my/history").hasAnyAuthority("ADMIN", "ADMIN_FRANCE", "ADMIN_AFRICA", "USER")
                .requestMatchers("/energy/zone/*/total").hasAnyAuthority("ADMIN", "ADMIN_FRANCE", "ADMIN_AFRICA", "USER")
                .requestMatchers("/energy/zone/*/daily").hasAnyAuthority("ADMIN", "ADMIN_FRANCE", "ADMIN_AFRICA", "USER")
                .requestMatchers("/energy/zone/*/monthly").hasAnyAuthority("ADMIN", "ADMIN_FRANCE", "ADMIN_AFRICA", "USER")
                .requestMatchers("/energy/zone/*/site-name").permitAll()

                // ── Energy ADMIN ──────────────────────────────────────────
                .requestMatchers("/energy/zone/all").hasAnyAuthority(ALL_ADMINS)
                .requestMatchers("/energy/zone/sync/**").hasAnyAuthority(ALL_ADMINS)
                .requestMatchers("/energy/zone/site/**").hasAnyAuthority(ALL_ADMINS)
                .requestMatchers("/energy/zone/**").hasAnyAuthority(ALL_ADMINS)
                .requestMatchers("/energy/site/**").hasAnyAuthority(ALL_ADMINS)
                .requestMatchers("/energy/history/**").hasAnyAuthority(ALL_ADMINS)
                .requestMatchers("/energy/latest/**").hasAnyAuthority(ALL_ADMINS)
                .requestMatchers("/energy/aggregation/**").hasAnyAuthority(ALL_ADMINS)
                .requestMatchers("/energy/report/**").hasAnyAuthority(ALL_ADMINS)
                .requestMatchers("/energy/zones/**").hasAnyAuthority(ALL_ADMINS)

                // ── Sites SUB_ADMIN ───────────────────────────────────────
                .requestMatchers(HttpMethod.POST,   "/sites/create").hasAuthority("SUB_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/sites/*").hasAuthority("SUB_ADMIN")

                // ── Sites tous admins ─────────────────────────────────────
                .requestMatchers(HttpMethod.GET, "/sites/all").hasAnyAuthority(ALL_ADMINS)
                .requestMatchers(HttpMethod.GET, "/sites/*").hasAnyAuthority(ALL_ADMINS)
                .requestMatchers(HttpMethod.PUT, "/sites/*").hasAnyAuthority(ALL_ADMINS)

                // ── Zones ─────────────────────────────────────────────────
                .requestMatchers(HttpMethod.GET,    "/sites/*/zones").hasAnyAuthority(ALL_ADMINS)
                .requestMatchers(HttpMethod.POST,   "/sites/*/zones").hasAnyAuthority(SITE_ADMINS)
                .requestMatchers(HttpMethod.POST,   "/sites/*/zones/import").hasAnyAuthority(SITE_ADMINS)
                .requestMatchers(HttpMethod.PUT,    "/sites/zones/*/toggle-status").hasAnyAuthority(SITE_ADMINS)
                .requestMatchers(HttpMethod.PUT,    "/sites/zones/*").hasAnyAuthority(SITE_ADMINS)
                .requestMatchers(HttpMethod.DELETE, "/sites/zones/*").hasAnyAuthority(SITE_ADMINS)
                .requestMatchers(HttpMethod.POST,   "/sites/*/zones/sync-sfm").hasAnyAuthority(SITE_ADMINS)

                // ── Équipements ───────────────────────────────────────────
                .requestMatchers(HttpMethod.GET,    "/sites/zones/*/equipments").hasAnyAuthority(SITE_ADMINS)
                .requestMatchers(HttpMethod.POST,   "/sites/zones/*/equipments").hasAnyAuthority(SITE_ADMINS)
                .requestMatchers(HttpMethod.PUT,    "/sites/equipments/*").hasAnyAuthority(SITE_ADMINS)
                .requestMatchers(HttpMethod.DELETE, "/sites/equipments/*").hasAnyAuthority(SITE_ADMINS)

                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.addAllowedOrigin("http://localhost:4200");
        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);  // ← ligne dupliquée supprimée
        return source;
    }
}