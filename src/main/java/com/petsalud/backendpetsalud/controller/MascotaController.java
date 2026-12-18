package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorRespuesta;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.hateoas.MascotaModelAssembler;
import com.petsalud.backendpetsalud.service.MascotaService;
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
@RequestMapping("/api/mascotas")
@Tag(name = "Mascotas", description = "Gestión de las mascotas y su relación con el propietario. Cada mascota enlaza a su propietario, sus citas y su expediente médico.")
@SecurityRequirement(name = "bearerAuth")
public class MascotaController {

    @Autowired
    private MascotaService mascotaService;

    @Autowired
    private MascotaModelAssembler mascotaAssembler;

    @Operation(summary = "Registrar una mascota",
            description = "Registra una mascota y la asigna a su propietario. Nombre y especie son obligatorios y la fecha de nacimiento no puede ser futura. Un CLIENTE solo puede registrar mascotas a su nombre.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Mascota creada, con enlaces HATEOAS",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Mascota con enlaces HATEOAS", value = """
{
  "id": 1,
  "nombre": "Luna",
  "especie": "Gato",
  "raza": "Siamés",
  "fechaNacimiento": "2022-05-10",
  "sexo": "Hembra",
  "propietario": {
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
      "href": "http://localhost:8080/api/mascotas/1"
    },
    "actualizar": {
      "href": "http://localhost:8080/api/mascotas/1"
    },
    "eliminar": {
      "href": "http://localhost:8080/api/mascotas/1"
    },
    "citas": {
      "href": "http://localhost:8080/api/citas/mascota/1"
    },
    "expedientes": {
      "href": "http://localhost:8080/api/expedientes/mascota/1"
    },
    "propietario": {
      "href": "http://localhost:8080/api/usuarios/3"
    },
    "mascotas-propietario": {
      "href": "http://localhost:8080/api/mascotas/propietario/3"
    }
  }
}
"""))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o regla de negocio incumplida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"El nombre de la mascota es obligatorio\"}"))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN') or @seguridad.esUsuario(authentication, #propietarioId)")
    @PostMapping("/propietario/{propietarioId}")
    public ResponseEntity<EntityModel<Mascota>> registrarMascota(
            @Parameter(description = "Id del propietario (usuario)", example = "3") @PathVariable Long propietarioId,
            @RequestBody Mascota mascota) {
        Mascota nuevaMascota = mascotaService.registrarMascota(mascota, propietarioId);
        EntityModel<Mascota> modelo = mascotaAssembler.toModel(nuevaMascota);
        return ResponseEntity.created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(modelo);
    }

    @Operation(summary = "Obtener una mascota por id",
            description = "Devuelve una mascota con enlaces a su propietario, sus citas y su expediente. Un CLIENTE solo puede consultar las suyas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota encontrada, con enlaces HATEOAS",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Mascota con enlaces HATEOAS", value = """
{
  "id": 1,
  "nombre": "Luna",
  "especie": "Gato",
  "raza": "Siamés",
  "fechaNacimiento": "2022-05-10",
  "sexo": "Hembra",
  "propietario": {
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
      "href": "http://localhost:8080/api/mascotas/1"
    },
    "actualizar": {
      "href": "http://localhost:8080/api/mascotas/1"
    },
    "eliminar": {
      "href": "http://localhost:8080/api/mascotas/1"
    },
    "citas": {
      "href": "http://localhost:8080/api/citas/mascota/1"
    },
    "expedientes": {
      "href": "http://localhost:8080/api/expedientes/mascota/1"
    },
    "propietario": {
      "href": "http://localhost:8080/api/usuarios/3"
    },
    "mascotas-propietario": {
      "href": "http://localhost:8080/api/mascotas/propietario/3"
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
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN') or @seguridad.esPropietarioMascota(authentication, #id)")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Mascota>> obtenerMascotaPorId(
            @Parameter(description = "Id de la mascota", example = "1") @PathVariable Long id) {
        return mascotaService.obtenerMascotaPorId(id)
                .map(mascotaAssembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar una mascota",
            description = "Actualiza nombre, especie, raza, fecha de nacimiento y sexo de la mascota.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mascota actualizada"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o regla de negocio incumplida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"El nombre de la mascota es obligatorio\"}"))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN') or @seguridad.esPropietarioMascota(authentication, #id)")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Mascota>> actualizarMascota(
            @Parameter(description = "Id de la mascota", example = "1") @PathVariable Long id,
            @RequestBody Mascota mascota) {
        Mascota mascotaActualizada = mascotaService.actualizarMascota(id, mascota);
        return ResponseEntity.ok(mascotaAssembler.toModel(mascotaActualizada));
    }

    @Operation(summary = "Eliminar una mascota",
            description = "Elimina la mascota junto con sus citas y su expediente.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Mascota eliminada", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN') or @seguridad.esPropietarioMascota(authentication, #id)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMascota(
            @Parameter(description = "Id de la mascota", example = "1") @PathVariable Long id) {
        mascotaService.eliminarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar las mascotas de un propietario",
            description = "Devuelve todas las mascotas de un usuario. Un CLIENTE solo puede consultar las propias.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colección de mascotas del propietario"),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN') or @seguridad.esUsuario(authentication, #propietarioId)")
    @GetMapping("/propietario/{propietarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Mascota>>> listarMascotasPorPropietario(
            @Parameter(description = "Id del propietario (usuario)", example = "3") @PathVariable Long propietarioId) {
        List<Mascota> mascotas = mascotaService.listarMascotasPorPropietario(propietarioId);
        return ResponseEntity.ok(mascotaAssembler.toCollectionModel(mascotas)
                .add(linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(propietarioId)).withSelfRel()));
    }
}
