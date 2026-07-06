package com.sucursales.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class OrdenDto {

    @NotBlank(message = "El nombre de la sucursal es obligatorio")
    private String sucursalNombre;

    @NotEmpty(message = "La orden debe tener al menos un producto")
    @Valid
    private List<ProductoDto> productos;

    public OrdenDto() {
    }

    public OrdenDto(String sucursalNombre, List<ProductoDto> productos) {
        this.sucursalNombre = sucursalNombre;
        this.productos = productos;
    }

    public String getSucursalNombre() {
        return sucursalNombre;
    }

    public void setSucursalNombre(String sucursalNombre) {
        this.sucursalNombre = sucursalNombre;
    }

    public List<ProductoDto> getProductos() {
        return productos;
    }

    public void setProductos(List<ProductoDto> productos) {
        this.productos = productos;
    }
}
