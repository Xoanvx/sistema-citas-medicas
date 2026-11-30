package pe.edu.utp.citasmedicas;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import pe.edu.utp.citasmedicas.model.Cita;
import pe.edu.utp.citasmedicas.model.EstadoCita;
import pe.edu.utp.citasmedicas.model.Medico;
import pe.edu.utp.citasmedicas.model.Paciente;
import pe.edu.utp.citasmedicas.repository.CitaRepository;
import pe.edu.utp.citasmedicas.repository.ConsultaRepository;
import pe.edu.utp.citasmedicas.repository.MedicoRepository;
import pe.edu.utp.citasmedicas.repository.PacienteRepository;
import pe.edu.utp.citasmedicas.security.JwtUtil;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProcesosNegocioTest {

    private static final LocalDate HOY = LocalDate.of(2026, 6, 15);
    private static final LocalTime AHORA = LocalTime.of(10, 0);
    private static final String CLAVE = "Clave1234";

    @TestConfiguration
    static class RelojPrueba {
        @Bean
        @Primary
        Clock relojFijo() {
            return Clock.fixed(LocalDateTime.of(HOY, AHORA).atZone(ZoneId.of("America/Lima")).toInstant(),
                    ZoneId.of("America/Lima"));
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CitaRepository repositorioCita;

    @Autowired
    private ConsultaRepository repositorioConsulta;

    @Autowired
    private MedicoRepository repositorioMedico;

    @Autowired
    private PacienteRepository repositorioPaciente;

    @Autowired
    private PasswordEncoder codificador;

    @Autowired
    private JwtUtil utilJwt;

    private final AtomicInteger contador = new AtomicInteger();

    @BeforeEach
    void limpiar() {
        repositorioConsulta.deleteAll();
        repositorioCita.deleteAll();
        repositorioPaciente.deleteAll();
        repositorioMedico.deleteAll();
    }

    @Test
    void registroAsignaRolSegunDominioDelCorreo() throws Exception {
        MvcResult medico = mockMvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nombre":"Ana","especialidad":"Cardiología","colegiatura":"C-123",
                         "correo":"ANA@MEDICO.COM","contrasena":"Clave1234"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("MEDICO"))
                .andExpect(jsonPath("$.correo").value("ana@medico.com"))
                .andReturn();

        MvcResult paciente = mockMvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nombre":"Luis","apellidos":"Pérez","dni":"12345678",
                         "correo":"LUIS@Test.COM","contrasena":"Clave1234"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("PACIENTE"))
                .andExpect(jsonPath("$.correo").value("luis@test.com"))
                .andReturn();

        sinClave(medico);
        sinClave(paciente);
        org.junit.jupiter.api.Assertions.assertTrue(repositorioMedico.existsByCorreo("ana@medico.com"));
        org.junit.jupiter.api.Assertions.assertTrue(repositorioPaciente.existsByCorreo("luis@test.com"));
    }

    @Test
    void loginCorrectoYIncorrecto() throws Exception {
        crearPaciente("login@test.com", "11111111");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"correo":"login@test.com","contrasena":"Clave1234"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("PACIENTE"))
                .andExpect(jsonPath("$.nombre").value("Paciente"))
                .andExpect(jsonPath("$.token").isNotEmpty());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"correo":"login@test.com","contrasena":"Clave9999"}
                        """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Correo o contraseña incorrectos"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"correo":"nadie@medico.com","contrasena":"Clave1234"}
                        """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Correo o contraseña incorrectos"));
    }

    @Test
    void contrasenaNuncaSeExpone() throws Exception {
        MvcResult registro = mockMvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nombre":"Sofia","apellidos":"Ruiz","dni":"22222222",
                         "correo":"sofia@test.com","contrasena":"Clave1234"}
                        """))
                .andExpect(status().isCreated())
                .andReturn();
        sinClave(registro);

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"correo":"sofia@test.com","contrasena":"Clave1234"}
                        """))
                .andExpect(status().isOk())
                .andReturn();
        sinClave(login);
    }

    @Test
    void agendarCon21EsValidoY21Con30EsInvalido() throws Exception {
        Medico medico = crearMedico("cita@medico.com");
        Paciente paciente = crearPaciente("cita@test.com", "33333333");

        mockMvc.perform(post("/api/citas")
                .header("Authorization", token(paciente.getId(), "PACIENTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoAgendar(medico.getId(), HOY, "21:00:00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PROGRAMADA"))
                .andExpect(jsonPath("$.nombreMedico").value("Médico"));

        mockMvc.perform(post("/api/citas")
                .header("Authorization", token(paciente.getId(), "PACIENTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoAgendar(medico.getId(), HOY, "21:30:00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void choqueDeHorarioDevuelve409() throws Exception {
        Medico medico = crearMedico("choque@medico.com");
        Paciente primero = crearPaciente("uno@test.com", "44444444");
        Paciente segundo = crearPaciente("dos@test.com", "55555555");

        mockMvc.perform(post("/api/citas")
                .header("Authorization", token(primero.getId(), "PACIENTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoAgendar(medico.getId(), HOY, "10:30:00")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/citas")
                .header("Authorization", token(segundo.getId(), "PACIENTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoAgendar(medico.getId(), HOY, "10:30:00")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("El médico ya tiene una cita en ese horario"));

        mockMvc.perform(post("/api/citas")
                .header("Authorization", token(primero.getId(), "PACIENTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoAgendar(medico.getId(), HOY, "11:00:00")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/citas")
                .header("Authorization", token(primero.getId(), "PACIENTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoAgendar(medico.getId(), HOY, "11:30:00")))
                .andExpect(status().isCreated());
    }

    @Test
    void domingoFueraDeMesYFechaPasadaDevuelven400() throws Exception {
        Medico medico = crearMedico("fechas@medico.com");
        Paciente paciente = crearPaciente("fechas@test.com", "66666666");

        mockMvc.perform(post("/api/citas")
                .header("Authorization", token(paciente.getId(), "PACIENTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoAgendar(medico.getId(), LocalDate.of(2026, 6, 21), "10:30:00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("No se atiende los domingos"));

        mockMvc.perform(post("/api/citas")
                .header("Authorization", token(paciente.getId(), "PACIENTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoAgendar(medico.getId(), LocalDate.of(2026, 7, 1), "10:30:00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Solo se pueden agendar citas dentro del mes actual"));

        mockMvc.perform(post("/api/citas")
                .header("Authorization", token(paciente.getId(), "PACIENTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoAgendar(medico.getId(), LocalDate.of(2026, 6, 12), "10:30:00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Solo se pueden agendar citas dentro del mes actual"));
    }

    @Test
    void disponibilidadExcluyeOcupadosYPasados() throws Exception {
        Medico medico = crearMedico("disp@medico.com");
        Paciente paciente = crearPaciente("disp@test.com", "77777777");
        repositorioCita.save(new Cita(paciente, medico, HOY, LocalTime.of(10, 0), EstadoCita.PROGRAMADA));

        mockMvc.perform(get("/api/citas/disponibilidad")
                .param("medicoId", medico.getId().toString())
                .param("fecha", HOY.toString())
                .header("Authorization", token(paciente.getId(), "PACIENTE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horarios[0]").value("10:30:00"))
                .andExpect(jsonPath("$.horarios[?(@ == '09:00:00')]").doesNotExist())
                .andExpect(jsonPath("$.horarios[?(@ == '10:00:00')]").doesNotExist())
                .andExpect(jsonPath("$.horarios[?(@ == '21:00:00')]").exists());
    }

    @Test
    void reprogramacionExcluyeLaPropriaCita() throws Exception {
        Medico medico = crearMedico("repro@medico.com");
        Paciente paciente = crearPaciente("repro@test.com", "88888888");
        Cita cita = repositorioCita.save(new Cita(paciente, medico, HOY, LocalTime.of(11, 0), EstadoCita.PROGRAMADA));

        mockMvc.perform(put("/api/citas/" + cita.getId() + "/reprogramar")
                .header("Authorization", token(paciente.getId(), "PACIENTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fecha":"2026-06-16","hora":"15:30:00"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hora").value("15:30:00"));
    }

    @Test
    void transicionesInvalidasDevuelven409() throws Exception {
        Medico medico = crearMedico("estado@medico.com");
        Paciente paciente = crearPaciente("estado@test.com", "99999999");
        Cita cita = repositorioCita.save(new Cita(paciente, medico, HOY, LocalTime.of(12, 0), EstadoCita.PROGRAMADA));
        String token = token(medico.getId(), "MEDICO");

        mockMvc.perform(post("/api/citas/" + cita.getId() + "/cancelar")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"motivo":"Emergencia del médico"}
                        """))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/citas/" + cita.getId() + "/no-asistio")
                .header("Authorization", token))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/citas/" + cita.getId() + "/atender")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"diagnostico":"Resfriado"}
                        """))
                .andExpect(status().isConflict());

        org.junit.jupiter.api.Assertions.assertEquals(
                EstadoCita.CANCELADA, repositorioCita.findById(cita.getId()).orElseThrow().getEstado());
    }

    @Test
    void atenderCreaConsultaYRechazaSegunda() throws Exception {
        Medico medico = crearMedico("consulta@medico.com");
        Paciente paciente = crearPaciente("consulta@test.com", "12121212");
        Cita cita = repositorioCita.save(new Cita(paciente, medico, HOY, LocalTime.of(13, 0), EstadoCita.PROGRAMADA));
        String token = token(medico.getId(), "MEDICO");

        mockMvc.perform(post("/api/citas/" + cita.getId() + "/atender")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"diagnostico":"Migraña","tratamiento":"Reposo"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ATENDIDA"))
                .andExpect(jsonPath("$.consulta.diagnostico").value("Migraña"));

        mockMvc.perform(post("/api/citas/" + cita.getId() + "/atender")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"diagnostico":"Otro diagnóstico"}
                        """))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/citas/historial")
                .header("Authorization", token(paciente.getId(), "PACIENTE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("ATENDIDA"))
                .andExpect(jsonPath("$[0].consulta.tratamiento").value("Reposo"));

        org.junit.jupiter.api.Assertions.assertEquals(1, repositorioConsulta.count());
    }

    @Test
    void accesoDenegadoACitasAjenasYEndpointsDeOtroRol() throws Exception {
        Medico medico = crearMedico("dueno@medico.com");
        Medico otroMedico = crearMedico("otro@medico.com");
        Paciente paciente = crearPaciente("dueno@test.com", "13131313");
        Paciente otroPaciente = crearPaciente("otro@test.com", "14141414");
        Cita cita = repositorioCita.save(new Cita(paciente, medico, HOY, LocalTime.of(14, 0), EstadoCita.PROGRAMADA));

        mockMvc.perform(put("/api/citas/" + cita.getId() + "/reprogramar")
                .header("Authorization", token(otroPaciente.getId(), "PACIENTE"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fecha":"2026-06-16","hora":"15:00:00"}
                        """))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/citas/" + cita.getId() + "/cancelar")
                .header("Authorization", token(otroMedico.getId(), "MEDICO"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"motivo":"No corresponde"}
                        """))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/medicos")
                .header("Authorization", token(medico.getId(), "MEDICO")))
                .andExpect(status().isForbidden());
    }

    @Test
    void tokenInvalidoYObligatorioDevuelven401() throws Exception {
        mockMvc.perform(get("/api/citas/historial")
                .header("Authorization", "Bearer token.invalido"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Token inválido o vencido"));

        mockMvc.perform(get("/api/citas/historial"))
                .andExpect(status().isUnauthorized());
    }

    private Medico crearMedico(String correo) {
        return repositorioMedico.save(new Medico(
                "Médico",
                "General",
                "C-" + contador.incrementAndGet(),
                correo,
                codificador.encode(CLAVE)));
    }

    private Paciente crearPaciente(String correo, String dni) {
        return repositorioPaciente.save(new Paciente(
                "Paciente",
                "Prueba",
                dni,
                correo,
                codificador.encode(CLAVE)));
    }

    private String token(Long id, String rol) {
        return "Bearer " + utilJwt.generarToken(id, rol);
    }

    private String cuerpoAgendar(Long medicoId, LocalDate fecha, String hora) {
        return """
                {"medicoId": %d, "fecha": "%s", "hora": "%s"}
                """.formatted(medicoId, fecha, hora);
    }

    private void sinClave(MvcResult resultado) throws Exception {
        String contenido = resultado.getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertFalse(contenido.contains(CLAVE));
        org.junit.jupiter.api.Assertions.assertFalse(contenido.contains("$2a$"));
        org.junit.jupiter.api.Assertions.assertFalse(contenido.toLowerCase().contains("contrasena"));
        org.junit.jupiter.api.Assertions.assertFalse(contenido.toLowerCase().contains("password"));
    }
}
