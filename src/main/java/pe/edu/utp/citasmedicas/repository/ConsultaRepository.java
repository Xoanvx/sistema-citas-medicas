package pe.edu.utp.citasmedicas.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.utp.citasmedicas.model.Consulta;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    boolean existsByCita_Id(Long citaId);

    Optional<Consulta> findByCita_Id(Long citaId);
}
