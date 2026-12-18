package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ProductoVendidoResponse;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.RecompensaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VentaServiceImpl implements VentaService {

    /** Programa de fidelización: 1 punto por cada $1.000 de compra. */
    public static final int PESOS_POR_PUNTO = 1000;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private RecompensaRepository recompensaRepository;

    @Override
    @Transactional
    public Venta realizarVenta(Long usuarioId, List<Long> productosIds) {
        if (productosIds == null || productosIds.isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar al menos un producto");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        List<Producto> productos = productoRepository.findAllById(productosIds);

        if (productos.size() != productosIds.size()) {
            throw new IllegalArgumentException("Algunos productos no fueron encontrados");
        }

        // 1) Validar TODOS los productos antes de modificar el stock (evita ventas a medias)
        for (Producto producto : productos) {
            if (producto.getStock() == null || producto.getStock() <= 0) {
                throw new IllegalArgumentException("El producto " + producto.getNombre() + " no tiene stock disponible");
            }
            if (producto.getPrecio() == null) {
                throw new IllegalArgumentException("El producto " + producto.getNombre() + " no tiene precio definido");
            }
        }

        // 2) Descontar stock y calcular el total
        BigDecimal total = BigDecimal.ZERO;
        for (Producto producto : productos) {
            producto.setStock(producto.getStock() - 1);
            productoRepository.save(producto);
            total = total.add(producto.getPrecio());
        }

        Venta venta = Venta.builder()
                .usuario(usuario)
                .productos(productos)
                .total(total)
                .fecha(LocalDateTime.now())
                .build();

        Venta guardada = ventaRepository.save(venta);

        // Fidelización: la compra acumula puntos automáticamente para el cliente
        int puntos = total.divide(BigDecimal.valueOf(PESOS_POR_PUNTO), 0, RoundingMode.DOWN).intValue();
        if (puntos > 0) {
            recompensaRepository.save(Recompensa.builder()
                    .usuario(usuario)
                    .puntos(puntos)
                    .descripcion("Puntos por compra #" + guardada.getId())
                    .fecha(LocalDateTime.now())
                    .build());
        }

        return guardada;
    }

    @Override
    public Optional<Venta> obtenerVentaPorId(Long id) {
        return ventaRepository.findById(id);
    }

    @Override
    public List<Venta> listarVentasPorUsuario(Long usuarioId) {
        return ventaRepository.findByUsuarioId(usuarioId);
    }

    @Override
    public List<Venta> listarTodasLasVentas() {
        return ventaRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoVendidoResponse> productosMasVendidos(int limite) {
        if (limite <= 0) {
            throw new IllegalArgumentException("El límite del reporte debe ser mayor que cero");
        }
        Map<Long, Long> unidades = new HashMap<>();
        Map<Long, String> nombres = new HashMap<>();
        for (Venta venta : ventaRepository.findAll()) {
            if (venta.getProductos() == null) {
                continue;
            }
            for (Producto producto : venta.getProductos()) {
                unidades.merge(producto.getId(), 1L, Long::sum);
                nombres.putIfAbsent(producto.getId(), producto.getNombre());
            }
        }
        return unidades.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(limite)
                .map(e -> new ProductoVendidoResponse(e.getKey(), nombres.get(e.getKey()), e.getValue()))
                .collect(Collectors.toList());
    }
}
