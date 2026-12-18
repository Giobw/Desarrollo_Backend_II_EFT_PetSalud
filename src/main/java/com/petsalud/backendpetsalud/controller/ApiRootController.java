package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.hateoas.RaizApiModel;
import com.petsalud.backendpetsalud.security.UsuarioDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api")
@Tag(name = "Raíz de la API", description = "Punto de entrada hipermedia: enlaces a los recursos que el usuario autenticado puede explorar.")
@SecurityRequirement(name = "bearerAuth")
public class ApiRootController {

    @Operation(summary = "Explorar la API desde la raíz",
            description = "Devuelve enlaces a los recursos disponibles según el rol del usuario autenticado: el personal ve citas y expedientes, el administrador además ve las ventas, y el cliente ve enlaces a sus propias mascotas, compras y recompensas. Incluye enlaces a la documentación OpenAPI.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Raíz de la API con enlaces HATEOAS"),
            @ApiResponse(responseCode = "401", description = "No autenticado: token ausente, inválido o expirado")
    })
    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<RaizApiModel> raiz(Authentication authentication) {
        boolean admin = tieneRol(authentication, "ROLE_ADMIN");
        boolean personal = admin || tieneRol(authentication, "ROLE_VETERINARIO");

        String rol = authentication.getAuthorities().stream()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .findFirst().orElse("");
        RaizApiModel raiz = new RaizApiModel("API Clínica Veterinaria PetSalud", "1.0.0", authentication.getName(), rol);

        raiz.add(linkTo(methodOn(ApiRootController.class).raiz(null)).withSelfRel());
        raiz.add(linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"));
        if (personal) {
            raiz.add(linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withRel("citas"));
            raiz.add(linkTo(methodOn(ExpedienteMedicoController.class).listarTodosLosRegistros()).withRel("expedientes"));
        }
        if (admin) {
            raiz.add(linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withRel("ventas"));
            raiz.add(linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("usuarios"));
        }
        if (authentication.getPrincipal() instanceof UsuarioDetails detalles && detalles.getId() != null) {
            Long id = detalles.getId();
            raiz.add(linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(id)).withRel("mascotas-propias"));
            raiz.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(id)).withRel("ventas-propias"));
            raiz.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(id)).withRel("recompensas-propias"));
        }
        raiz.add(Link.of("/swagger-ui.html", "documentacion"));
        raiz.add(Link.of("/v3/api-docs", "openapi"));
        return ResponseEntity.ok(raiz);
    }

    private static boolean tieneRol(Authentication authentication, String rol) {
        return authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(rol));
    }
}
