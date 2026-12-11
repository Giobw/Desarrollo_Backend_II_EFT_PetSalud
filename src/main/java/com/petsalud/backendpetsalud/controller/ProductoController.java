package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorRespuesta;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.hateoas.ProductoModelAssembler;
import com.petsalud.backendpetsalud.service.ProductoService;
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
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Catálogo de productos para el cuidado y bienestar animal, con control de stock. Cada producto enlaza al catálogo y a su categoría.")
@SecurityRequirement(name = "bearerAuth")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private ProductoModelAssembler productoAssembler;

    private CollectionModel<EntityModel<Producto>> coleccion(List<Producto> productos, Link self) {
        return productoAssembler.toCollectionModel(productos).add(self);
    }

    @Operation(summary = "Agregar un producto",
            description = "Registra un producto en el catálogo. Solo personal de la clínica.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado. El encabezado Location apunta al recurso y la respuesta incluye enlaces HATEOAS",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Producto con enlaces HATEOAS", value = """
{
  "id": 1,
  "nombre": "Collar antipulgas",
  "descripcion": "Collar para perros medianos",
  "precio": 5990,
  "stock": 10,
  "categoria": "Accesorios",
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/productos/1"
    },
    "productos": {
      "href": "http://localhost:8080/api/productos"
    },
    "actualizar": {
      "href": "http://localhost:8080/api/productos/1"
    },
    "eliminar": {
      "href": "http://localhost:8080/api/productos/1"
    },
    "categoria": {
      "href": "http://localhost:8080/api/productos/categoria?categoria=Accesorios"
    }
  }
}
"""))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o regla de negocio incumplida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"Datos de entrada invalidos o regla de negocio incumplida\"}"))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('EMPLEADO','GERENTE')")
    @PostMapping
    public ResponseEntity<EntityModel<Producto>> agregarProducto(@RequestBody Producto producto) {
        Producto nuevoProducto = productoService.agregarProducto(producto);
        EntityModel<Producto> modelo = productoAssembler.toModel(nuevoProducto);
        return ResponseEntity.created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(modelo);
    }

    @Operation(summary = "Obtener un producto por id",
            description = "Devuelve un producto con enlaces al catálogo, a su categoría y a las acciones de actualizar y eliminar.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado, con enlaces HATEOAS",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Producto con enlaces HATEOAS", value = """
{
  "id": 1,
  "nombre": "Collar antipulgas",
  "descripcion": "Collar para perros medianos",
  "precio": 5990,
  "stock": 10,
  "categoria": "Accesorios",
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/productos/1"
    },
    "productos": {
      "href": "http://localhost:8080/api/productos"
    },
    "actualizar": {
      "href": "http://localhost:8080/api/productos/1"
    },
    "eliminar": {
      "href": "http://localhost:8080/api/productos/1"
    },
    "categoria": {
      "href": "http://localhost:8080/api/productos/categoria?categoria=Accesorios"
    }
  }
}
"""))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "404", description = "El recurso solicitado no existe", content = @Content)
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(
            @Parameter(description = "Id del producto", example = "1") @PathVariable Long id) {
        return productoService.obtenerProductoPorId(id)
                .map(productoAssembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar un producto",
            description = "Actualiza los datos y el stock de un producto. Solo personal de la clínica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o regla de negocio incumplida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"Datos de entrada invalidos o regla de negocio incumplida\"}"))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('EMPLEADO','GERENTE')")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(
            @Parameter(description = "Id del producto", example = "1") @PathVariable Long id,
            @RequestBody Producto producto) {
        Producto productoActualizado = productoService.actualizarProducto(id, producto);
        return ResponseEntity.ok(productoAssembler.toModel(productoActualizado));
    }

    @Operation(summary = "Eliminar un producto",
            description = "Elimina un producto del catálogo. Solo el GERENTE puede hacerlo.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasRole('GERENTE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(
            @Parameter(description = "Id del producto", example = "1") @PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar el catálogo",
            description = "Devuelve todos los productos, cada uno con sus enlaces.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colección de productos (CollectionModel) con enlace self",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Colección con enlaces HATEOAS", value = """
{
  "_embedded": {
    "productos": [
      {
        "id": 1,
        "nombre": "Collar antipulgas",
        "descripcion": "Collar para perros medianos",
        "precio": 5990,
        "stock": 10,
        "categoria": "Accesorios",
        "_links": {
          "self": {
            "href": "http://localhost:8080/api/productos/1"
          },
          "productos": {
            "href": "http://localhost:8080/api/productos"
          },
          "actualizar": {
            "href": "http://localhost:8080/api/productos/1"
          },
          "eliminar": {
            "href": "http://localhost:8080/api/productos/1"
          },
          "categoria": {
            "href": "http://localhost:8080/api/productos/categoria?categoria=Accesorios"
          }
        }
      }
    ]
  },
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/productos"
    }
  }
}
"""))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}")))
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductos() {
        return ResponseEntity.ok(coleccion(productoService.listarProductos(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel()));
    }

    @Operation(summary = "Listar productos por categoría",
            description = "Devuelve los productos de una categoría.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colección de productos de la categoría"),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}")))
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/categoria")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosPorCategoria(
            @Parameter(description = "Nombre de la categoría", example = "Accesorios") @RequestParam String categoria) {
        return ResponseEntity.ok(coleccion(productoService.listarProductosPorCategoria(categoria),
                linkTo(methodOn(ProductoController.class).listarProductosPorCategoria(categoria)).withSelfRel()));
    }

    @Operation(summary = "Listar productos con stock bajo",
            description = "Devuelve los productos cuyo stock es menor o igual a la cantidad indicada. Solo personal de la clínica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colección de productos con stock bajo"),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('EMPLEADO','GERENTE')")
    @GetMapping("/stock-bajo")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosConStockBajo(
            @Parameter(description = "Umbral de stock", example = "5") @RequestParam Integer cantidad) {
        return ResponseEntity.ok(coleccion(productoService.listarProductosConStockBajo(cantidad),
                linkTo(methodOn(ProductoController.class).listarProductosConStockBajo(cantidad)).withSelfRel()));
    }
}
