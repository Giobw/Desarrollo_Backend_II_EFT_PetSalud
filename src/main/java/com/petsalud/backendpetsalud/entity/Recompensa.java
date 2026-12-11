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
@Table(name = "recompensas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Relation(collectionRelation = "recompensas", itemRelation = "recompensa")
@Schema(description = "Puntos de lealtad asignados a un cliente")
public class Recompensa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Puntos asignados", example = "100")
    private Integer puntos;

    @Schema(description = "Motivo de la recompensa", example = "Bienvenida al programa de lealtad")
    private String descripcion;

    @Schema(description = "Fecha de la recompensa", example = "2026-12-20T11:00:00")
    private LocalDateTime fecha;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    @Schema(description = "Cliente que recibe la recompensa (se indica en la ruta)", hidden = true)
    private Usuario usuario;
}
