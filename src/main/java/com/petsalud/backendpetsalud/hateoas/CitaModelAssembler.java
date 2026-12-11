package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.entity.*;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Convierte Cita en un EntityModel con enlaces HATEOAS que permiten navegar
 * hacia los recursos relacionados y descubrir las acciones disponibles.
 */
@Component
public class CitaModelAssembler implements RepresentationModelAssembler<Cita, EntityModel<Cita>> {

    @Override
    public EntityModel<Cita> toModel(Cita cita) {
        EntityModel<Cita> modelo = EntityModel.of(cita,
                linkTo(methodOn(CitaController.class).obtenerCitaPorId(cita.getId())).withSelfRel(),
                linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withRel("citas"),
                linkTo(methodOn(CitaController.class).actualizarEstadoCita(cita.getId(), null)).withRel("actualizar-estado"),
                linkTo(methodOn(CitaController.class).cancelarCita(cita.getId())).withRel("cancelar"));

        Mascota mascota = cita.getMascota();
        if (mascota != null && mascota.getId() != null) {
            modelo.add(linkTo(methodOn(MascotaController.class).obtenerMascotaPorId(mascota.getId())).withRel("mascota"));
            modelo.add(linkTo(methodOn(ExpedienteMedicoController.class).listarRegistrosPorMascota(mascota.getId())).withRel("expedientes-mascota"));
            modelo.add(linkTo(methodOn(CitaController.class).listarCitasPorMascota(mascota.getId())).withRel("citas-mascota"));
        }
        Usuario veterinario = cita.getVeterinario();
        if (veterinario != null && veterinario.getId() != null) {
            modelo.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(veterinario.getId())).withRel("veterinario"));
            modelo.add(linkTo(methodOn(CitaController.class).listarCitasPorVeterinario(veterinario.getId())).withRel("agenda-veterinario"));
        }
        return modelo;
    }
}
