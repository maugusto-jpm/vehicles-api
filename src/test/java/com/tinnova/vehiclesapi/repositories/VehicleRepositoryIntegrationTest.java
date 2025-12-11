package com.tinnova.vehiclesapi.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;

import com.tinnova.vehiclesapi.config.TestDatabaseConfig;
import com.tinnova.vehiclesapi.entities.Vehicle;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import(TestDatabaseConfig.class)
class VehicleRepositoryIntegrationTest {

    @Autowired
    private VehicleRepository vehicleRepository;

    private Vehicle vehicle1;
    private Vehicle vehicle2;

    @BeforeEach
    void setUp() {
        vehicleRepository.deleteAll();

        vehicle1 = new Vehicle();
        vehicle1.setBrand("Toyota");
        vehicle1.setModel("Corolla");
        vehicle1.setColor("Branco");
        vehicle1.setYear(2020);
        vehicle1.setPrice(new BigDecimal("50000"));
        vehicleRepository.save(vehicle1);

        vehicle2 = new Vehicle();
        vehicle2.setBrand("Honda");
        vehicle2.setModel("Civic");
        vehicle2.setColor("Preto");
        vehicle2.setYear(2021);
        vehicle2.setPrice(new BigDecimal("60000"));
        vehicleRepository.save(vehicle2);
    }

    @Test
    void findAll_shouldIgnoreDeletedVehicles() {
        vehicleRepository.delete(vehicle1);

        List<Vehicle> result = vehicleRepository.findAll();

        assertEquals(1, result.size());
        assertEquals("Honda", result.get(0).getBrand());
    }

    @Test
    void findById_shouldNotFindDeletedVehicle() {
        Long vehicleId = vehicle1.getId();

        vehicleRepository.delete(vehicle1);

        Optional<Vehicle> result = vehicleRepository.findById(vehicleId);

        assertFalse(result.isPresent());
    }

    @Test
    void delete_shouldUseSoftDelete() {
        Long vehicleId = vehicle1.getId();

        vehicleRepository.delete(vehicle1);

        Optional<Vehicle> result = vehicleRepository.findById(vehicleId);
        assertFalse(result.isPresent());

        List<Vehicle> allVehicles = vehicleRepository.findAll();
        assertEquals(1, allVehicles.size());
    }

    @Test
    void save_shouldSetDeletedFalseByDefault() {
        Vehicle newVehicle = new Vehicle();
        newVehicle.setBrand("Ford");
        newVehicle.setModel("Focus");
        newVehicle.setColor("Azul");
        newVehicle.setYear(2022);
        newVehicle.setPrice(new BigDecimal("45000"));

        Vehicle saved = vehicleRepository.save(newVehicle);

        assertFalse(saved.isDeleted());
    }

    @Test
    void findAllWithSpecification_shouldIgnoreDeletedVehicles() {
        vehicleRepository.delete(vehicle1);

        Specification<Vehicle> spec = (root, query, criteriaBuilder) ->
            criteriaBuilder.equal(root.get("brand"), "Honda");

        List<Vehicle> result = vehicleRepository.findAll(spec);

        assertEquals(1, result.size());
        assertEquals("Honda", result.get(0).getBrand());
        assertFalse(result.get(0).isDeleted());
    }

    @Test
    void findAllWithSpecification_shouldNotFindDeletedVehicleEvenIfMatches() {
        vehicleRepository.delete(vehicle1);

        Specification<Vehicle> spec = (root, query, criteriaBuilder) ->
            criteriaBuilder.equal(root.get("brand"), "Toyota");

        List<Vehicle> result = vehicleRepository.findAll(spec);

        assertEquals(0, result.size());
    }
}