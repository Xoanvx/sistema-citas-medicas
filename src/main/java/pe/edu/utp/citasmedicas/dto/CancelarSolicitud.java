package pe.edu.utp.citasmedicas.dto;

import jakarta.validation.constraints.NotBlank;

public record CancelarSolicitud(@NotBlank(message = "El motivo es obligatorio") String motivo) {
}
