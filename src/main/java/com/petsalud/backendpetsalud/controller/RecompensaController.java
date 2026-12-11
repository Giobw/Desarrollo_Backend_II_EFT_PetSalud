package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorRespuesta;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.hateoas.RecompensaModelAssembler;
import com.petsalud.backendpetsalud.service.RecompensaService;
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
@RequestMapping("/api/recompensas")
@Tag(name = "Recompensas", description = "Sistema de puntos de lealtad de los clientes. Cada recompensa enlaza al cliente que la recibió.")
@SecurityRequirement(name = "bearerAuth")
public class RecompensaController {

    @Autowired
    private RecompensaService recompensaService;

    @Autowired
    private RecompensaModelAssembler recompensaAssembler;

    @Operation(summary = "Agregar una recompensa",
            description = "Asigna puntos a un cliente. Solo personal de la clínica.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recompensa creada, con enlaces HATEOAS",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Recompensa con enlaces HATEOAS", value = """
{
  "id": 1,
  "puntos": 100,
  "descripcion": "Bienvenida al programa de lealtad",
  "fecha": "2026-12-20T11:00:00",
  "usuario": {
    "id": 3,
    "email": "cliente@petsalud.cl",
    "nombre": "Camila",
    "apellido": "Cliente",
    "telefono": null,
    "direccion": null,
    "rol": "CLIENTE"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/recompensas/1"
    },
    "eliminar": {
      "href": "http://localhost:8080/api/recompensas/1"
    },
    "usuario": {
      "href": "http://localhost:8080/api/usuarios/3"
    },
    "recompensas-usuario": {
      "href": "http://localhost:8080/api/recompensas/usuario/3"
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
    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(
            @Parameter(description = "Id del cliente", example = "3") @PathVariable Long usuarioId,
            @RequestBody Recompensa recompensa) {
        Recompensa nuevaRecompensa = recompensaService.agregarRecompensa(usuarioId, recompensa);
        EntityModel<Recompensa> modelo = recompensaAssembler.toModel(nuevaRecompensa);
        return ResponseEntity.created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(modelo);
    }

    @Operation(summary = "Obtener una recompensa por id",
            description = "Devuelve una recompensa con enlaces al cliente y a su historial de puntos. Solo personal de la clínica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recompensa encontrada, con enlaces HATEOAS",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Recompensa con enlaces HATEOAS", value = """
{
  "id": 1,
  "puntos": 100,
  "descripcion": "Bienvenida al programa de lealtad",
  "fecha": "2026-12-20T11:00:00",
  "usuario": {
    "id": 3,
    "email": "cliente@petsalud.cl",
    "nombre": "Camila",
    "apellido": "Cliente",
    "telefono": null,
    "direccion": null,
    "rol": "CLIENTE"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/recompensas/1"
    },
    "eliminar": {
      "href": "http://localhost:8080/api/recompensas/1"
    },
    "usuario": {
      "href": "http://localhost:8080/api/usuarios/3"
    },
    "recompensas-usuario": {
      "href": "http://localhost:8080/api/recompensas/usuario/3"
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
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(
            @Parameter(description = "Id de la recompensa", example = "1") @PathVariable Long id) {
        return recompensaService.obtenerRecompensaPorId(id)
                .map(recompensaAssembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar las recompensas de un cliente",
            description = "Devuelve el historial de puntos de un cliente. Un CLIENTE solo puede consultar el propio.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colección de recompensas del cliente"),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('EMPLEADO','GERENTE') or @seguridad.esUsuario(authentication, #usuarioId)")
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarRecompensasPorUsuario(
            @Parameter(description = "Id del cliente", example = "3") @PathVariable Long usuarioId) {
        return ResponseEntity.ok(recompensaAssembler.toCollectionModel(recompensaService.listarRecompensasPorUsuario(usuarioId))
                .add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(usuarioId)).withSelfRel()));
    }

    @Operation(summary = "Eliminar una recompensa",
            description = "Elimina una recompensa. Solo el GERENTE puede hacerlo.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Recompensa eliminada", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasRole('GERENTE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRecompensa(
            @Parameter(description = "Id de la recompensa", example = "1") @PathVariable Long id) {
        recompensaService.eliminarRecompensa(id);
        return ResponseEntity.noContent().build();
    }
}
