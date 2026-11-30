package pe.edu.utp.citasmedicas.service;

import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.utp.citasmedicas.dto.LoginRespuesta;
import pe.edu.utp.citasmedicas.dto.LoginSolicitud;
import pe.edu.utp.citasmedicas.dto.RegistroRespuesta;
import pe.edu.utp.citasmedicas.dto.RegistroSolicitud;
import pe.edu.utp.citasmedicas.excepcion.ExcepcionDominio;
import pe.edu.utp.citasmedicas.model.Medico;
import pe.edu.utp.citasmedicas.model.Paciente;
import pe.edu.utp.citasmedicas.repository.MedicoRepository;
import pe.edu.utp.citasmedicas.repository.PacienteRepository;
import pe.edu.utp.citasmedicas.security.JwtUtil;

@Service
public class AuthService {

    private static final String DOMINIO_MEDICO = "@medico.com";
    private static final String MENSAJE_LOGIN = "Correo o contraseña incorrectos";

    private final PacienteRepository repositorioPaciente;
    private final MedicoRepository repositorioMedico;
    private final PasswordEncoder codificador;
    private final JwtUtil utilJwt;

    public AuthService(PacienteRepository repositorioPaciente, MedicoRepository repositorioMedico,
            PasswordEncoder codificador, JwtUtil utilJwt) {
        this.repositorioPaciente = repositorioPaciente;
        this.repositorioMedico = repositorioMedico;
        this.codificador = codificador;
        this.utilJwt = utilJwt;
    }

    @Transactional
    public RegistroRespuesta registrar(RegistroSolicitud solicitud) {
        String correo = normalizar(solicitud.correo());
        boolean esMedico = correo.endsWith(DOMINIO_MEDICO);
        String nombre = solicitud.nombre().trim();
        String contrasena = solicitud.contrasena();

        if (nombre.isEmpty()) {
            throw new ExcepcionDominio(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }
        if (repositorioPaciente.existsByCorreo(correo) || repositorioMedico.existsByCorreo(correo)) {
            throw new ExcepcionDominio(HttpStatus.BAD_REQUEST, "El correo ya está registrado");
        }

        String hash = codificador.encode(contrasena);
        if (esMedico) {
            validarTexto(solicitud.especialidad(), "La especialidad es obligatoria");
            validarTexto(solicitud.colegiatura(), "La colegiatura es obligatoria");
            Medico medico = repositorioMedico.save(new Medico(
                    nombre,
                    solicitud.especialidad().trim(),
                    solicitud.colegiatura().trim(),
                    correo,
                    hash));
            return new RegistroRespuesta(medico.getId(), medico.getNombre(), medico.getCorreo(), "MEDICO");
        }

        validarTexto(solicitud.apellidos(), "Los apellidos son obligatorios");
        String dni = solicitud.dni() == null ? "" : solicitud.dni().trim();
        if (!dni.matches("\\d{8}")) {
            throw new ExcepcionDominio(HttpStatus.BAD_REQUEST, "El DNI debe tener 8 dígitos");
        }
        if (repositorioPaciente.existsByDni(dni)) {
            throw new ExcepcionDominio(HttpStatus.BAD_REQUEST, "El DNI ya está registrado");
        }
        Paciente paciente = repositorioPaciente.save(new Paciente(
                nombre,
                solicitud.apellidos().trim(),
                dni,
                correo,
                hash));
        return new RegistroRespuesta(paciente.getId(), paciente.getNombre(), paciente.getCorreo(), "PACIENTE");
    }

    @Transactional(readOnly = true)
    public LoginRespuesta iniciarSesion(LoginSolicitud solicitud) {
        String correo = normalizar(solicitud.correo());
        boolean esMedico = correo.endsWith(DOMINIO_MEDICO);

        if (esMedico) {
            Medico medico = repositorioMedico.findByCorreo(correo).orElse(null);
            if (medico == null || !codificador.matches(solicitud.contrasena(), medico.getContrasenaHash())) {
                throw new ExcepcionDominio(HttpStatus.UNAUTHORIZED, MENSAJE_LOGIN);
            }
            return new LoginRespuesta(utilJwt.generarToken(medico.getId(), "MEDICO"), medico.getNombre(), "MEDICO");
        }

        Paciente paciente = repositorioPaciente.findByCorreo(correo).orElse(null);
        if (paciente == null || !codificador.matches(solicitud.contrasena(), paciente.getContrasenaHash())) {
            throw new ExcepcionDominio(HttpStatus.UNAUTHORIZED, MENSAJE_LOGIN);
        }
        return new LoginRespuesta(utilJwt.generarToken(paciente.getId(), "PACIENTE"), paciente.getNombre(), "PACIENTE");
    }

    private void validarTexto(String valor, String mensaje) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ExcepcionDominio(HttpStatus.BAD_REQUEST, mensaje);
        }
    }

    private String normalizar(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase(Locale.ROOT);
    }
}
