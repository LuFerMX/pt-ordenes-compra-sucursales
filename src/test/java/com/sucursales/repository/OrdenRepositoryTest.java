package com.sucursales.repository;

import com.sucursales.entity.Orden;
import com.sucursales.entity.Producto;
import com.sucursales.entity.Sucursal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class OrdenRepositoryTest {

    @Autowired
    private OrdenRepository ordenRepository;

    @Autowired
    private SucursalRepository sucursalRepository;

    private Sucursal sucursal;

    @BeforeEach
    void setUp() {
        sucursal = sucursalRepository.save(new Sucursal("CDMX"));
    }

    @Test
    void savePersistsOrdenWithProductos() {
        Orden orden = new Orden();
        orden.setSucursal(sucursal);
        orden.setFecha(LocalDate.now());
        orden.addProducto(new Producto("18156", "Esmeriladora angular", new BigDecimal("625.00")));
        orden.addProducto(new Producto("17193", "Pala redonda", new BigDecimal("100.50")));
        orden.recalcularTotal();

        Orden saved = ordenRepository.save(orden);

        assertTrue(saved.getOrdenId() > 0);
        assertEquals(2, saved.getProductos().size());
        assertEquals(new BigDecimal("725.50"), saved.getTotal());
    }

    @Test
    void findByIdReturnsOrden() {
        Orden orden = new Orden();
        orden.setSucursal(sucursal);
        orden.setFecha(LocalDate.now());
        orden.setTotal(BigDecimal.ZERO);
        Orden saved = ordenRepository.save(orden);

        Optional<Orden> found = ordenRepository.findById(saved.getOrdenId());

        assertTrue(found.isPresent());
    }

    @Test
    void findBySucursalSucursalIdReturnsOrdenes() {
        Orden orden1 = new Orden();
        orden1.setSucursal(sucursal);
        orden1.setFecha(LocalDate.now());
        orden1.setTotal(BigDecimal.ZERO);
        ordenRepository.save(orden1);

        Orden orden2 = new Orden();
        orden2.setSucursal(sucursal);
        orden2.setFecha(LocalDate.now());
        orden2.setTotal(BigDecimal.TEN);
        ordenRepository.save(orden2);

        List<Orden> ordenes = ordenRepository.findBySucursalSucursalId(sucursal.getSucursalId());

        assertEquals(2, ordenes.size());
    }

    @Test
    void findBySucursalSucursalIdReturnsEmptyForNonExistent() {
        List<Orden> ordenes = ordenRepository.findBySucursalSucursalId(999L);
        assertTrue(ordenes.isEmpty());
    }
}
