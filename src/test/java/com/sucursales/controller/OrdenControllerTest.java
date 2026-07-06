package com.sucursales.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sucursales.config.SecurityConfig;
import com.sucursales.dto.OrdenDto;
import com.sucursales.dto.OrdenResponseDto;
import com.sucursales.dto.PrecioUpdateDto;
import com.sucursales.dto.ProductoDto;
import com.sucursales.security.JwtUtil;
import com.sucursales.service.OrdenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrdenController.class)
@Import(SecurityConfig.class)
class OrdenControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrdenService ordenService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsService userDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    private OrdenResponseDto createSampleResponse() {
        OrdenResponseDto response = new OrdenResponseDto();
        response.setOrdenId(1L);
        response.setSucursalNombre("CDMX");
        response.setFecha(LocalDate.of(2024, 1, 15));
        response.setTotal(new BigDecimal("725.50"));
        response.setProductos(Arrays.asList(
                new ProductoDto("18156", "Esmeriladora angular", new BigDecimal("625.00")),
                new ProductoDto("17193", "Pala redonda", new BigDecimal("100.50"))
        ));
        return response;
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void crearOrdenReturnsCreatedStatus() throws Exception {
        OrdenDto request = new OrdenDto("CDMX", Arrays.asList(
                new ProductoDto("18156", "Esmeriladora angular", new BigDecimal("625.00")),
                new ProductoDto("17193", "Pala redonda", new BigDecimal("100.50"))
        ));

        when(ordenService.crearOrden(any(OrdenDto.class))).thenReturn(createSampleResponse());

        mockMvc.perform(post("/api/ordenes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ordenId").value(1))
                .andExpect(jsonPath("$.sucursalNombre").value("CDMX"))
                .andExpect(jsonPath("$.total").value(725.50))
                .andExpect(jsonPath("$.productos").isArray())
                .andExpect(jsonPath("$.productos.length()").value(2));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void obtenerOrdenReturnsOrden() throws Exception {
        when(ordenService.obtenerOrden(1L)).thenReturn(createSampleResponse());

        mockMvc.perform(get("/api/ordenes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ordenId").value(1))
                .andExpect(jsonPath("$.sucursalNombre").value("CDMX"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void obtenerTodasReturnsListOfOrdenes() throws Exception {
        when(ordenService.obtenerTodas()).thenReturn(List.of(createSampleResponse()));

        mockMvc.perform(get("/api/ordenes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void actualizarPrecioReturnsUpdatedProducto() throws Exception {
        PrecioUpdateDto precioUpdate = new PrecioUpdateDto(new BigDecimal("99.99"));
        ProductoDto updatedProducto = new ProductoDto("17193", "Pala redonda", new BigDecimal("99.99"));

        when(ordenService.actualizarPrecioProducto(eq("17193"), any(PrecioUpdateDto.class)))
                .thenReturn(updatedProducto);

        mockMvc.perform(put("/api/ordenes/productos/17193/precio")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(precioUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("17193"))
                .andExpect(jsonPath("$.precio").value(99.99));
    }

    @Test
    void crearOrdenWithoutAuthReturnsUnauthorized() throws Exception {
        OrdenDto request = new OrdenDto("CDMX", Arrays.asList(
                new ProductoDto("18156", "Esmeriladora angular", new BigDecimal("625.00"))
        ));

        mockMvc.perform(post("/api/ordenes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getOrdenWithoutAuthReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/ordenes/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void crearOrdenWithEmptySucursalReturnsValidationError() throws Exception {
        OrdenDto request = new OrdenDto("", Arrays.asList(
                new ProductoDto("18156", "Esmeriladora angular", new BigDecimal("625.00"))
        ));

        mockMvc.perform(post("/api/ordenes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void crearOrdenWithNoProductosReturnsValidationError() throws Exception {
        OrdenDto request = new OrdenDto("CDMX", List.of());

        mockMvc.perform(post("/api/ordenes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
