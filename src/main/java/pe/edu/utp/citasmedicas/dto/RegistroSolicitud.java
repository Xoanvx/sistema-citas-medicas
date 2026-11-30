package pe.edu.utp.citasmedicas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroSolicitud(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        String apellidos,
        String dni,
        String especialidad,
        String colegiatura,
        @NotBlank(message = "El correo es obligatorio") @Email(message = "El correo no es válido") String correo,
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*[0-9]).{8,}$", message = "La contraseña debe tener al menos una letra y un número")
        String contrasena) {
}
