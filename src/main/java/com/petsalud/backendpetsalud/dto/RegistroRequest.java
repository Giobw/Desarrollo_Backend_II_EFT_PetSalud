package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Registro publico: no incluye rol; todo usuario auto-registrado es CLIENTE. */
@Schema(description = "Datos para registrar un nuevo cliente. El rol no se envía: siempre es CLIENTE.")
public record RegistroRequest(
        @Schema(description = "Correo (único)", example = "nuevo@correo.cl") @NotBlank @Email @Size(max = 120) String email,
        @Schema(description = "Contraseña de 8 a 72 caracteres", example = "Clave12345") @NotBlank @Size(min = 8, max = 72, message = "La contrasena debe tener entre 8 y 72 caracteres") String password,
        @Schema(description = "Nombre", example = "Camila") @NotBlank @Size(max = 60) String nombre,
        @Schema(description = "Apellido", example = "Soto") @NotBlank @Size(max = 60) String apellido,
        @Schema(description = "Teléfono", example = "+56912345678") @Size(max = 20) String telefono,
        @Schema(description = "Dirección", example = "Av. Providencia 1234, Santiago") @Size(max = 150) String direccion) {
}
