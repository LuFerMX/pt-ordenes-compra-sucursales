package com.sucursales.entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SucursalTest {

    @Test
    void defaultConstructorCreatesEmptyOrdenes() {
        Sucursal sucursal = new Sucursal();
        assertNotNull(sucursal.getOrdenes());
        assertTrue(sucursal.getOrdenes().isEmpty());
    }

    @Test
    void parameterizedConstructorSetsNombre() {
        Sucursal sucursal = new Sucursal("CDMX");
        assertEquals("CDMX", sucursal.getNombre());
        assertNotNull(sucursal.getOrdenes());
    }

    @Test
    void gettersAndSettersWorkCorrectly() {
        Sucursal sucursal = new Sucursal();
        sucursal.setSucursalId(1L);
        sucursal.setNombre("Guadalajara");

        assertEquals(1L, sucursal.getSucursalId());
        assertEquals("Guadalajara", sucursal.getNombre());
    }

    @Test
    void setOrdenesReplacesExistingList() {
        Sucursal sucursal = new Sucursal("CDMX");
        List<Orden> ordenes = new ArrayList<>();
        ordenes.add(new Orden());
        sucursal.setOrdenes(ordenes);

        assertEquals(1, sucursal.getOrdenes().size());
    }
}
