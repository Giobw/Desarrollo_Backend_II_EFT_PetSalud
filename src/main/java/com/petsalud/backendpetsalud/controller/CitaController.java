package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorRespuesta;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.hateoas.CitaModelAssembler;
import com.petsalud.backendpetsalud.service.CitaService;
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
import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/citas")
@Tag(name = "Citas", description = "Agendamiento y seguimiento de citas veterinarias. Cada cita enlaza a su mascota, a su veterinario y al expediente médico.")
@SecurityRequirement(name = "bearerAuth")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @Autowired
    private CitaModelAssembler citaAssembler;

    private CollectionModel<EntityModel<Cita>> coleccion(List<Cita> citas, Link self) {
        return citaAssembler.toCollectionModel(citas).add(self);
    }

    @Operation(summary = "Agendar una cita",
            description = "Crea una cita en estado Agendada para una mascota y un veterinario (usuario con rol VETERINARIO). Valida que la fecha sea futura, que el motivo no esté vacío y que el veterinario no tenga otra cita agendada a la misma hora. Un CLIENTE solo puede agendar para sus propias mascotas.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cita creada. El encabezado Location apunta al recurso y la respuesta incluye enlaces HATEOAS",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Cita con enlaces HATEOAS", value = """
{
  "id": 1,
  "fechaHora": "2026-12-20T10:30:00",
  "estado": "Agendada",
  "motivo": "Control anual y vacunación",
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
      "href": "http://localhost:8080/api/citas/1"
    },
    "citas": {
      "href": "http://localhost:8080/api/citas"
    },
    "actualizar-estado": {
      "href": "http://localhost:8080/api/citas/1/estado?estado={estado}",
      "templated": true
    },
    "cancelar": {
      "href": "http://localhost:8080/api/citas/1"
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
    },
    "agenda-veterinario": {
      "href": "http://localhost:8080/api/citas/veterinario/2"
    }
  }
}
"""))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o regla de negocio incumplida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"La fecha de la cita debe ser futura\"}"))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN') or @seguridad.esPropietarioMascota(authentication, #mascotaId)")
    @PostMapping
    public ResponseEntity<EntityModel<Cita>> agendarCita(
            @Parameter(description = "Id de la mascota", example = "1") @RequestParam Long mascotaId,
            @Parameter(description = "Id del veterinario (usuario con rol VETERINARIO)", example = "2") @RequestParam Long veterinarioId,
            @Parameter(description = "Fecha y hora en formato ISO 8601; debe ser futura", example = "2026-12-20T10:30:00") @RequestParam String fechaHora,
            @Parameter(description = "Motivo de la consulta", example = "Control anual y vacunación") @RequestParam String motivo) {
        LocalDateTime fechaHoraParsed = LocalDateTime.parse(fechaHora);
        Cita nuevaCita = citaService.agendarCita(mascotaId, veterinarioId, fechaHoraParsed, motivo);
        EntityModel<Cita> modelo = citaAssembler.toModel(nuevaCita);
        return ResponseEntity.created(modelo.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(modelo);
    }

    @Operation(summary = "Listar todas las citas",
            description = "Devuelve todas las citas registradas, cada una con sus enlaces de navegación. Solo para personal de la clínica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colección de citas (CollectionModel) con enlace self",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Colección con enlaces HATEOAS", value = """
{
  "_embedded": {
    "citas": [
      {
        "id": 1,
        "fechaHora": "2026-12-20T10:30:00",
        "estado": "Agendada",
        "motivo": "Control anual y vacunación",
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
            "href": "http://localhost:8080/api/citas/1"
          },
          "citas": {
            "href": "http://localhost:8080/api/citas"
          },
          "actualizar-estado": {
            "href": "http://localhost:8080/api/citas/1/estado?estado={estado}",
            "templated": true
          },
          "cancelar": {
            "href": "http://localhost:8080/api/citas/1"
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
          },
          "agenda-veterinario": {
            "href": "http://localhost:8080/api/citas/veterinario/2"
          }
        }
      }
    ]
  },
  "_links": {
    "self": {
      "href": "http://localhost:8080/api/citas"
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
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarTodasLasCitas() {
        return ResponseEntity.ok(coleccion(citaService.listarTodasLasCitas(),
                linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withSelfRel()));
    }

    @Operation(summary = "Obtener una cita por id",
            description = "Devuelve una cita con enlaces a su mascota, su veterinario, el expediente de la mascota y las acciones disponibles (actualizar estado y cancelar).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita encontrada, con enlaces HATEOAS",
                    content = @Content(mediaType = "application/hal+json",
                            examples = @ExampleObject(name = "Cita con enlaces HATEOAS", value = """
{
  "id": 1,
  "fechaHora": "2026-12-20T10:30:00",
  "estado": "Agendada",
  "motivo": "Control anual y vacunación",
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
      "href": "http://localhost:8080/api/citas/1"
    },
    "citas": {
      "href": "http://localhost:8080/api/citas"
    },
    "actualizar-estado": {
      "href": "http://localhost:8080/api/citas/1/estado?estado={estado}",
      "templated": true
    },
    "cancelar": {
      "href": "http://localhost:8080/api/citas/1"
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
    },
    "agenda-veterinario": {
      "href": "http://localhost:8080/api/citas/veterinario/2"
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
    public ResponseEntity<EntityModel<Cita>> obtenerCitaPorId(
            @Parameter(description = "Id de la cita", example = "1") @PathVariable Long id) {
        return citaService.obtenerCitaPorId(id)
                .map(citaAssembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar el estado de una cita",
            description = "Cambia el estado de la cita. Valores permitidos: Agendada, Completada o Cancelada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cita actualizada"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o regla de negocio incumplida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"La fecha de la cita debe ser futura\"}"))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN')")
    @PutMapping("/{id}/estado")
    public ResponseEntity<EntityModel<Cita>> actualizarEstadoCita(
            @Parameter(description = "Id de la cita", example = "1") @PathVariable Long id,
            @Parameter(description = "Nuevo estado: Agendada, Completada o Cancelada", example = "Completada") @RequestParam String estado) {
        Cita citaActualizada = citaService.actualizarEstadoCita(id, estado);
        return ResponseEntity.ok(citaAssembler.toModel(citaActualizada));
    }

    @Operation(summary = "Cancelar una cita",
            description = "Marca la cita como Cancelada y conserva su historial. No permite cancelar una cita ya completada.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cita cancelada", content = @Content),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o regla de negocio incumplida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"La fecha de la cita debe ser futura\"}"))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarCita(
            @Parameter(description = "Id de la cita", example = "1") @PathVariable Long id) {
        citaService.cancelarCita(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar las citas de una mascota",
            description = "Devuelve el historial de citas de una mascota. Un CLIENTE solo puede consultar las de sus mascotas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colección de citas de la mascota"),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN') or @seguridad.esPropietarioMascota(authentication, #mascotaId)")
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorMascota(
            @Parameter(description = "Id de la mascota", example = "1") @PathVariable Long mascotaId) {
        return ResponseEntity.ok(coleccion(citaService.listarCitasPorMascota(mascotaId),
                linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascotaId)).withSelfRel()));
    }

    @Operation(summary = "Listar las citas de un veterinario",
            description = "Devuelve la agenda de un veterinario. Solo para personal de la clínica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colección de citas del veterinario"),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN')")
    @GetMapping("/veterinario/{veterinarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorVeterinario(
            @Parameter(description = "Id del veterinario", example = "2") @PathVariable Long veterinarioId) {
        return ResponseEntity.ok(coleccion(citaService.listarCitasPorVeterinario(veterinarioId),
                linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(veterinarioId)).withSelfRel()));
    }

    @Operation(summary = "Listar las citas entre dos fechas",
            description = "Devuelve las citas cuya fecha y hora está dentro del rango indicado (formato ISO 8601). Solo para personal de la clínica.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colección de citas del rango"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o regla de negocio incumplida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"La fecha de la cita debe ser futura\"}"))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN')")
    @GetMapping("/entre-fechas")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasEntreFechas(
            @Parameter(description = "Inicio del rango (ISO 8601)", example = "2026-12-01T00:00:00") @RequestParam String inicio,
            @Parameter(description = "Fin del rango (ISO 8601)", example = "2026-12-31T23:59:59") @RequestParam String fin) {
        List<Cita> citas = citaService.listarCitasEntreFechas(LocalDateTime.parse(inicio), LocalDateTime.parse(fin));
        return ResponseEntity.ok(coleccion(citas,
                linkTo(methodOn(CitaController.class).listarCitasEntreFechas(inicio, fin)).withSelfRel()));
    }
}
