package pe.edu.utp.citasmedicas.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import pe.edu.utp.citasmedicas.dto.LoginRespuesta;
import pe.edu.utp.citasmedicas.dto.LoginSolicitud;
import pe.edu.utp.citasmedicas.dto.RegistroRespuesta;
import pe.edu.utp.citasmedicas.dto.RegistroSolicitud;
import pe.edu.utp.citasmedicas.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService servicioAuth;

    public AuthController(AuthService servicioAuth) {
        this.servicioAuth = servicioAuth;
    }

    @PostMapping("/registro")
    public ResponseEntity<RegistroRespuesta> registrar(@Valid @RequestBody RegistroSolicitud solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicioAuth.registrar(solicitud));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginRespuesta> iniciarSesion(@Valid @RequestBody LoginSolicitud solicitud) {
        return ResponseEntity.ok(servicioAuth.iniciarSesion(solicitud));
    }
}
