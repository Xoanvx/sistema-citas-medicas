package pe.edu.utp.citasmedicas.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtUtil utilJwt;

    public SecurityConfig(JwtUtil utilJwt) {
        this.utilJwt = utilJwt;
    }

    @Bean
    public SecurityFilterChain cadenaSeguridad(HttpSecurity http) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(excepciones -> excepciones
                        .authenticationEntryPoint((solicitud, respuesta, ex) ->
                                SeguridadJson.escribir(respuesta, 401, "Se requiere autenticación"))
                        .accessDeniedHandler((solicitud, respuesta, ex) ->
                                SeguridadJson.escribir(respuesta, 403, "No tiene permiso para esta operación")))
                .authorizeHttpRequests(autorizacion -> autorizacion
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/registro", "/api/auth/login").permitAll()
                        .requestMatchers("/api/medicos").hasRole("PACIENTE")
                        .requestMatchers(HttpMethod.GET, "/api/citas/disponibilidad", "/api/citas/historial").hasRole("PACIENTE")
                        .requestMatchers(HttpMethod.POST, "/api/citas").hasRole("PACIENTE")
                        .requestMatchers(HttpMethod.PUT, "/api/citas/*/reprogramar").hasRole("PACIENTE")
                        .requestMatchers(HttpMethod.GET, "/api/citas/mias").hasRole("MEDICO")
                        .requestMatchers(HttpMethod.POST, "/api/citas/*/cancelar", "/api/citas/*/no-asistio", "/api/citas/*/atender").hasRole("MEDICO")
                        .anyRequest().authenticated())
                .addFilterBefore(new JwtAuthenticationFilter(utilJwt), UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource configuracionCors() {
        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedOrigins(List.of("http://localhost:4200"));
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuracion.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", configuracion);
        return fuente;
    }

    @Bean
    public PasswordEncoder codificadorContrasena() {
        return new BCryptPasswordEncoder();
    }
}
