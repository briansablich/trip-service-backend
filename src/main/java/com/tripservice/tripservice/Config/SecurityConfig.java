package com.tripservice.tripservice.Config;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import com.tripservice.tripservice.Service.Usuario.TokenService;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.json.JsonMapper;

/**
 * API sin sesión (D22): cada pedido trae su token de acceso. Solo el login y la
 * renovación son públicos; registrar usuarios es solo del dueño (D11). Cada método
 * de los controllers declara además quién lo puede usar con {@code @PreAuthorize}
 * (constantes de {@link Permisos}); PermisosTests verifica que ninguno quede sin declarar.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties(PropiedadesJwt.class)
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, TokenService tokens, JsonMapper json) throws Exception {
        RespuestasDeSeguridad respuestas = new RespuestasDeSeguridad(json);
        http
                // Sin cookies de sesión no hay CSRF que proteger (D22).
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/usuario/loguear", "/usuario/renovar").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/usuario/registrar").hasRole("OWNER")
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(respuestas)
                        .accessDeniedHandler(respuestas))
                .addFilterBefore(new FiltroJwt(tokens), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
