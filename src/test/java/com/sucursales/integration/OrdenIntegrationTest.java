package com.sucursales.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sucursales.dto.AuthRequestDto;
import com.sucursales.dto.AuthResponseDto;
import com.sucursales.dto.OrdenDto;
import com.sucursales.dto.PrecioUpdateDto;
import com.sucursales.dto.ProductoDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrdenIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String jwtToken;

    @BeforeEach
    void setUp() throws Exception {
        AuthRequestDto authRequest = new AuthRequestDto("admin", "admin123");
        MvcResult authResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponseDto authResponse = objectMapper.readValue(
                authResult.getResponse().getContentAsString(), AuthResponseDto.class);
        jwtToken = authResponse.getToken();
    }

    @Test
    void fullOrderWorkflow() throws Exception {
        OrdenDto ordenDto = new OrdenDto("CDMX", Arrays.asList(
                new ProductoDto("18156", "Esmeriladora angular", new BigDecimal("625.00")),
                new ProductoDto("17193", "Pala redonda", new BigDecimal("100.50"))
        ));

        MvcResult createResult = mockMvc.perform(post("/api/ordenes")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ordenDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sucursalNombre").value("CDMX"))
                .andExpect(jsonPath("$.total").value(725.50))
                .andExpect(jsonPath("$.productos.length()").value(2))
                .andReturn();

        String responseJson = createResult.getResponse().getContentAsString();
        Long ordenId = objectMapper.readTree(responseJson).get("ordenId").asLong();

        mockMvc.perform(get("/api/ordenes/" + ordenId)
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ordenId").value(ordenId))
                .andExpect(jsonPath("$.sucursalNombre").value("CDMX"))
                .andExpect(jsonPath("$.productos.length()").value(2));

        PrecioUpdateDto precioUpdate = new PrecioUpdateDto(new BigDecimal("99.99"));
        mockMvc.perform(put("/api/ordenes/productos/17193/precio")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(precioUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("17193"))
                .andExpect(jsonPath("$.precio").value(99.99));

        mockMvc.perform(get("/api/ordenes/" + ordenId)
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(724.99));
    }

    @Test
    void accessWithoutTokenReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/ordenes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getAllOrdenesReturnsOk() throws Exception {
        mockMvc.perform(get("/api/ordenes")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getNonExistentOrdenReturnsError() throws Exception {
        mockMvc.perform(get("/api/ordenes/999")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void updateNonExistentProductoReturnsError() throws Exception {
        PrecioUpdateDto precioUpdate = new PrecioUpdateDto(new BigDecimal("99.99"));
        mockMvc.perform(put("/api/ordenes/productos/99999/precio")
                        .header("Authorization", "Bearer " + jwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(precioUpdate)))
                .andExpect(status().isInternalServerError());
    }
}
