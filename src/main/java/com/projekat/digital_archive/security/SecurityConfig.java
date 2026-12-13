package com.projekat.digital_archive.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) ->
                                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED)
                        )
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                response.setStatus(HttpServletResponse.SC_FORBIDDEN)
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()

                        .requestMatchers("/auth/**").denyAll()

                        // USER MANAGEMENT - samo ADMIN
                        .requestMatchers("/api/users", "/api/users/**").hasRole("ADMIN")

                        // DOCUMENT SEARCH - ADMIN, INDEXER, OPERATOR
                        .requestMatchers(HttpMethod.GET,
                                "/api/documents",
                                "/api/documents/**"
                        ).hasAnyRole("ADMIN", "INDEXER", "OPERATOR")

                        // DOCUMENT CREATE AND UPDATE - ADMIN, INDEXER
                        .requestMatchers(HttpMethod.POST,
                                "/api/documents",
                                "/api/documents/**"
                        ).hasAnyRole("ADMIN", "INDEXER")

                        .requestMatchers(HttpMethod.PUT,
                                "/api/documents",
                                "/api/documents/**"
                        ).hasAnyRole("ADMIN", "INDEXER")

                        .requestMatchers(HttpMethod.PATCH,
                                "/api/documents",
                                "/api/documents/**"
                        ).hasAnyRole("ADMIN", "INDEXER")

                        // DOCUMENT DELETE - samo ADMIN
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/documents",
                                "/api/documents/**"
                        ).hasRole("ADMIN")

                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    /*
     * Sprečava automatsku registraciju JwtFilter-a kao servlet filtera.
     * JwtFilter će se izvršavati samo unutar Spring Security lanca.
     */
    @Bean
    public FilterRegistrationBean<JwtFilter> jwtFilterRegistration(JwtFilter jwtFilter) {

        FilterRegistrationBean<JwtFilter> registration =
                new FilterRegistrationBean<>();

        registration.setFilter(jwtFilter);
        registration.setEnabled(false);

        return registration;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}