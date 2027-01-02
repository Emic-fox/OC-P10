package com.ycyw.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

/** Connexion par session : le navigateur ne détient qu'un cookie, envoyé aussi à l'ouverture du WebSocket. */
@Configuration
class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        // Routes réservées au conseiller
                        .requestMatchers(HttpMethod.POST, "/api/conversations/*/assignment").hasRole("ADVISOR")
                        .requestMatchers(HttpMethod.POST, "/api/conversations/*/closure-request").hasRole("ADVISOR")
                        // Routes réservées au client
                        .requestMatchers(HttpMethod.DELETE, "/api/conversations/*/closure-request").hasRole("CUSTOMER")
                        .requestMatchers(HttpMethod.POST, "/api/conversations/*/closure").hasRole("CUSTOMER")
                        // Sonde de santé, utilisée par Docker
                        .requestMatchers("/actuator/health").permitAll()
                        .anyRequest().authenticated())

                .csrf(csrf -> csrf.spa())

                .formLogin(form -> form
                        .loginProcessingUrl("/api/auth/login")
                        .usernameParameter("email")
                        .successHandler((request, response, authentication) ->
                                response.setStatus(HttpStatus.NO_CONTENT.value()))
                        .failureHandler((request, response, exception) ->
                                response.setStatus(HttpStatus.UNAUTHORIZED.value())))
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))

                // 401 au lieu d'une redirection vers une page de connexion générée par Spring
                .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }
}