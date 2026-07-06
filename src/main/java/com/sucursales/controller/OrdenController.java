package com.sucursales.controller;

import com.sucursales.dto.OrdenDto;
import com.sucursales.dto.OrdenResponseDto;
import com.sucursales.dto.PrecioUpdateDto;
import com.sucursales.dto.ProductoDto;
import com.sucursales.service.OrdenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    @PostMapping
    public ResponseEntity<OrdenResponseDto> crearOrden(@Valid @RequestBody OrdenDto ordenDto) {
        OrdenResponseDto response = ordenService.crearOrden(ordenDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrdenResponseDto> obtenerOrden(@PathVariable Long id) {
        OrdenResponseDto response = ordenService.obtenerOrden(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<OrdenResponseDto>> obtenerTodas() {
        List<OrdenResponseDto> response = ordenService.obtenerTodas();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/productos/{codigo}/precio")
    public ResponseEntity<ProductoDto> actualizarPrecio(
            @PathVariable String codigo,
            @Valid @RequestBody PrecioUpdateDto precioUpdate) {
        ProductoDto response = ordenService.actualizarPrecioProducto(codigo, precioUpdate);
        return ResponseEntity.ok(response);
    }
}
