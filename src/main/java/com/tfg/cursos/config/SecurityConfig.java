package com.tfg.cursos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Reglas de acceso de la aplicación.
 *
 * - Las páginas web usan login con formulario y sesión.
 * - La API REST acepta la misma sesión o autenticación HTTP Basic
 *   (útil para probar con el fichero cursos.http).
 * - Las contraseñas se guardan cifradas con BCrypt.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        // Públicos
                        .requestMatchers("/login", "/app.css", "/css/**", "/error").permitAll()

                        // Consola de H2: solo administración
                        .requestMatchers("/h2-console/**").hasRole("ADMIN")

                        // Páginas por rol
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/profesor/**").hasAnyRole("PROFESOR", "ADMIN")
                        .requestMatchers("/alumno/**").hasRole("ALUMNO")

                        // API: cualquiera autenticado consulta el catálogo,
                        // solo profesores y administradores lo modifican
                        .requestMatchers(HttpMethod.GET, "/api/cursos/**").authenticated()
                        .requestMatchers("/api/cursos/**").hasRole("ADMIN")

                        // El progreso se calcula solo; fijarlo a mano queda reservado al administrador
                        .requestMatchers(HttpMethod.PUT, "/api/inscripciones/*/progreso").hasRole("ADMIN")

                        // Gestión de usuarios: solo administración
                        .requestMatchers("/api/usuarios/**").hasRole("ADMIN")

                        // Todo lo demás exige estar autenticado
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .httpBasic(Customizer.withDefaults())
                // La API se prueba con herramientas externas sin token CSRF
                // y la consola de H2 no lo envía. Las páginas web sí lo usan.
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/h2-console/**"))
                // La consola de H2 se muestra en frames del mismo origen
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }
}
