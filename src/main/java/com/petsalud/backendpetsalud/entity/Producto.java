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

@Entity
@Table(name = "productos")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Relation(collectionRelation = "productos", itemRelation = "producto")
@Schema(description = "Producto del catálogo para el cuidado y bienestar animal")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Nombre del producto", example = "Collar antipulgas", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @Schema(description = "Descripción", example = "Collar antipulgas para perros medianos")
    private String descripcion;

    @Schema(description = "Precio en pesos chilenos", example = "5990")
    private BigDecimal precio;

    @Schema(description = "Unidades disponibles en stock", example = "10")
    private Integer stock;

    @Schema(description = "Categoría", example = "Accesorios")
    private String categoria;
}
