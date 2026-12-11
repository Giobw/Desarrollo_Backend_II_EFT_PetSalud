package com.petsalud.backendpetsalud.hateoas;

import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.entity.*;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Convierte Producto en un EntityModel con enlaces HATEOAS que permiten navegar
 * hacia los recursos relacionados y descubrir las acciones disponibles.
 */
@Component
public class ProductoModelAssembler implements RepresentationModelAssembler<Producto, EntityModel<Producto>> {

    @Override
    public EntityModel<Producto> toModel(Producto producto) {
        EntityModel<Producto> modelo = EntityModel.of(producto,
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"),
                linkTo(methodOn(ProductoController.class).actualizarProducto(producto.getId(), null)).withRel("actualizar"),
                linkTo(methodOn(ProductoController.class).eliminarProducto(producto.getId())).withRel("eliminar"));

        if (producto.getCategoria() != null) {
            modelo.add(linkTo(methodOn(ProductoController.class).listarProductosPorCategoria(producto.getCategoria())).withRel("categoria"));
        }
        return modelo;
    }
}
