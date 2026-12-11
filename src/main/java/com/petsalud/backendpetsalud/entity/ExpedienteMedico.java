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
@Table(name = "expedientes_medicos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Relation(collectionRelation = "expedientes", itemRelation = "expediente")
@Schema(description = "Registro del expediente médico digital de una mascota")
public class ExpedienteMedico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Fecha del registro (la asigna el sistema)", example = "2026-12-20T10:45:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime fecha;

    @Schema(description = "Descripción de la atención (obligatoria)", example = "Control anual de rutina", requiredMode = Schema.RequiredMode.REQUIRED)
    private String descripcion;

    @Schema(description = "Diagnóstico (obligatorio)", example = "Buen estado general de salud", requiredMode = Schema.RequiredMode.REQUIRED)
    private String diagnostico;

    @Schema(description = "Tratamiento indicado", example = "Vacuna antirrábica anual")
    private String tratamiento;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "mascota_id")
    @Schema(description = "Mascota del expediente (se indica en el parámetro mascotaId)", hidden = true)
    private Mascota mascota;

    @ManyToOne
    @JoinColumn(name = "veterinario_id")
    @Schema(description = "Veterinario autor (se indica en el parámetro veterinarioId)", hidden = true)
    private Usuario veterinario;
}
