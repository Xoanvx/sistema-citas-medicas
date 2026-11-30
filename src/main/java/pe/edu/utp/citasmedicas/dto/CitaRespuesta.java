package pe.edu.utp.citasmedicas.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import pe.edu.utp.citasmedicas.model.EstadoCita;

public record CitaRespuesta(
        Long id,
        LocalDate fecha,
        LocalTime hora,
        EstadoCita estado,
        Long medicoId,
        String nombreMedico,
        String especialidad,
        String nombrePaciente,
        String motivoCancelacion,
        ConsultaRespuesta consulta) {
}
