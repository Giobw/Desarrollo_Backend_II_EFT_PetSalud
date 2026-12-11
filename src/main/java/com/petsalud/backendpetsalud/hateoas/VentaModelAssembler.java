package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.entity.*;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Convierte Venta en un EntityModel con enlaces HATEOAS que permiten navegar
 * hacia los recursos relacionados y descubrir las acciones disponibles.
 */
@Component
public class VentaModelAssembler implements RepresentationModelAssembler<Venta, EntityModel<Venta>> {

    @Override
    public EntityModel<Venta> toModel(Venta venta) {
        EntityModel<Venta> modelo = EntityModel.of(venta,
                linkTo(methodOn(VentaController.class).obtenerVentaPorId(venta.getId())).withSelfRel(),
                linkTo(methodOn(VentaController.class).listarTodasLasVentas()).withRel("ventas"));

        Usuario cliente = venta.getUsuario();
        if (cliente != null && cliente.getId() != null) {
            modelo.add(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(cliente.getId())).withRel("cliente"));
            modelo.add(linkTo(methodOn(VentaController.class).listarVentasPorUsuario(cliente.getId())).withRel("ventas-cliente"));
        }
        if (venta.getProductos() != null) {
            for (Producto producto : venta.getProductos()) {
                modelo.add(linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withRel("producto"));
            }
        }
        return modelo;
    }
}
