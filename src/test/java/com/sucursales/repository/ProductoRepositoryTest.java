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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class ProductoRepositoryTest {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private OrdenRepository ordenRepository;

    @Autowired
    private SucursalRepository sucursalRepository;

    private Orden orden;

    @BeforeEach
    void setUp() {
        Sucursal sucursal = sucursalRepository.save(new Sucursal("CDMX"));
        orden = new Orden();
        orden.setSucursal(sucursal);
        orden.setFecha(LocalDate.now());
        orden.setTotal(BigDecimal.ZERO);
        orden = ordenRepository.save(orden);
    }

    @Test
    void findByCodigoReturnsProduct() {
        Producto producto = new Producto("18156", "Esmeriladora angular", new BigDecimal("625.00"));
        producto.setOrden(orden);
        productoRepository.save(producto);

        Optional<Producto> found = productoRepository.findByCodigo("18156");

        assertTrue(found.isPresent());
        assertEquals("Esmeriladora angular", found.get().getDescripcion());
    }

    @Test
    void findByCodigoReturnsEmptyForNonExistent() {
        Optional<Producto> found = productoRepository.findByCodigo("99999");
        assertFalse(found.isPresent());
    }

    @Test
    void savePersistsProducto() {
        Producto producto = new Producto("17193", "Pala redonda", new BigDecimal("100.50"));
        producto.setOrden(orden);
        Producto saved = productoRepository.save(producto);

        assertTrue(saved.getProductoId() > 0);
        assertEquals("17193", saved.getCodigo());
    }
}
