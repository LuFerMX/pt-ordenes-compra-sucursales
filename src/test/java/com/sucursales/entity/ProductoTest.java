package com.sucursales.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class ProductoTest {

    @Test
    void defaultConstructorCreatesEmptyProduct() {
        Producto producto = new Producto();
        assertNull(producto.getProductoId());
        assertNull(producto.getCodigo());
        assertNull(producto.getDescripcion());
        assertNull(producto.getPrecio());
        assertNull(producto.getOrden());
    }

    @Test
    void parameterizedConstructorSetsFields() {
        Producto producto = new Producto("18156", "Esmeriladora angular", new BigDecimal("625.00"));

        assertEquals("18156", producto.getCodigo());
        assertEquals("Esmeriladora angular", producto.getDescripcion());
        assertEquals(new BigDecimal("625.00"), producto.getPrecio());
    }

    @Test
    void gettersAndSettersWorkCorrectly() {
        Producto producto = new Producto();
        producto.setProductoId(1L);
        producto.setCodigo("17193");
        producto.setDescripcion("Pala redonda");
        producto.setPrecio(new BigDecimal("100.50"));

        Orden orden = new Orden();
        producto.setOrden(orden);

        assertEquals(1L, producto.getProductoId());
        assertEquals("17193", producto.getCodigo());
        assertEquals("Pala redonda", producto.getDescripcion());
        assertEquals(new BigDecimal("100.50"), producto.getPrecio());
        assertSame(orden, producto.getOrden());
    }

    @Test
    void setPrecioUpdatesPrice() {
        Producto producto = new Producto("17193", "Pala redonda", new BigDecimal("100.50"));
        producto.setPrecio(new BigDecimal("99.99"));

        assertEquals(new BigDecimal("99.99"), producto.getPrecio());
    }
}
