package com.tinnova.vehiclesapi.controllers.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tinnova.vehiclesapi.dtos.v1.VehicleResponseDTO;
import com.tinnova.vehiclesapi.entities.Vehicle;
import com.tinnova.vehiclesapi.exceptions.ResourceNotFoundException;
import com.tinnova.vehiclesapi.services.v1.VehicleService;

@WebMvcTest(VehicleController.class)
@ActiveProfiles("test")
@Import(com.tinnova.vehiclesapi.handlers.GlobalExceptionHandler.class)
class VehicleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private VehicleService vehicleService;

    @Test
    void findAll_ShouldReturnVehiclesList() throws Exception {
        Vehicle vehicle1 = createVehicle(1L, "Toyota", "Corolla", "Branco", 2020, new BigDecimal("50000"));
        Vehicle vehicle2 = createVehicle(2L, "Honda", "Civic", "Preto", 2021, new BigDecimal("60000"));
        List<Vehicle> vehicles = Arrays.asList(vehicle1, vehicle2);

        when(vehicleService.findAll(any(), any(), any(), any(), any())).thenReturn(vehicles);

        MvcResult result =
            mockMvc.perform(get("/api/v1/vehicles"))
            .andExpect(status().isOk())
            .andReturn();

        String json = result.getResponse().getContentAsString();
        List<VehicleResponseDTO> response = objectMapper.readValue(json, new TypeReference<List<VehicleResponseDTO>>() {});

        assertEquals(2, response.size());
        assertEquals(1L, response.get(0).id());
        assertEquals("Toyota", response.get(0).brand());
        assertEquals("Corolla", response.get(0).model());
        assertEquals(2L, response.get(1).id());
        assertEquals("Honda", response.get(1).brand());
    }

    @Test
    void findAll_WithFilters_ShouldReturnFilteredVehicles() throws Exception {
        Vehicle vehicle = createVehicle(1L, "Toyota", "Corolla", "Branco", 2020, new BigDecimal("50000"));
        List<Vehicle> vehicles = Arrays.asList(vehicle);

        when(vehicleService.findAll(eq("Toyota"), eq(2020), eq("Branco"), any(), any())).thenReturn(vehicles);

        MvcResult result =
            mockMvc
            .perform(get("/api/v1/vehicles")
            .param("marca", "Toyota")
            .param("ano", "2020")
            .param("cor", "Branco"))
            .andExpect(status().isOk())
            .andReturn();

        String json = result.getResponse().getContentAsString();
        List<VehicleResponseDTO> response = objectMapper.readValue(json, new TypeReference<List<VehicleResponseDTO>>() {});

        assertEquals(1, response.size());
        assertEquals("Toyota", response.get(0).brand());
    }

    @Test
    void findById_ShouldReturnVehicle() throws Exception {
        Vehicle vehicle = createVehicle(1L, "Toyota", "Corolla", "Branco", 2020, new BigDecimal("50000"));

        when(vehicleService.findById(1L)).thenReturn(vehicle);

        MvcResult result =
            mockMvc
            .perform(get("/api/v1/vehicles/1"))
            .andExpect(status().isOk())
            .andReturn();

        String json = result.getResponse().getContentAsString();
        VehicleResponseDTO response = objectMapper.readValue(json, VehicleResponseDTO.class);

        assertEquals(1L, response.id());
        assertEquals("Toyota", response.brand());
        assertEquals("Corolla", response.model());
        assertEquals("Branco", response.color());
        assertEquals(2020, response.year());
        assertEquals(new BigDecimal("50000"), response.price());
    }

    @Test
    void findById_WhenVehicleNotFound_ShouldReturnNotFound() throws Exception {
        when(vehicleService.findById(999L)).thenThrow(new ResourceNotFoundException("Vehicle not found with id: 999"));

        mockMvc
            .perform(get("/api/v1/vehicles/999"))
            .andExpect(status().isNotFound());
    }

    private Vehicle createVehicle(Long id, String brand, String model, String color, Integer year, BigDecimal price) {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(id);
        vehicle.setBrand(brand);
        vehicle.setModel(model);
        vehicle.setColor(color);
        vehicle.setYear(year);
        vehicle.setPrice(price);

        return vehicle;
    }
}