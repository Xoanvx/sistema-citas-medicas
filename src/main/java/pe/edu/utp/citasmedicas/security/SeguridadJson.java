package pe.edu.utp.citasmedicas.security;

import java.io.IOException;
import java.util.Map;

import org.springframework.http.MediaType;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletResponse;

public final class SeguridadJson {

    private static final ObjectMapper MAPEADOR = new ObjectMapper();

    private SeguridadJson() {
    }

    public static void escribir(HttpServletResponse respuesta, int estado, String mensaje) throws IOException {
        respuesta.setStatus(estado);
        respuesta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        respuesta.setCharacterEncoding("UTF-8");
        MAPEADOR.writeValue(respuesta.getOutputStream(), Map.of("mensaje", mensaje));
    }
}
