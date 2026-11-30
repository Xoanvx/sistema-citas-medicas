package pe.edu.utp.citasmedicas.dto;

import jakarta.validation.constraints.NotBlank;

public record AtenderSolicitud(
        @NotBlank(message = "El diagnóstico es obligatorio") String diagnostico,
        String tratamiento) {
}
