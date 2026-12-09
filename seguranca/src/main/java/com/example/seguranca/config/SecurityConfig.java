package com.example.seguranca.config;

import com.example.seguranca.security.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        return http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Login público
                        .requestMatchers("/auth/login").permitAll()

                        // Cadastro público
                        .requestMatchers(HttpMethod.POST, "/api/usuarios")
                        .permitAll()

                        // Rotas exclusivas do ADMIN
                        .requestMatchers("/api/admin/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/api/usuarios/**")
                        .hasRole("ADMIN")

                        // Rotas exclusivas do GESTOR
                        .requestMatchers("/api/gestor/**")
                        .hasRole("GESTOR")

                        // Rotas exclusivas do USUARIO
                        .requestMatchers("/api/usuario/**")
                        .hasRole("USUARIO")

                        // Consulta geral: ADMIN e GESTOR
                        .requestMatchers(HttpMethod.GET, "/api/usuarios")
                        .hasAnyRole("ADMIN", "GESTOR")

                        .requestMatchers(HttpMethod.GET, "/api/usuarios/**")
                        .hasAnyRole("ADMIN", "GESTOR")

                        // Atualização geral: ADMIN e GESTOR
                        .requestMatchers(HttpMethod.PUT, "/api/usuarios/**")
                        .hasAnyRole("ADMIN", "GESTOR")

                        // Demais requisições
                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .build();
    }
}
