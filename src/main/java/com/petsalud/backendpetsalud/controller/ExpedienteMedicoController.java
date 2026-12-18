package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorRespuesta;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.hateoas.ExpedienteMedicoModelAssembler;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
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
@RequestMapping("/api/expedientes")
@Tag(name = "Expedientes médicos", description = "Historial clínico digital de las mascotas: diagnósticos, tratamientos y observaciones. Cada registro enlaza a su mascota, a su veterinario y a las citas.")
@SecurityRequirement(name = "bearerAuth")
public class ExpedienteMedicoController {

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @Autowired
    private ExpedienteMedicoModelAssembler expedienteAssembler;

    private CollectionModel<EntityModel<ExpedienteMedico>> coleccion(List<ExpedienteMedico> registros, Link self) {
        return expedienteAssembler.toCollectionModel(registros).add(self);
    }

    @Operation(summary = "Agregar un registro al expediente",
            description = "Agrega un registro clínico a una mascota. Solo un veterinario (rol VETERINARIO) puede ser el autor; descripción y diagnóstico son obligatorios.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Registro creado, con enlaces HATEOAS",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Expediente con enlaces HATEOAS", value = """
{
  "id": 1,
  "fecha": "2026-12-20T10:45:00",
  "descripcion": "Control anual de rutina",
  "diagnostico": "Buen estado general de salud",
  "tratamiento": "Vacuna antirrábica anual",
  "mascota": {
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
    }
  },
  "veterinario": {
    "id": 2,
    "email": "veterinario@petsalud.cl",
    "nombre": "Esteban",
    "apellido": "Veterinario",
    "telefono": null,
    "direccion": null,
    "rol": "VETERINARIO"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/expedientes/1"
    },
    "expedientes": {
      "href": "http://localhost:8080/api/expedientes"
    },
    "mascota": {
      "href": "http://localhost:8080/api/mascotas/1"
    },
    "expedientes-mascota": {
      "href": "http://localhost:8080/api/expedientes/mascota/1"
    },
    "citas-mascota": {
      "href": "http://localhost:8080/api/citas/mascota/1"
    },
    "veterinario": {
      "href": "http://localhost:8080/api/usuarios/2"
    }
  }
}
"""))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o regla de negocio incumplida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"El diagnóstico del registro es obligatorio\"}"))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN')")
    @PostMapping
    public ResponseEntity<EntityModel<ExpedienteMedico>> agregarRegistro(
            @Parameter(description = "Id de la mascota", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "Id del veterinario autor (rol VETERINARIO)", example = "2") @RequestParam Long veterinarioId,
            @RequestBody ExpedienteMedico registro) {
        ExpedienteMedico nuevoRegistro = expedienteMedicoService.agregarRegistro(mascotaId, veterinarioId, registro);
        EntityModel<ExpedienteMedico> modelo = expedienteAssembler.toModel(nuevoRegistro);
        return ResponseEntity.created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(modelo);
    }

    @Operation(summary = "Listar todos los expedientes",
            description = "Devuelve todos los registros clínicos, cada uno con sus enlaces de navegación. Solo para personal de la clínica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colección de registros (CollectionModel) con enlace self",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Colección con enlaces HATEOAS", value = """
{
  "_embedded": {
    "expedientes": [
      {
        "id": 1,
        "fecha": "2026-12-20T10:45:00",
        "descripcion": "Control anual de rutina",
        "diagnostico": "Buen estado general de salud",
        "tratamiento": "Vacuna antirrábica anual",
        "mascota": {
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
          }
        },
        "veterinario": {
          "id": 2,
          "email": "veterinario@petsalud.cl",
          "nombre": "Esteban",
          "apellido": "Veterinario",
          "telefono": null,
          "direccion": null,
          "rol": "VETERINARIO"
        },
        "_links": {
          "self": {
            "href": "http://localhost:8080/api/expedientes/1"
          },
          "expedientes": {
            "href": "http://localhost:8080/api/expedientes"
          },
          "mascota": {
            "href": "http://localhost:8080/api/mascotas/1"
          },
          "expedientes-mascota": {
            "href": "http://localhost:8080/api/expedientes/mascota/1"
          },
          "citas-mascota": {
            "href": "http://localhost:8080/api/citas/mascota/1"
          },
          "veterinario": {
            "href": "http://localhost:8080/api/usuarios/2"
          }
        }
      }
    ]
  },
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/expedientes"
    }
  }
}
"""))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN')")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarTodosLosRegistros() {
        return ResponseEntity.ok(coleccion(expedienteMedicoService.listarTodosLosRegistros(),
                linkTo(methodOn(ExpedienteMedicoController.class).listarTodosLosRegistros()).withSelfRel()));
    }

    @Operation(summary = "Obtener un registro por id",
            description = "Devuelve un registro clínico con enlaces a su mascota, su veterinario y el historial de la mascota.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro encontrado, con enlaces HATEOAS",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Expediente con enlaces HATEOAS", value = """
{
  "id": 1,
  "fecha": "2026-12-20T10:45:00",
  "descripcion": "Control anual de rutina",
  "diagnostico": "Buen estado general de salud",
  "tratamiento": "Vacuna antirrábica anual",
  "mascota": {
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
    }
  },
  "veterinario": {
    "id": 2,
    "email": "veterinario@petsalud.cl",
    "nombre": "Esteban",
    "apellido": "Veterinario",
    "telefono": null,
    "direccion": null,
    "rol": "VETERINARIO"
  },
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/expedientes/1"
    },
    "expedientes": {
      "href": "http://localhost:8080/api/expedientes"
    },
    "mascota": {
      "href": "http://localhost:8080/api/mascotas/1"
    },
    "expedientes-mascota": {
      "href": "http://localhost:8080/api/expedientes/mascota/1"
    },
    "citas-mascota": {
      "href": "http://localhost:8080/api/citas/mascota/1"
    },
    "veterinario": {
      "href": "http://localhost:8080/api/usuarios/2"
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
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<ExpedienteMedico>> obtenerRegistroPorId(
            @Parameter(description = "Id del registro", example = "1") @PathVariable Long id) {
        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(expedienteAssembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar el historial de una mascota",
            description = "Devuelve los registros clínicos de una mascota. Un CLIENTE solo puede consultar los de sus mascotas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colección de registros de la mascota"),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN') or @seguridad.esPropietarioMascota(authentication, #mascotaId)")
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarRegistrosPorMascota(
            @Parameter(description = "Id de la mascota", example = "1") @PathVariable Long mascotaId) {
        return ResponseEntity.ok(coleccion(expedienteMedicoService.listarRegistrosPorMascota(mascotaId),
                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascotaId)).withSelfRel()));
    }

    @Operation(summary = "Eliminar un registro",
            description = "Elimina un registro clínico. Solo el ADMIN puede hacerlo.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Registro eliminado", content = @Content),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRegistro(
            @Parameter(description = "Id del registro", example = "1") @PathVariable Long id) {
        expedienteMedicoService.eliminarRegistro(id);
        return ResponseEntity.noContent().build();
    }
}
