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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final SucursalRepository sucursalRepository;
    private final ProductoRepository productoRepository;

    public OrdenService(OrdenRepository ordenRepository,
                        SucursalRepository sucursalRepository,
                        ProductoRepository productoRepository) {
        this.ordenRepository = ordenRepository;
        this.sucursalRepository = sucursalRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional
    public OrdenResponseDto crearOrden(OrdenDto ordenDto) {
        Sucursal sucursal = sucursalRepository.findByNombre(ordenDto.getSucursalNombre())
                .orElseGet(() -> {
                    Sucursal nueva = new Sucursal(ordenDto.getSucursalNombre());
                    return sucursalRepository.save(nueva);
                });

        Orden orden = new Orden();
        orden.setSucursal(sucursal);
        orden.setFecha(LocalDate.now());

        for (ProductoDto dto : ordenDto.getProductos()) {
            Producto producto = new Producto(dto.getCodigo(), dto.getDescripcion(), dto.getPrecio());
            orden.addProducto(producto);
        }

        orden.recalcularTotal();
        Orden saved = ordenRepository.save(orden);
        return toResponseDto(saved);
    }

    @Transactional(readOnly = true)
    public OrdenResponseDto obtenerOrden(Long ordenId) {
        Orden orden = ordenRepository.findById(ordenId)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada con id: " + ordenId));
        return toResponseDto(orden);
    }

    @Transactional(readOnly = true)
    public List<OrdenResponseDto> obtenerTodas() {
        return ordenRepository.findAll().stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductoDto actualizarPrecioProducto(String codigo, PrecioUpdateDto precioUpdate) {
        Producto producto = productoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con codigo: " + codigo));

        producto.setPrecio(precioUpdate.getPrecio());
        Producto saved = productoRepository.save(producto);

        Orden orden = saved.getOrden();
        orden.recalcularTotal();
        ordenRepository.save(orden);

        return new ProductoDto(saved.getCodigo(), saved.getDescripcion(), saved.getPrecio());
    }

    private OrdenResponseDto toResponseDto(Orden orden) {
        OrdenResponseDto dto = new OrdenResponseDto();
        dto.setOrdenId(orden.getOrdenId());
        dto.setSucursalNombre(orden.getSucursal().getNombre());
        dto.setFecha(orden.getFecha());
        dto.setTotal(orden.getTotal());
        dto.setProductos(orden.getProductos().stream()
                .map(p -> new ProductoDto(p.getCodigo(), p.getDescripcion(), p.getPrecio()))
                .collect(Collectors.toList()));
        return dto;
    }
}
