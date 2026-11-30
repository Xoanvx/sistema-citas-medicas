package pe.edu.utp.citasmedicas.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record DisponibilidadRespuesta(LocalDate fecha, List<LocalTime> horarios) {
}
