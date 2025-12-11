package com.tinnova.vehiclesapi.controllers.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tinnova.vehiclesapi.config.TestDatabaseConfig;
import com.tinnova.vehiclesapi.dtos.v1.VehicleResponseDTO;
import com.tinnova.vehiclesapi.entities.Vehicle;
import com.tinnova.vehiclesapi.repositories.VehicleRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@Import(TestDatabaseConfig.class)
class VehicleControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        vehicleRepository.deleteAll();

        Vehicle vehicle1 = new Vehicle();
        vehicle1.setBrand("Toyota");
        vehicle1.setModel("Corolla");
        vehicle1.setColor("Branco");
        vehicle1.setYear(2020);
        vehicle1.setPrice(new BigDecimal("50000"));
        vehicleRepository.save(vehicle1);

        Vehicle vehicle2 = new Vehicle();
        vehicle2.setBrand("Honda");
        vehicle2.setModel("Civic");
        vehicle2.setColor("Preto");
        vehicle2.setYear(2021);
        vehicle2.setPrice(new BigDecimal("60000"));
        vehicleRepository.save(vehicle2);
    }

    @Test
    void findAll_ShouldReturnAllVehicles() throws Exception {
        MvcResult result =
            mockMvc
            .perform(get("/api/v1/vehicles"))
            .andExpect(status().isOk())
            .andReturn();

        List<VehicleResponseDTO> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<List<VehicleResponseDTO>>() {}
        );

        assertEquals(2, response.size());
    }

    @Test
    void findAll_WithBrandFilter_ShouldReturnFilteredVehicles() throws Exception {
        MvcResult result =
            mockMvc
            .perform(get("/api/v1/vehicles").param("marca", "Toyota"))
            .andExpect(status().isOk())
            .andReturn();

        List<VehicleResponseDTO> response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            new TypeReference<List<VehicleResponseDTO>>() {}
        );

        assertEquals(1, response.size());
        assertEquals("Toyota", response.get(0).brand());
    }

    @Test
    void findById_WithValidId_ShouldReturnVehicle() throws Exception {
        Vehicle vehicle = vehicleRepository.findAll().get(0);

        MvcResult result = mockMvc.perform(get("/api/v1/vehicles/" + vehicle.getId()))
            .andExpect(status().isOk())
            .andReturn();

        VehicleResponseDTO response = objectMapper.readValue(
            result.getResponse().getContentAsString(),
            VehicleResponseDTO.class
        );

        assertEquals(vehicle.getId(), response.id());
        assertEquals("Toyota", response.brand());
    }

    @Test
    void findById_WithInvalidId_ShouldReturnNotFound() throws Exception {
        mockMvc
            .perform(get("/api/v1/vehicles/999"))
            .andExpect(status().isNotFound());
    }
}