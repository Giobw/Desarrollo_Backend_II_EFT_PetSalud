package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.entity.*;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Convierte Mascota en un EntityModel con enlaces HATEOAS que permiten navegar
 * hacia los recursos relacionados y descubrir las acciones disponibles.
 */
@Component
public class MascotaModelAssembler implements RepresentationModelAssembler<Mascota, EntityModel<Mascota>> {

    @Override
    public EntityModel<Mascota> toModel(Mascota mascota) {
        EntityModel<Mascota> modelo = EntityModel.of(mascota,
                linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascota.getId())).withSelfRel(),
                linkTo(methodOn(MascotaController.class).actualizarMascota(mascota.getId(), null)).withRel("actualizar"),
                linkTo(methodOn(MascotaController.class).eliminarMascota(mascota.getId())).withRel("eliminar"),
                linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascota.getId())).withRel("citas"),
                linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascota.getId())).withRel("expedientes"));

        Usuario propietario = mascota.getPropietario();
        if (propietario != null && propietario.getId() != null) {
            modelo.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(propietario.getId())).withRel("propietario"));
            modelo.add(linkTo(methodOn(MascotaController.class).listarMascotasPorPropietario(propietario.getId())).withRel("mascotas-propietario"));
        }
        return modelo;
    }
}
