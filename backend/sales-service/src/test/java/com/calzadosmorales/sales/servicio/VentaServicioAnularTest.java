package com.calzadosmorales.sales.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.calzadosmorales.sales.integracion.CatalogoFeignClient;
import com.calzadosmorales.sales.modelo.DetalleVenta;
import com.calzadosmorales.sales.modelo.Venta;
import com.calzadosmorales.sales.repositorio.IVentaRepositorio;

@ExtendWith(MockitoExtension.class)
class VentaServicioAnularTest {

    @Mock
    private IVentaRepositorio ventaRepository;

    @Mock
    private CatalogoFeignClient catalogoFeignClient;

    @InjectMocks
    private VentaServicio ventaServicio;

    private DetalleVenta detalle(int idProducto, int idTalla, int cantidad) {
        DetalleVenta d = new DetalleVenta();
        d.setIdProducto(idProducto);
        d.setIdTalla(idTalla);
        d.setCantidad(cantidad);
        d.setPrecio(new BigDecimal("50.00"));
        d.setSubtotal(new BigDecimal("50.00").multiply(new BigDecimal(cantidad)));
        return d;
    }

    private Venta venta(int idUsuario, String estado) {
        Venta v = new Venta();
        v.setId_venta(10);
        v.setIdUsuario(idUsuario);
        v.setEstado(estado);
        v.setFecha(LocalDateTime.now());
        v.setTotal(new BigDecimal("100.00"));
        return v;
    }

    @Test
    void administradorAnulaYReponeStock() {
        Venta v = venta(1, "REGISTRADA");
        v.agregarDetalle(detalle(5, 2, 3));
        when(ventaRepository.findById(10)).thenReturn(Optional.of(v));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta resultado = ventaServicio.anularVenta(10, 99, "Administrador");

        assertEquals("ANULADA", resultado.getEstado());
        verify(catalogoFeignClient).reponerStock(Map.of("id_producto", 5, "id_talla", 2, "cantidad", 3));
        verify(catalogoFeignClient, never()).descontarStock(any());
    }

    @Test
    void vendedorAnulaSuPropiaVenta() {
        Venta v = venta(7, "REGISTRADA");
        v.agregarDetalle(detalle(9, 4, 1));
        when(ventaRepository.findById(10)).thenReturn(Optional.of(v));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta resultado = ventaServicio.anularVenta(10, 7, "Vendedor");

        assertEquals("ANULADA", resultado.getEstado());
        verify(catalogoFeignClient).reponerStock(Map.of("id_producto", 9, "id_talla", 4, "cantidad", 1));
    }

    @Test
    void vendedorNoPuedeAnularVentaAjena() {
        Venta v = venta(1, "REGISTRADA");
        v.agregarDetalle(detalle(5, 2, 3));
        when(ventaRepository.findById(10)).thenReturn(Optional.of(v));

        assertThrows(SecurityException.class, () -> ventaServicio.anularVenta(10, 2, "Vendedor"));
        verifyNoInteractions(catalogoFeignClient);
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    void noSePuedeAnularDosVeces() {
        Venta v = venta(1, "ANULADA");
        v.agregarDetalle(detalle(5, 2, 3));
        when(ventaRepository.findById(10)).thenReturn(Optional.of(v));

        assertThrows(IllegalStateException.class, () -> ventaServicio.anularVenta(10, 99, "Administrador"));
        verifyNoInteractions(catalogoFeignClient);
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    void siFallaUnaReposicionCompensaYNoAnula() {
        Venta v = venta(1, "REGISTRADA");
        v.agregarDetalle(detalle(5, 2, 3));
        v.agregarDetalle(detalle(6, 4, 1));
        when(ventaRepository.findById(10)).thenReturn(Optional.of(v));

        // La reposicion del producto 6 falla; la del 5 ya se habia aplicado.
        doAnswer(inv -> {
            Map<String, Object> cuerpo = inv.getArgument(0);
            if (Integer.valueOf(6).equals(cuerpo.get("id_producto"))) {
                throw new RuntimeException("catalog caido");
            }
            return null;
        }).when(catalogoFeignClient).reponerStock(any());

        assertThrows(RuntimeException.class, () -> ventaServicio.anularVenta(10, 99, "Administrador"));

        // Se repuso el primero, fallo el segundo y se compensa volviendo a descontar el primero.
        verify(catalogoFeignClient).reponerStock(Map.of("id_producto", 5, "id_talla", 2, "cantidad", 3));
        verify(catalogoFeignClient).descontarStock(Map.of("id_producto", 5, "id_talla", 2, "cantidad", 3));
        verify(ventaRepository, never()).save(any(Venta.class));
        assertEquals("REGISTRADA", v.getEstado());
    }
}
