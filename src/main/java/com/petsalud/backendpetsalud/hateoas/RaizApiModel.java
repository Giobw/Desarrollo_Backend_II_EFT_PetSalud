package com.petsalud.backendpetsalud.hateoas;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.hateoas.RepresentationModel;

/** Punto de entrada hipermedia de la API: informa quién consulta y qué recursos puede explorar. */
@Schema(description = "Raíz de la API con enlaces a los recursos disponibles según el rol del usuario")
public class RaizApiModel extends RepresentationModel<RaizApiModel> {

    @Schema(description = "Nombre de la API", example = "API Clínica Veterinaria PetSalud")
    private final String api;

    @Schema(description = "Versión de la API", example = "1.0.0")
    private final String version;

    @Schema(description = "Usuario autenticado", example = "cliente@petsalud.cl")
    private final String usuario;

    @Schema(description = "Rol del usuario autenticado", example = "CLIENTE")
    private final String rol;

    public RaizApiModel(String api, String version, String usuario, String rol) {
        this.api = api;
        this.version = version;
        this.usuario = usuario;
        this.rol = rol;
    }

    public String getApi() { return api; }
    public String getVersion() { return version; }
    public String getUsuario() { return usuario; }
    public String getRol() { return rol; }
}
