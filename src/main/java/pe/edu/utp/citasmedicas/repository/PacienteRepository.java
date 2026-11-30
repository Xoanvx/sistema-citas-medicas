package pe.edu.utp.citasmedicas.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.utp.citasmedicas.model.Paciente;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    Optional<Paciente> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    boolean existsByDni(String dni);
}
