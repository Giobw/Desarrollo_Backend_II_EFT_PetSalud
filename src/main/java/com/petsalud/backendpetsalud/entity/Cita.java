package com.petsalud.backendpetsalud.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

@Entity
@Table(name = "citas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Relation(collectionRelation = "citas", itemRelation = "cita")
@Schema(description = "Cita veterinaria de una mascota con un veterinario")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Fecha y hora de la cita (ISO 8601); debe ser futura al agendar", example = "2026-12-20T10:30:00")
    private LocalDateTime fechaHora;

    @Schema(description = "Estado de la cita", example = "Agendada", allowableValues = {"Agendada", "Completada", "Cancelada"})
    private String estado;

    @Schema(description = "Motivo de la consulta", example = "Control anual y vacunación")
    private String motivo;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "mascota_id")
    @Schema(description = "Mascota atendida", accessMode = Schema.AccessMode.READ_ONLY)
    private Mascota mascota;

    @ManyToOne
    @JoinColumn(name = "veterinario_id")
    @Schema(description = "Veterinario (usuario con rol VETERINARIO)", accessMode = Schema.AccessMode.READ_ONLY)
    private Usuario veterinario;
}
