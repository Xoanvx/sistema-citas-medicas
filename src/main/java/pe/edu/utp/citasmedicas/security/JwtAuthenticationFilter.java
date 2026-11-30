package pe.edu.utp.citasmedicas.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil utilJwt;

    public JwtAuthenticationFilter(JwtUtil utilJwt) {
        this.utilJwt = utilJwt;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest solicitud, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        String encabezado = solicitud.getHeader("Authorization");
        if (encabezado != null && encabezado.startsWith("Bearer ")) {
            try {
                Claims claims = utilJwt.obtenerClaims(encabezado.substring(7));
                String id = claims.getSubject();
                String rol = claims.get("rol", String.class);
                if (id == null || rol == null || !(rol.equals("MEDICO") || rol.equals("PACIENTE"))) {
                    throw new JwtException("Token inválido");
                }
                var autenticacion = new UsernamePasswordAuthenticationToken(
                        id,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
                SecurityContextHolder.getContext().setAuthentication(autenticacion);
            } catch (JwtException | IllegalArgumentException ex) {
                SecurityContextHolder.clearContext();
                SeguridadJson.escribir(respuesta, 401, "Token inválido o vencido");
                return;
            }
        }
        cadena.doFilter(solicitud, respuesta);
    }
}
