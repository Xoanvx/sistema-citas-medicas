package pe.edu.utp.citasmedicas.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.utp.citasmedicas.config.ConfiguracionHorario;
import pe.edu.utp.citasmedicas.dto.AgendarSolicitud;
import pe.edu.utp.citasmedicas.dto.AtenderSolicitud;
import pe.edu.utp.citasmedicas.dto.CitaRespuesta;
import pe.edu.utp.citasmedicas.dto.ConsultaRespuesta;
import pe.edu.utp.citasmedicas.dto.DisponibilidadRespuesta;
import pe.edu.utp.citasmedicas.dto.MedicoResumen;
import pe.edu.utp.citasmedicas.dto.ReprogramarSolicitud;
import pe.edu.utp.citasmedicas.excepcion.ExcepcionDominio;
import pe.edu.utp.citasmedicas.model.Cita;
import pe.edu.utp.citasmedicas.model.Consulta;
import pe.edu.utp.citasmedicas.model.EstadoCita;
import pe.edu.utp.citasmedicas.model.Medico;
import pe.edu.utp.citasmedicas.model.Paciente;
import pe.edu.utp.citasmedicas.repository.CitaRepository;
import pe.edu.utp.citasmedicas.repository.ConsultaRepository;
import pe.edu.utp.citasmedicas.repository.MedicoRepository;
import pe.edu.utp.citasmedicas.repository.PacienteRepository;

@Service
public class CitaService {

    private static final List<EstadoCita> ESTADOS_OCUPADOS = List.of(EstadoCita.PROGRAMADA, EstadoCita.ATENDIDA);

    private final CitaRepository repositorioCita;
    private final ConsultaRepository repositorioConsulta;
    private final MedicoRepository repositorioMedico;
    private final PacienteRepository repositorioPaciente;
    private final ConfiguracionHorario configuracion;
    private final Clock reloj;

    public CitaService(CitaRepository repositorioCita, ConsultaRepository repositorioConsulta,
            MedicoRepository repositorioMedico, PacienteRepository repositorioPaciente,
            ConfiguracionHorario configuracion, Clock reloj) {
        this.repositorioCita = repositorioCita;
        this.repositorioConsulta = repositorioConsulta;
        this.repositorioMedico = repositorioMedico;
        this.repositorioPaciente = repositorioPaciente;
        this.configuracion = configuracion;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public List<MedicoResumen> listarMedicos() {
        return repositorioMedico.findAll().stream()
                .map(medico -> new MedicoResumen(medico.getId(), medico.getNombre(), medico.getEspecialidad()))
                .toList();
    }

    @Transactional(readOnly = true)
    public DisponibilidadRespuesta disponibilidad(Long medicoId, LocalDate fecha) {
        if (!repositorioMedico.existsById(medicoId)) {
            throw new ExcepcionDominio(HttpStatus.NOT_FOUND, "El médico no existe");
        }
        LocalDateTime ahora = LocalDateTime.now(reloj);
        configuracion.validarFecha(fecha, ahora.toLocalDate());

        Set<LocalTime> ocupados = repositorioCita.findByMedico_IdAndFechaOrderByHoraAsc(medicoId, fecha).stream()
                .filter(cita -> ESTADOS_OCUPADOS.contains(cita.getEstado()))
                .map(Cita::getHora)
                .collect(Collectors.toSet());

        List<LocalTime> libres = configuracion.horariosPosibles().stream()
                .filter(hora -> !ocupados.contains(hora))
                .filter(hora -> !configuracion.esHorarioPasado(fecha, hora, ahora.toLocalDate(), ahora.toLocalTime()))
                .toList();
        return new DisponibilidadRespuesta(fecha, libres);
    }

    @Transactional
    public CitaRespuesta agendar(Long pacienteId, AgendarSolicitud solicitud) {
        Medico medico = validarDisponibilidad(solicitud.medicoId(), pacienteId, solicitud.fecha(), solicitud.hora(), null);
        Paciente paciente = repositorioPaciente.getReferenceById(pacienteId);
        Cita cita = repositorioCita.saveAndFlush(new Cita(
                paciente,
                medico,
                solicitud.fecha(),
                solicitud.hora(),
                EstadoCita.PROGRAMADA));
        return mapear(cita);
    }

    @Transactional
    public CitaRespuesta reprogramar(Long pacienteId, Long citaId, ReprogramarSolicitud solicitud) {
        Cita cita = obtenerCitaPropiedad(citaId, pacienteId, false);
        if (cita.getEstado() != EstadoCita.PROGRAMADA) {
            throw new ExcepcionDominio(HttpStatus.CONFLICT, "Solo se puede reprogramar una cita PROGRAMADA");
        }
        validarDisponibilidad(cita.getMedico().getId(), pacienteId, solicitud.fecha(), solicitud.hora(), cita.getId());
        cita.setFecha(solicitud.fecha());
        cita.setHora(solicitud.hora());
        return mapear(repositorioCita.saveAndFlush(cita));
    }

    @Transactional(readOnly = true)
    public List<CitaRespuesta> citasDelMedico(Long medicoId, LocalDate fecha, EstadoCita estado) {
        LocalDate fechaFiltro = fecha == null ? LocalDate.now(reloj) : fecha;
        List<Cita> citas = estado == null
                ? repositorioCita.findByMedico_IdAndFechaOrderByHoraAsc(medicoId, fechaFiltro)
                : repositorioCita.findByMedico_IdAndFechaAndEstadoOrderByHoraAsc(medicoId, fechaFiltro, estado);
        return citas.stream().map(this::mapear).toList();
    }

    @Transactional(readOnly = true)
    public List<CitaRespuesta> historialPaciente(Long pacienteId) {
        return repositorioCita.findByPaciente_IdOrderByFechaDescHoraDesc(pacienteId).stream()
                .map(this::mapear)
                .toList();
    }

    @Transactional
    public void cancelar(Long medicoId, Long citaId, String motivo) {
        Cita cita = obtenerCitaProgramadaDelMedico(medicoId, citaId);
        cita.setEstado(EstadoCita.CANCELADA);
        cita.setMotivoCancelacion(motivo.trim());
    }

    @Transactional
    public void marcarNoAsistio(Long medicoId, Long citaId) {
        Cita cita = obtenerCitaProgramadaDelMedico(medicoId, citaId);
        cita.setEstado(EstadoCita.NO_ASISTIO);
    }

    @Transactional
    public CitaRespuesta atender(Long medicoId, Long citaId, AtenderSolicitud solicitud) {
        Cita cita = obtenerCitaProgramadaDelMedico(medicoId, citaId);
        if (repositorioConsulta.existsByCita_Id(citaId)) {
            throw new ExcepcionDominio(HttpStatus.CONFLICT, "La cita ya tiene una consulta registrada");
        }
        Consulta consulta = repositorioConsulta.saveAndFlush(new Consulta(
                cita,
                solicitud.diagnostico().trim(),
                solicitud.tratamiento() == null ? null : solicitud.tratamiento().trim()));
        cita.setConsulta(consulta);
        cita.setEstado(EstadoCita.ATENDIDA);
        return mapear(repositorioCita.saveAndFlush(cita));
    }

    private Medico validarDisponibilidad(Long medicoId, Long pacienteId, LocalDate fecha, LocalTime hora, Long idExcluido) {
        Medico medico = repositorioMedico.findByIdParaBloqueo(medicoId)
                .orElseThrow(() -> new ExcepcionDominio(HttpStatus.NOT_FOUND, "El médico no existe"));
        if (!repositorioPaciente.existsById(pacienteId)) {
            throw new ExcepcionDominio(HttpStatus.NOT_FOUND, "El paciente no existe");
        }
        LocalDateTime ahora = LocalDateTime.now(reloj);
        configuracion.validarFecha(fecha, ahora.toLocalDate());
        configuracion.validarHora(hora, fecha, ahora.toLocalDate(), ahora.toLocalTime());

        boolean medicoOcupado = idExcluido == null
                ? repositorioCita.existsByMedico_IdAndFechaAndHoraAndEstadoIn(medicoId, fecha, hora, ESTADOS_OCUPADOS)
                : repositorioCita.existsByMedico_IdAndFechaAndHoraAndEstadoInAndIdNot(medicoId, fecha, hora, ESTADOS_OCUPADOS, idExcluido);
        if (medicoOcupado) {
            throw new ExcepcionDominio(HttpStatus.CONFLICT, "El médico ya tiene una cita en ese horario");
        }
        boolean pacienteOcupado = idExcluido == null
                ? repositorioCita.existsByPaciente_IdAndFechaAndHoraAndEstado(pacienteId, fecha, hora, EstadoCita.PROGRAMADA)
                : repositorioCita.existsByPaciente_IdAndFechaAndHoraAndEstadoAndIdNot(pacienteId, fecha, hora, EstadoCita.PROGRAMADA, idExcluido);
        if (pacienteOcupado) {
            throw new ExcepcionDominio(HttpStatus.CONFLICT, "Usted ya tiene una cita programada en ese horario");
        }
        return medico;
    }

    private Cita obtenerCitaProgramadaDelMedico(Long medicoId, Long citaId) {
        Cita cita = obtenerCitaPropiedad(citaId, medicoId, true);
        if (cita.getEstado() != EstadoCita.PROGRAMADA) {
            throw new ExcepcionDominio(HttpStatus.CONFLICT, "La cita no está PROGRAMADA; no se permite cambiar su estado");
        }
        return cita;
    }

    private Cita obtenerCitaPropiedad(Long citaId, Long idPropietario, boolean esMedico) {
        Cita cita = repositorioCita.findById(citaId)
                .orElseThrow(() -> new ExcepcionDominio(HttpStatus.NOT_FOUND, "La cita no existe"));
        Long propietario = esMedico ? cita.getMedico().getId() : cita.getPaciente().getId();
        if (!propietario.equals(idPropietario)) {
            throw new ExcepcionDominio(HttpStatus.FORBIDDEN, "No tiene acceso a esta cita");
        }
        return cita;
    }

    private CitaRespuesta mapear(Cita cita) {
        Consulta consulta = cita.getConsulta();
        ConsultaRespuesta consultaRespuesta = consulta == null
                ? null
                : new ConsultaRespuesta(consulta.getId(), consulta.getDiagnostico(), consulta.getTratamiento());
        return new CitaRespuesta(
                cita.getId(),
                cita.getFecha(),
                cita.getHora(),
                cita.getEstado(),
                cita.getMedico().getId(),
                cita.getMedico().getNombre(),
                cita.getMedico().getEspecialidad(),
                cita.getPaciente().getNombre() + " " + cita.getPaciente().getApellidos(),
                cita.getMotivoCancelacion(),
                consultaRespuesta);
    }
}
