package pe.edu.utp.citasmedicas.config;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import pe.edu.utp.citasmedicas.excepcion.ExcepcionDominio;

@Component
public class ConfiguracionHorario {

    public static final LocalTime HORA_INICIO = LocalTime.of(9, 0);
    public static final LocalTime HORA_FIN = LocalTime.of(21, 30);
    public static final int DURACION_MINUTOS = 30;
    public static final ZoneId ZONA = ZoneId.of("America/Lima");

    public List<LocalTime> horariosPosibles() {
        List<LocalTime> horarios = new ArrayList<>();
        LocalTime actual = HORA_INICIO;
        while (actual.isBefore(HORA_FIN)) {
            horarios.add(actual);
            actual = actual.plusMinutes(DURACION_MINUTOS);
        }
        return horarios;
    }

    public void validarFecha(LocalDate fecha, LocalDate hoy) {
        if (fecha == null) {
            throw new ExcepcionDominio(HttpStatus.BAD_REQUEST, "La fecha es obligatoria");
        }
        if (fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new ExcepcionDominio(HttpStatus.BAD_REQUEST, "No se atiende los domingos");
        }
        LocalDate finDeMes = hoy.withDayOfMonth(hoy.lengthOfMonth());
        if (fecha.isBefore(hoy) || fecha.isAfter(finDeMes)) {
            throw new ExcepcionDominio(HttpStatus.BAD_REQUEST, "Solo se pueden agendar citas dentro del mes actual");
        }
    }

    public void validarHora(LocalTime hora, LocalDate fecha, LocalDate hoy, LocalTime ahora) {
        if (hora == null) {
            throw new ExcepcionDominio(HttpStatus.BAD_REQUEST, "La hora es obligatoria");
        }
        if (!horariosPosibles().contains(hora)) {
            throw new ExcepcionDominio(HttpStatus.BAD_REQUEST, "La hora debe ser un bloque válido de 30 minutos entre 9:00 y 21:30");
        }
        if (!fecha.isAfter(hoy) && hora.isBefore(ahora)) {
            throw new ExcepcionDominio(HttpStatus.BAD_REQUEST, "No se puede agendar en una fecha u hora pasada");
        }
    }

    public boolean esHorarioPasado(LocalDate fecha, LocalTime hora, LocalDate hoy, LocalTime ahora) {
        return fecha.isEqual(hoy) && !hora.isAfter(ahora);
    }
}
