package pe.edu.utp.citasmedicas.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.utp.citasmedicas.model.Cita;
import pe.edu.utp.citasmedicas.model.EstadoCita;

public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findByMedico_IdAndFechaAndEstadoOrderByHoraAsc(Long medicoId, java.time.LocalDate fecha, EstadoCita estado);

    List<Cita> findByMedico_IdAndFechaOrderByHoraAsc(Long medicoId, java.time.LocalDate fecha);

    List<Cita> findByPaciente_IdOrderByFechaDescHoraDesc(Long pacienteId);

    Optional<Cita> findByIdAndPaciente_Id(Long id, Long pacienteId);

    Optional<Cita> findByIdAndMedico_Id(Long id, Long medicoId);

    boolean existsByMedico_IdAndFechaAndHoraAndEstadoIn(Long medicoId, java.time.LocalDate fecha, java.time.LocalTime hora, Collection<EstadoCita> estados);

    boolean existsByMedico_IdAndFechaAndHoraAndEstadoInAndIdNot(Long medicoId, java.time.LocalDate fecha, java.time.LocalTime hora, Collection<EstadoCita> estados, Long id);

    boolean existsByPaciente_IdAndFechaAndHoraAndEstado(Long pacienteId, java.time.LocalDate fecha, java.time.LocalTime hora, EstadoCita estado);

    boolean existsByPaciente_IdAndFechaAndHoraAndEstadoAndIdNot(Long pacienteId, java.time.LocalDate fecha, java.time.LocalTime hora, EstadoCita estado, Long id);
}
