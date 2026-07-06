package com.sucursales.repository;

import com.sucursales.entity.Sucursal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class SucursalRepositoryTest {

    @Autowired
    private SucursalRepository sucursalRepository;

    @Test
    void findByNombreReturnsExistingSucursal() {
        Sucursal sucursal = new Sucursal("CDMX");
        sucursalRepository.save(sucursal);

        Optional<Sucursal> found = sucursalRepository.findByNombre("CDMX");

        assertTrue(found.isPresent());
        assertEquals("CDMX", found.get().getNombre());
    }

    @Test
    void findByNombreReturnsEmptyForNonExistent() {
        Optional<Sucursal> found = sucursalRepository.findByNombre("NoExiste");
        assertFalse(found.isPresent());
    }

    @Test
    void savePersistsSucursal() {
        Sucursal sucursal = new Sucursal("Guadalajara");
        Sucursal saved = sucursalRepository.save(sucursal);

        assertTrue(saved.getSucursalId() > 0);
        assertEquals("Guadalajara", saved.getNombre());
    }

    @Test
    void findAllReturnsAllSucursales() {
        sucursalRepository.save(new Sucursal("CDMX"));
        sucursalRepository.save(new Sucursal("Guadalajara"));

        assertEquals(2, sucursalRepository.findAll().size());
    }
}
