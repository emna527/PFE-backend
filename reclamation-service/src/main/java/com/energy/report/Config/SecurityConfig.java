package com.energy.report.Config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // USER — soumettre et voir ses propres réclamations
                .requestMatchers(HttpMethod.POST, "/reclamations/submit").hasAnyAuthority("USER", "ADMIN", "ADMIN_FRANCE", "ADMIN_AFRICA")
                .requestMatchers(HttpMethod.GET,  "/reclamations/mine").hasAnyAuthority("USER", "ADMIN", "ADMIN_FRANCE", "ADMIN_AFRICA")

                // ADMIN — voir toutes les réclamations et les gérer
                .requestMatchers(HttpMethod.GET,    "/reclamations/all").hasAnyAuthority("ADMIN", "ADMIN_FRANCE", "ADMIN_AFRICA", "SUB_ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/reclamations/**").hasAnyAuthority("ADMIN", "ADMIN_FRANCE", "ADMIN_AFRICA")
                .requestMatchers(HttpMethod.DELETE, "/reclamations/**").hasAnyAuthority("ADMIN", "ADMIN_FRANCE", "ADMIN_AFRICA", "SUB_ADMIN")

                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
        org.springframework.web.cors.CorsConfiguration config = new org.springframework.web.cors.CorsConfiguration();
        config.addAllowedOrigin("http://localhost:4200");
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        config.setAllowCredentials(true);
        org.springframework.web.cors.UrlBasedCorsConfigurationSource source =
            new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}