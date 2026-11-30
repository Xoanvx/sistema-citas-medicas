package pe.edu.utp.citasmedicas.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String claveSecreta;

    @Value("${jwt.expiration:28800000}")
    private long tiempoExpiracion;

    public String generarToken(Long id, String rol) {
        long ahora = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(String.valueOf(id))
                .claim("rol", rol)
                .setIssuedAt(new Date(ahora))
                .setExpiration(new Date(ahora + tiempoExpiracion))
                .signWith(obtenerClave(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims obtenerClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(obtenerClave())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key obtenerClave() {
        return Keys.hmacShaKeyFor(claveSecreta.getBytes(StandardCharsets.UTF_8));
    }
}
