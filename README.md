# sistema-citas-medicas

Sistema web para gestionar citas médicas, consultas e historial clínico. Backend con Spring Boot 3.3.3, Java 21, Gradle, JPA y PostgreSQL (Neon); frontend con Angular 21, Bootstrap 5 y JWT.

## Procesos de negocio

1. **Agendar cita**: el paciente elige médico, día del mes actual y un bloque libre de 30 minutos entre las 9:00 y las 21:30 (zona America/Lima). Valida domingos, fechas pasadas, choques de horario y permite reprogramar citas propias.
2. **Ciclo de vida de la cita**: el médico dueño puede cancelar (con motivo), marcar "No asistió" o atender; los estados finales no cambian.
3. **Atención e historial clínico**: al atender se registra diagnóstico y tratamiento en una sola transacción; el paciente consulta su historial con el detalle de cada consulta.

El registro crea médicos cuando el correo termina en `@medico.com` y pacientes en cualquier otro caso. El acceso usa contraseña y JWT.

## Ejecutar en PowerShell

Backend (crea/actualiza las tablas en Neon al arrancar):

```powershell
.\gradlew.bat bootRun
```

Pruebas del backend (H2, perfil `test`, sin conexión a Neon):

```powershell
.\gradlew.bat test
```

Frontend (proxy de `/api` hacia `http://localhost:8080`):

```powershell
cd frontend
npm install
npm start
```

La interfaz queda disponible en `http://localhost:4200`.
