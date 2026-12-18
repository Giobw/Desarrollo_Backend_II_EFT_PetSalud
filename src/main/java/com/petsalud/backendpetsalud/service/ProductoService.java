package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ReposicionResponse;
import com.petsalud.backendpetsalud.entity.Producto;

import java.util.List;
import java.util.Optional;

public interface ProductoService {
    Producto agregarProducto(Producto producto);
    Optional<Producto> obtenerProductoPorId(Long id);
    Producto actualizarProducto(Long id, Producto producto);
    void eliminarProducto(Long id);
    List<Producto> listarProductos();
    List<Producto> listarProductosPorCategoria(String categoria);
    List<Producto> listarProductosConStockBajo(Integer cantidad);

    /** Pedido sugerido a proveedores: productos bajo el umbral y unidades para volver a la meta de stock. */
    List<ReposicionResponse> sugerirReposicion(int umbral, int meta);
}
