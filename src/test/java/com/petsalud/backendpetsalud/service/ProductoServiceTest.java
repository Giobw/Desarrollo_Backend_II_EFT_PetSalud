package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.dto.ReposicionResponse;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ProductoService: inventario y reposición automática")
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Producto producto(Long id, String nombre, Integer stock) {
        return Producto.builder().id(id).nombre(nombre).precio(new BigDecimal("5000")).stock(stock).build();
    }

    @Test
    @DisplayName("Sugiere reponer los productos bajo el umbral hasta alcanzar la meta")
    void sugerirReposicion_calculaCantidadHastaLaMeta() {
        when(productoRepository.findByStockLessThan(5)).thenReturn(List.of(producto(1L, "Alimento", 2), producto(2L, "Collar", 0)));

        List<ReposicionResponse> sugerencias = productoService.sugerirReposicion(5, 20);

        assertEquals(2, sugerencias.size());
        assertEquals(18, sugerencias.get(0).cantidadSugerida());
        assertEquals(20, sugerencias.get(1).cantidadSugerida());
    }

    @Test
    @DisplayName("Un producto sin stock definido se trata como stock cero")
    void sugerirReposicion_stockNulo_seTrataComoCero() {
        when(productoRepository.findByStockLessThan(5)).thenReturn(List.of(producto(1L, "Alimento", null)));

        assertEquals(20, productoService.sugerirReposicion(5, 20).get(0).cantidadSugerida());
    }

    @Test
    @DisplayName("Sin productos bajo el umbral no hay nada que pedir")
    void sugerirReposicion_sinProductos_devuelveVacio() {
        when(productoRepository.findByStockLessThan(5)).thenReturn(List.of());
        assertTrue(productoService.sugerirReposicion(5, 20).isEmpty());
    }

    @Test
    @DisplayName("El umbral y la meta deben ser coherentes")
    void sugerirReposicion_parametrosInvalidos_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> productoService.sugerirReposicion(0, 20));
        assertThrows(IllegalArgumentException.class, () -> productoService.sugerirReposicion(10, 10));
    }
}
