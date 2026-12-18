package com.petsalud.backendpetsalud.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Sugerencia de pedido a proveedor para un producto con stock bajo. */
@Schema(description = "Producto con stock bajo y cantidad sugerida para pedir al proveedor")
public record ReposicionResponse(
        @Schema(description = "Identificador del producto", example = "1") Long productoId,
        @Schema(description = "Nombre del producto", example = "Alimento Royal Canin 3 kg") String nombre,
        @Schema(description = "Stock actual", example = "2") Integer stockActual,
        @Schema(description = "Unidades sugeridas para volver a la meta de stock", example = "18") Integer cantidadSugerida) {
}
