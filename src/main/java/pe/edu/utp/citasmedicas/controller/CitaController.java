package pe.edu.utp.citasmedicas.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import pe.edu.utp.citasmedicas.dto.AgendarSolicitud;
import pe.edu.utp.citasmedicas.dto.AtenderSolicitud;
import pe.edu.utp.citasmedicas.dto.CancelarSolicitud;
import pe.edu.utp.citasmedicas.dto.CitaRespuesta;
import pe.edu.utp.citasmedicas.dto.DisponibilidadRespuesta;
import pe.edu.utp.citasmedicas.dto.ReprogramarSolicitud;
import pe.edu.utp.citasmedicas.model.EstadoCita;
import pe.edu.utp.citasmedicas.service.CitaService;

@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final CitaService servicioCita;

    public CitaController(CitaService servicioCita) {
        this.servicioCita = servicioCita;
    }

    @GetMapping("/disponibilidad")
    public ResponseEntity<DisponibilidadRespuesta> disponibilidad(
            @RequestParam Long medicoId,
            @RequestParam LocalDate fecha) {
        return ResponseEntity.ok(servicioCita.disponibilidad(medicoId, fecha));
    }

    @PostMapping
    public ResponseEntity<CitaRespuesta> agendar(@Valid @RequestBody AgendarSolicitud solicitud, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(servicioCita.agendar(idToken(principal), solicitud));
    }

    @PutMapping("/{id}/reprogramar")
    public ResponseEntity<CitaRespuesta> reprogramar(
            @PathVariable Long id,
            @Valid @RequestBody ReprogramarSolicitud solicitud,
            Principal principal) {
        return ResponseEntity.ok(servicioCita.reprogramar(idToken(principal), id, solicitud));
    }

    @GetMapping("/mias")
    public ResponseEntity<List<CitaRespuesta>> citasDelMedico(
            @RequestParam(required = false) LocalDate fecha,
            @RequestParam(required = false) EstadoCita estado,
            Principal principal) {
        return ResponseEntity.ok(servicioCita.citasDelMedico(idToken(principal), fecha, estado));
    }

    @GetMapping("/historial")
    public ResponseEntity<List<CitaRespuesta>> historial(Principal principal) {
        return ResponseEntity.ok(servicioCita.historialPaciente(idToken(principal)));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelar(
            @PathVariable Long id,
            @Valid @RequestBody CancelarSolicitud solicitud,
            Principal principal) {
        servicioCita.cancelar(idToken(principal), id, solicitud.motivo());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/no-asistio")
    public ResponseEntity<Void> marcarNoAsistio(@PathVariable Long id, Principal principal) {
        servicioCita.marcarNoAsistio(idToken(principal), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/atender")
    public ResponseEntity<CitaRespuesta> atender(
            @PathVariable Long id,
            @Valid @RequestBody AtenderSolicitud solicitud,
            Principal principal) {
        return ResponseEntity.ok(servicioCita.atender(idToken(principal), id, solicitud));
    }

    private Long idToken(Principal principal) {
        return Long.valueOf(principal.getName());
    }
}
