package com.petsalud.backendpetsalud.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.server.core.Relation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "ventas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Relation(collectionRelation = "ventas", itemRelation = "venta")
@Schema(description = "Venta de productos a un cliente")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Fecha de la venta (la asigna el sistema)", example = "2026-12-20T11:00:00", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime fecha;

    @Schema(description = "Total de la venta (suma de los precios)", example = "12980", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal total;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    @Schema(description = "Cliente que realizó la compra", accessMode = Schema.AccessMode.READ_ONLY)
    private Usuario usuario;

    @ManyToMany
    @JoinTable(
            name = "venta_productos",
            joinColumns = @JoinColumn(name = "venta_id"),
            inverseJoinColumns = @JoinColumn(name = "producto_id")
    )
    @Schema(description = "Productos vendidos", accessMode = Schema.AccessMode.READ_ONLY)
    private List<Producto> productos;
}
