package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Resultado del envío de recordatorios de citas. */
@Schema(description = "Resultado del envío de recordatorios de citas")
public record RecordatoriosResponse(
        @Schema(description = "Ventana de tiempo revisada, en horas", example = "24") int horas,
        @Schema(description = "Notificaciones de recordatorio creadas", example = "3") int recordatoriosEnviados) {
}
