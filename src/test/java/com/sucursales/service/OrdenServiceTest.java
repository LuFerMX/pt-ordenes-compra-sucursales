package com.sucursales.service;

import com.sucursales.dto.OrdenDto;
import com.sucursales.dto.OrdenResponseDto;
import com.sucursales.dto.PrecioUpdateDto;
import com.sucursales.dto.ProductoDto;
import com.sucursales.entity.Orden;
import com.sucursales.entity.Producto;
import com.sucursales.entity.Sucursal;
import com.sucursales.repository.OrdenRepository;
import com.sucursales.repository.ProductoRepository;
import com.sucursales.repository.SucursalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdenServiceTest {

    @Mock
    private OrdenRepository ordenRepository;

    @Mock
    private SucursalRepository sucursalRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private OrdenService ordenService;

    private Sucursal sucursal;
    private Orden orden;

    @BeforeEach
    void setUp() {
        sucursal = new Sucursal("CDMX");
        sucursal.setSucursalId(1L);

        orden = new Orden();
        orden.setOrdenId(1L);
        orden.setSucursal(sucursal);
        orden.setFecha(LocalDate.now());
        orden.addProducto(new Producto("18156", "Esmeriladora angular", new BigDecimal("625.00")));
        orden.addProducto(new Producto("17193", "Pala redonda", new BigDecimal("100.50")));
        orden.recalcularTotal();
    }

    @Test
    void crearOrdenWithExistingSucursal() {
        OrdenDto dto = new OrdenDto("CDMX", Arrays.asList(
                new ProductoDto("18156", "Esmeriladora angular", new BigDecimal("625.00")),
                new ProductoDto("17193", "Pala redonda", new BigDecimal("100.50"))
        ));

        when(sucursalRepository.findByNombre("CDMX")).thenReturn(Optional.of(sucursal));
        when(ordenRepository.save(any(Orden.class))).thenReturn(orden);

        OrdenResponseDto result = ordenService.crearOrden(dto);

        assertNotNull(result);
        assertEquals("CDMX", result.getSucursalNombre());
        assertEquals(2, result.getProductos().size());
        assertEquals(new BigDecimal("725.50"), result.getTotal());
        verify(sucursalRepository, never()).save(any(Sucursal.class));
    }

    @Test
    void crearOrdenCreatesNewSucursalIfNotExists() {
        OrdenDto dto = new OrdenDto("Monterrey", Arrays.asList(
                new ProductoDto("18156", "Esmeriladora", new BigDecimal("625.00"))
        ));

        Sucursal nuevaSucursal = new Sucursal("Monterrey");
        nuevaSucursal.setSucursalId(2L);

        Orden nuevaOrden = new Orden();
        nuevaOrden.setOrdenId(2L);
        nuevaOrden.setSucursal(nuevaSucursal);
        nuevaOrden.setFecha(LocalDate.now());
        nuevaOrden.addProducto(new Producto("18156", "Esmeriladora", new BigDecimal("625.00")));
        nuevaOrden.recalcularTotal();

        when(sucursalRepository.findByNombre("Monterrey")).thenReturn(Optional.empty());
        when(sucursalRepository.save(any(Sucursal.class))).thenReturn(nuevaSucursal);
        when(ordenRepository.save(any(Orden.class))).thenReturn(nuevaOrden);

        OrdenResponseDto result = ordenService.crearOrden(dto);

        assertNotNull(result);
        assertEquals("Monterrey", result.getSucursalNombre());
        verify(sucursalRepository).save(any(Sucursal.class));
    }

    @Test
    void obtenerOrdenReturnsExistingOrden() {
        when(ordenRepository.findById(1L)).thenReturn(Optional.of(orden));

        OrdenResponseDto result = ordenService.obtenerOrden(1L);

        assertNotNull(result);
        assertEquals(1L, result.getOrdenId());
        assertEquals("CDMX", result.getSucursalNombre());
        assertEquals(2, result.getProductos().size());
    }

    @Test
    void obtenerOrdenThrowsForNonExistent() {
        when(ordenRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> ordenService.obtenerOrden(999L));

        assertEquals("Orden no encontrada con id: 999", exception.getMessage());
    }

    @Test
    void obtenerTodasReturnsAllOrdenes() {
        Orden orden2 = new Orden();
        orden2.setOrdenId(2L);
        orden2.setSucursal(sucursal);
        orden2.setFecha(LocalDate.now());
        orden2.setTotal(BigDecimal.TEN);

        when(ordenRepository.findAll()).thenReturn(Arrays.asList(orden, orden2));

        List<OrdenResponseDto> result = ordenService.obtenerTodas();

        assertEquals(2, result.size());
    }

    @Test
    void obtenerTodasReturnsEmptyListWhenNoOrdenes() {
        when(ordenRepository.findAll()).thenReturn(List.of());

        List<OrdenResponseDto> result = ordenService.obtenerTodas();

        assertTrue(result.isEmpty());
    }

    @Test
    void actualizarPrecioProductoUpdatesPrice() {
        Producto producto = orden.getProductos().get(1);
        when(productoRepository.findByCodigo("17193")).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);
        when(ordenRepository.save(any(Orden.class))).thenReturn(orden);

        PrecioUpdateDto precioUpdate = new PrecioUpdateDto(new BigDecimal("99.99"));
        ProductoDto result = ordenService.actualizarPrecioProducto("17193", precioUpdate);

        assertNotNull(result);
        assertEquals("17193", result.getCodigo());
        assertEquals(new BigDecimal("99.99"), result.getPrecio());
    }

    @Test
    void actualizarPrecioProductoThrowsForNonExistent() {
        when(productoRepository.findByCodigo("99999")).thenReturn(Optional.empty());

        PrecioUpdateDto precioUpdate = new PrecioUpdateDto(new BigDecimal("99.99"));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> ordenService.actualizarPrecioProducto("99999", precioUpdate));

        assertEquals("Producto no encontrado con codigo: 99999", exception.getMessage());
    }

    private void assertTrue(boolean empty) {
        org.junit.jupiter.api.Assertions.assertTrue(empty);
    }
}
