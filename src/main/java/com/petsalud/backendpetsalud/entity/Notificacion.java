package com.petsalud.backendpetsalud.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Notificación personalizada para un usuario")
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Texto de la notificación", example = "Recuerda la vacuna de Luna el 20 de diciembre")
    private String mensaje;

    @Schema(description = "Tipo de notificación", example = "Recordatorio", allowableValues = {"Promoción", "Recordatorio", "Evento"})
    private String tipo; // Ejemplos: "Promoción", "Recordatorio", "Evento"

    @Schema(description = "Fecha de la notificación", example = "2026-12-20T09:00:00")
    private LocalDateTime fecha;

    @Schema(description = "Indica si el usuario ya la leyó", example = "false")
    private Boolean leida;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    @Schema(description = "Usuario destinatario (se indica en la ruta)", hidden = true)
    private Usuario usuario;
}
