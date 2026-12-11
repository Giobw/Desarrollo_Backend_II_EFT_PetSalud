package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorRespuesta;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;

import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.hateoas.VentaModelAssembler;
import com.petsalud.backendpetsalud.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Registro de ventas de productos con descuento automático de stock. Cada venta enlaza a su cliente y a los productos vendidos.")
@SecurityRequirement(name = "bearerAuth")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private VentaModelAssembler ventaAssembler;

    @Operation(summary = "Registrar una venta",
            description = "Registra una venta de una unidad de cada producto indicado y descuenta el stock. Falla si la lista está vacía, si algún producto no existe o si alguno no tiene stock (en ese caso no se modifica ningún stock). El cuerpo es una lista de ids de productos, por ejemplo [1, 2].")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Venta registrada, con enlaces HATEOAS",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Venta con enlaces HATEOAS", value = """
{
  "id": 1,
  "fecha": "2026-12-20T11:00:00",
  "total": 5990,
  "usuario": {
    "id": 3,
    "email": "cliente@petsalud.cl",
    "nombre": "Camila",
    "apellido": "Cliente",
    "telefono": null,
    "direccion": null,
    "rol": "CLIENTE"
  },
  "productos": [
    {
      "id": 1,
      "nombre": "Collar antipulgas",
      "descripcion": "Collar para perros medianos",
      "precio": 5990,
      "stock": 10,
      "categoria": "Accesorios"
    }
  ],
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/ventas/1"
    },
    "ventas": {
      "href": "http://localhost:8080/api/ventas"
    },
    "cliente": {
      "href": "http://localhost:8080/api/usuarios/3"
    },
    "ventas-cliente": {
      "href": "http://localhost:8080/api/ventas/usuario/3"
    },
    "producto": {
      "href": "http://localhost:8080/api/productos/1"
    }
  }
}
"""))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o regla de negocio incumplida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"Debe seleccionar al menos un producto\"}"))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}")))
    })
    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<EntityModel<Venta>> realizarVenta(
            @Parameter(description = "Id del cliente que compra", example = "3") @RequestParam Long usuarioId,
            @RequestBody List<Long> productosIds) {
        Venta nuevaVenta = ventaService.realizarVenta(usuarioId, productosIds);
        EntityModel<Venta> modelo = ventaAssembler.toModel(nuevaVenta);
        return ResponseEntity.created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(modelo);
    }

    @Operation(summary = "Obtener una venta por id",
            description = "Devuelve una venta con enlaces a su cliente, a cada producto vendido y a las ventas del cliente. Solo personal de la clínica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Venta encontrada, con enlaces HATEOAS",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Venta con enlaces HATEOAS", value = """
{
  "id": 1,
  "fecha": "2026-12-20T11:00:00",
  "total": 5990,
  "usuario": {
    "id": 3,
    "email": "cliente@petsalud.cl",
    "nombre": "Camila",
    "apellido": "Cliente",
    "telefono": null,
    "direccion": null,
    "rol": "CLIENTE"
  },
  "productos": [
    {
      "id": 1,
      "nombre": "Collar antipulgas",
      "descripcion": "Collar para perros medianos",
      "precio": 5990,
      "stock": 10,
      "categoria": "Accesorios"
    }
  ],
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/ventas/1"
    },
    "ventas": {
      "href": "http://localhost:8080/api/ventas"
    },
    "cliente": {
      "href": "http://localhost:8080/api/usuarios/3"
    },
    "ventas-cliente": {
      "href": "http://localhost:8080/api/ventas/usuario/3"
    },
    "producto": {
      "href": "http://localhost:8080/api/productos/1"
    }
  }
}
"""))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}"))),
            @ApiResponse(responseCode = "404", description = "El recurso solicitado no existe", content = @Content)
    })
    @PreAuthorize("hasAnyRole('EMPLEADO','GERENTE')")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(
            @Parameter(description = "Id de la venta", example = "1") @PathVariable Long id) {
        return ventaService.obtenerVentaPorId(id)
                .map(ventaAssembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar las ventas de un cliente",
            description = "Devuelve las compras de un usuario. Un CLIENTE solo puede consultar las propias.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colección de ventas del cliente"),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('EMPLEADO','GERENTE') or @seguridad.esUsuario(authentication, #usuarioId)")
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarVentasPorUsuario(
            @Parameter(description = "Id del cliente", example = "3") @PathVariable Long usuarioId) {
        return ResponseEntity.ok(ventaAssembler.toCollectionModel(ventaService.listarVentasPorUsuario(usuarioId))
                .add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(usuarioId)).withSelfRel()));
    }

    @Operation(summary = "Listar todas las ventas",
            description = "Devuelve todas las ventas de la clínica. Solo el GERENTE.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colección de ventas (CollectionModel) con enlace self",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Colección con enlaces HATEOAS", value = """
{
  "_embedded": {
    "ventas": [
      {
        "id": 1,
        "fecha": "2026-12-20T11:00:00",
        "total": 5990,
        "usuario": {
          "id": 3,
          "email": "cliente@petsalud.cl",
          "nombre": "Camila",
          "apellido": "Cliente",
          "telefono": null,
          "direccion": null,
          "rol": "CLIENTE"
        },
        "productos": [
          {
            "id": 1,
            "nombre": "Collar antipulgas",
            "descripcion": "Collar para perros medianos",
            "precio": 5990,
            "stock": 10,
            "categoria": "Accesorios"
          }
        ],
        "_links": {
          "self": {
            "href": "http://localhost:8080/api/ventas/1"
          },
          "ventas": {
            "href": "http://localhost:8080/api/ventas"
          },
          "cliente": {
            "href": "http://localhost:8080/api/usuarios/3"
          },
          "ventas-cliente": {
            "href": "http://localhost:8080/api/ventas/usuario/3"
          },
          "producto": {
            "href": "http://localhost:8080/api/productos/1"
          }
        }
      }
    ]
  },
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/ventas"
    }
  }
}
"""))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasRole('GERENTE')")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarTodasLasVentas() {
        return ResponseEntity.ok(ventaAssembler.toCollectionModel(ventaService.listarTodasLasVentas())
                .add(linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withSelfRel()));
    }
}
