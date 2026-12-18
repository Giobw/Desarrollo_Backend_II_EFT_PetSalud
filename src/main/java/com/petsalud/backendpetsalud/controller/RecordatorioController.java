package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ErrorRespuesta;
import com.petsalud.backendpetsalud.dto.RecordatoriosResponse;
import com.petsalud.backendpetsalud.service.CitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Automatización de recordatorios de controles médicos (citas agendadas próximas). */
@RestController
@RequestMapping("/api/recordatorios")
@Tag(name = "Recordatorios", description = "Envío de recordatorios de citas a los dueños de las mascotas, como notificaciones.")
@SecurityRequirement(name = "bearerAuth")
public class RecordatorioController {

    @Autowired
    private CitaService citaService;

    @Operation(summary = "Enviar recordatorios de citas próximas",
            description = "Crea una notificación de tipo Recordatorio para el dueño de cada cita agendada dentro de las próximas horas indicadas. Puede ejecutarse a mano o desde un proceso programado. Solo VETERINARIO o ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recordatorios creados",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RecordatoriosResponse.class),
                            examples = @ExampleObject(name = "Resultado", value = "{\"horas\": 24, \"recordatoriosEnviados\": 3}"))),
            @ApiResponse(responseCode = "400", description = "Parámetro inválido", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 400", value = "{\"status\": 400, \"mensaje\": \"Las horas del recordatorio deben ser mayores que cero\"}"))),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 401", value = "{\"status\": 401, \"mensaje\": \"No autenticado: token ausente, invalido o expirado\"}"))),
            @ApiResponse(responseCode = "403", description = "Sin permiso: el rol del usuario no permite esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorRespuesta.class),
                    examples = @ExampleObject(name = "Error 403", value = "{\"status\": 403, \"mensaje\": \"Acceso denegado: no tienes permisos para este recurso\"}")))
    })
    @PreAuthorize("hasAnyRole('VETERINARIO','ADMIN')")
    @PostMapping("/citas")
    public ResponseEntity<RecordatoriosResponse> enviarRecordatoriosDeCitas(
            @Parameter(description = "Ventana de tiempo hacia adelante, en horas", example = "24")
            @RequestParam(defaultValue = "24") int horas) {
        int enviados = citaService.enviarRecordatoriosDeCitas(horas);
        return ResponseEntity.ok(new RecordatoriosResponse(horas, enviados));
    }
}
