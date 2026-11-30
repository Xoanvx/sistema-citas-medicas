package pe.edu.utp.citasmedicas.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pe.edu.utp.citasmedicas.dto.MedicoResumen;
import pe.edu.utp.citasmedicas.service.CitaService;

@RestController
@RequestMapping("/api/medicos")
public class MedicoController {

    private final CitaService servicioCita;

    public MedicoController(CitaService servicioCita) {
        this.servicioCita = servicioCita;
    }

    @GetMapping
    public ResponseEntity<List<MedicoResumen>> listar() {
        return ResponseEntity.ok(servicioCita.listarMedicos());
    }
}
