package com.sucursales.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrdenTest {

    @Test
    void defaultConstructorCreatesEmptyProductos() {
        Orden orden = new Orden();
        assertNotNull(orden.getProductos());
        assertTrue(orden.getProductos().isEmpty());
    }

    @Test
    void gettersAndSettersWorkCorrectly() {
        Orden orden = new Orden();
        orden.setOrdenId(1L);
        orden.setFecha(LocalDate.of(2024, 1, 15));
        orden.setTotal(new BigDecimal("725.50"));

        Sucursal sucursal = new Sucursal("CDMX");
        orden.setSucursal(sucursal);

        assertEquals(1L, orden.getOrdenId());
        assertEquals(LocalDate.of(2024, 1, 15), orden.getFecha());
        assertEquals(new BigDecimal("725.50"), orden.getTotal());
        assertSame(sucursal, orden.getSucursal());
    }

    @Test
    void addProductoSetsBackReference() {
        Orden orden = new Orden();
        Producto producto = new Producto("18156", "Esmeriladora angular", new BigDecimal("625.00"));

        orden.addProducto(producto);

        assertEquals(1, orden.getProductos().size());
        assertSame(orden, producto.getOrden());
    }

    @Test
    void addMultipleProductos() {
        Orden orden = new Orden();
        Producto p1 = new Producto("18156", "Esmeriladora angular", new BigDecimal("625.00"));
        Producto p2 = new Producto("17193", "Pala redonda", new BigDecimal("100.50"));

        orden.addProducto(p1);
        orden.addProducto(p2);

        assertEquals(2, orden.getProductos().size());
    }

    @Test
    void recalcularTotalSumsAllProductPrices() {
        Orden orden = new Orden();
        orden.addProducto(new Producto("18156", "Esmeriladora angular", new BigDecimal("625.00")));
        orden.addProducto(new Producto("17193", "Pala redonda", new BigDecimal("100.50")));

        orden.recalcularTotal();

        assertEquals(new BigDecimal("725.50"), orden.getTotal());
    }

    @Test
    void recalcularTotalWithNoProductosReturnsZero() {
        Orden orden = new Orden();
        orden.recalcularTotal();

        assertEquals(BigDecimal.ZERO, orden.getTotal());
    }

    @Test
    void recalcularTotalWithSingleProducto() {
        Orden orden = new Orden();
        orden.addProducto(new Producto("18156", "Esmeriladora", new BigDecimal("625.00")));
        orden.recalcularTotal();

        assertEquals(new BigDecimal("625.00"), orden.getTotal());
    }

    @Test
    void setProductosReplacesExistingList() {
        Orden orden = new Orden();
        List<Producto> productos = new ArrayList<>();
        productos.add(new Producto("001", "Test", new BigDecimal("10.00")));
        orden.setProductos(productos);

        assertEquals(1, orden.getProductos().size());
    }
}
