package com.svalero.cinemas.security;

import com.svalero.cinemas.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class ApiConfiguration {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private AuthEntryPointJwt unauthorizedHandler;

    @Autowired
    private AuthTokenFilter authTokenFilter;

    //La máquina de encriptar contraseñas
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Le enseñamos a Spring quién es nuestro traductor y qué encriptador usamos
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    //El mánager general de autenticación
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    //EL REGLAMENTO PRINCIPAL
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable) // Desactivamos protección CSRF (no hace falta en APIs REST)
                .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler)) // Si hay intrusos, llama al Jefe de Seguridad
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // No hay "sesiones" guardadas, cada petición exige enseñar la pulsera
                .authorizeHttpRequests(auth ->
                        auth.requestMatchers("/auth/**").permitAll() // La taquilla (login/registro) está abierta a todo el mundo
                                .requestMatchers(HttpMethod.GET, "/movies/**").permitAll() // Dejo ver el catálogo de películas a cualquiera
                                .requestMatchers(HttpMethod.GET, "/screenings/**").permitAll()  // Dejo  ver las sesiones/horarios a cualquiera
                                // Todo lo demás (POST, PUT, DELETE, u otras rutas como /customers) requiere pulsera
                                .anyRequest().authenticated()
                );

        // Activamos nuestro proveedor
        http.authenticationProvider(authenticationProvider());

        //Ponemos a nuestro portero en la puerta ANTES que al portero estándar de Spring
        http.addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}