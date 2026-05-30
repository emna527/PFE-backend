package com.energy.site.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import com.energy.site.security.JwtFilter;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
            	    // appels inter-services
            	    .requestMatchers("/sites/all").permitAll()
            	    .requestMatchers("/sites/create").permitAll()
            	    .requestMatchers("/sites/find-or-create").permitAll()
            	    .requestMatchers("/sites/by-name/**").permitAll()
            	    .requestMatchers("/sites/{id}").permitAll()
            	    .requestMatchers("/zones/**").permitAll()
            	    // ← AJOUT — zones d'un site
            	    .requestMatchers("/sites/*/zones").permitAll()
            	    .requestMatchers("/sites/*/zones/**").permitAll()
            	    .requestMatchers("/sites/*/zones/sync-sfm").permitAll()
            	    .requestMatchers("/sites/*/zones/import").permitAll()
            	    // équipements
            	    .requestMatchers("/sites/zones/**").permitAll()
            	    .requestMatchers("/sites/equipments/**").permitAll()
            	    .anyRequest().authenticated()
            	)
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // ← CorsConfigurationSource comme lambda — pas besoin de UrlBasedCorsConfigurationSource
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        // ← retourne la config pour toutes les requêtes
        return (HttpServletRequest request) -> config;
    }
}