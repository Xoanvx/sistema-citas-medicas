package pe.edu.utp.citasmedicas.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;

public record AgendarSolicitud(
        @NotNull(message = "El médico es obligatorio") Long medicoId,
        @NotNull(message = "La fecha es obligatoria") LocalDate fecha,
        @NotNull(message = "La hora es obligatoria") LocalTime hora) {
}
