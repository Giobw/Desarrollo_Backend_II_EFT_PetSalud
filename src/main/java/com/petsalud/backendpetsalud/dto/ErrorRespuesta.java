package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Cuerpo uniforme de los errores de la API (401, 403, 400). Se usa para documentar las respuestas de error. */
@Schema(description = "Respuesta de error uniforme de la API")
public record ErrorRespuesta(
        @Schema(description = "Código de estado HTTP", example = "403") int status,
        @Schema(description = "Mensaje descriptivo del error", example = "Acceso denegado: no tienes permisos para este recurso") String mensaje) {
}
