package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Fila del reporte de productos más vendidos. */
@Schema(description = "Producto y cantidad de unidades vendidas")
public record ProductoVendidoResponse(
        @Schema(description = "Identificador del producto", example = "1") Long productoId,
        @Schema(description = "Nombre del producto", example = "Collar antipulgas") String nombre,
        @Schema(description = "Unidades vendidas en total", example = "12") Long unidadesVendidas) {
}
