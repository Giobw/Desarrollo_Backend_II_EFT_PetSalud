package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorRespuesta;
import com.petsalud.backendpetsalud.dto.ProductoVendidoResponse;
import com.petsalud.backendpetsalud.dto.ReposicionResponse;
import com.petsalud.backendpetsalud.service.ProductoService;
import com.petsalud.backendpetsalud.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Reportes de gestión para la administración de la clínica: demanda de productos
 * y sugerencias de reposición de inventario.
 */
@RestController
@RequestMapping("/api/reportes")
@Tag(name = "Reportes", description = "Reportes de gestión: productos más demandados y sugerencia de pedidos a proveedores. Solo ADMIN.")
@SecurityRequirement(name = "bearerAuth")
public class ReporteController {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private ProductoService productoService;

    @Operation(summary = "Productos más vendidos",
            description = "Devuelve los productos ordenados por unidades vendidas, de mayor a menor. El parámetro limite indica cuántos productos devolver (por defecto 5). Solo ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reporte generado",
                    content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ProductoVendidoResponse.class)),
                            examples = @ExampleObject(name = "Reporte", value = "[{\"productoId\": 1, \"nombre\": \"Collar antipulgas\", \"unidadesVendidas\": 12}, {\"productoId\": 3, \"nombre\": \"Shampoo canino\", \"unidadesVendidas\": 7}]"))),
            @ApiResponse(responseCode = "400", description = "Parámetro inválido", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"El límite del reporte debe ser mayor que cero\"}"))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/productos-mas-vendidos")
    public ResponseEntity<List<ProductoVendidoResponse>> productosMasVendidos(
            @Parameter(description = "Cantidad máxima de productos a devolver", example = "5")
            @RequestParam(defaultValue = "5") int limite) {
        return ResponseEntity.ok(ventaService.productosMasVendidos(limite));
    }

    @Operation(summary = "Reposición sugerida de inventario",
            description = "Lista los productos con stock menor al umbral y calcula cuántas unidades pedir al proveedor para alcanzar la meta de stock. Solo ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sugerencia generada",
                    content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = ReposicionResponse.class)),
                            examples = @ExampleObject(name = "Reposición", value = "[{\"productoId\": 2, \"nombre\": \"Alimento Royal Canin 3 kg\", \"stockActual\": 2, \"cantidadSugerida\": 18}]"))),
            @ApiResponse(responseCode = "400", description = "Parámetro inválido", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"La meta de stock debe ser mayor que el umbral\"}"))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/reposicion-sugerida")
    public ResponseEntity<List<ReposicionResponse>> reposicionSugerida(
            @Parameter(description = "Se sugiere reponer los productos con stock menor a este valor", example = "5")
            @RequestParam(defaultValue = "5") int umbral,
            @Parameter(description = "Stock objetivo al que se quiere volver", example = "20")
            @RequestParam(defaultValue = "20") int meta) {
        return ResponseEntity.ok(productoService.sugerirReposicion(umbral, meta));
    }
}
