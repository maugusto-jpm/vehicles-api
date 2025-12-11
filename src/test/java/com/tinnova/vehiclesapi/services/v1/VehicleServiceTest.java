package com.tinnova.vehiclesapi.services.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.tinnova.vehiclesapi.dtos.v1.VehicleRequestDTO;
import com.tinnova.vehiclesapi.entities.Vehicle;
import com.tinnova.vehiclesapi.exceptions.VehicleNotFoundException;
import com.tinnova.vehiclesapi.repositories.VehicleRepository;

@ExtendWith(MockitoExtension.class)
public class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleService vehicleService;

    private Vehicle vehicle;

    @BeforeEach
    void setup() {
        vehicle = new Vehicle();
        vehicle.setId(1L);
        vehicle.setBrand("Toyota");
        vehicle.setModel("Corolla");
        vehicle.setYear(2020);
        vehicle.setPrice(BigDecimal.valueOf(100000));
        vehicle.setColor("Black");
        vehicle.setDeleted(false);
    }

    @Test
    void findById_shouldReturnVehicle_whenExists() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));

        Vehicle result = vehicleService.findById(1L);

        assertEquals(vehicle, result);
    }

    @Test
    void findById_shouldThrow_whenNotExists() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(VehicleNotFoundException.class, () -> vehicleService.findById(1L));
    }

    @Test
    void create_shouldSaveVehicleWithDeletedFalse() {
        VehicleRequestDTO dto = new VehicleRequestDTO("Honda", "Civic", "Blue", 2023, new BigDecimal("80000"));

        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(i -> {
            Vehicle v = i.getArgument(0);
            v.setId(99L);
            return v;
        });

        Vehicle created = vehicleService.create(dto);

        assertNotNull(created.getId());
        assertFalse(created.isDeleted());
        verify(vehicleRepository).save(any(Vehicle.class));
    }

    @Test
    void update_shouldModifyExistingVehicle() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(vehicle);

        VehicleRequestDTO updateData = new VehicleRequestDTO("UpdatedBrand", "UpdatedModel", "Red", 2025, BigDecimal.valueOf(999));

        Vehicle result = vehicleService.update(1L, updateData);

        assertEquals("UpdatedBrand", result.getBrand());
        assertEquals("UpdatedModel", result.getModel());
        assertEquals(2025, result.getYear());
        assertEquals(BigDecimal.valueOf(999), result.getPrice());
        assertEquals("Red", result.getColor());

        verify(vehicleRepository).save(vehicle);
    }

    @Test
    void update_shouldThrow_whenNotFound() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.empty());

        VehicleRequestDTO updateData = new VehicleRequestDTO("Brand", "Model", "Color", 2023, new BigDecimal("50000"));

        assertThrows(VehicleNotFoundException.class, () -> vehicleService.update(1L, updateData));
    }

    @Test
    void delete_shouldSetDeletedTrue() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));

        vehicleService.delete(1L);

        verify(vehicleRepository).delete(vehicle);
    }

    @Test
    void delete_shouldThrow_whenNotFound() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(VehicleNotFoundException.class, () -> vehicleService.delete(1L));
    }

}
