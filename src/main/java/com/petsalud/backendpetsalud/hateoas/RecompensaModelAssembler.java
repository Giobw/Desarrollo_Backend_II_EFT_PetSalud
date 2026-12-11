package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.entity.*;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Convierte Recompensa en un EntityModel con enlaces HATEOAS que permiten navegar
 * hacia los recursos relacionados y descubrir las acciones disponibles.
 */
@Component
public class RecompensaModelAssembler implements RepresentationModelAssembler<Recompensa, EntityModel<Recompensa>> {

    @Override
    public EntityModel<Recompensa> toModel(Recompensa recompensa) {
        EntityModel<Recompensa> modelo = EntityModel.of(recompensa,
                linkTo(methodOn(RecompensaController.class).obtenerRecompensaPorId(recompensa.getId())).withSelfRel(),
                linkTo(methodOn(RecompensaController.class).eliminarRecompensa(recompensa.getId())).withRel("eliminar"));

        Usuario cliente = recompensa.getUsuario();
        if (cliente != null && cliente.getId() != null) {
            modelo.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(cliente.getId())).withRel("usuario"));
            modelo.add(linkTo(methodOn(RecompensaController.class).listarRecompensasPorUsuario(cliente.getId())).withRel("recompensas-usuario"));
        }
        return modelo;
    }
}
