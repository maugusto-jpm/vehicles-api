package com.tinnova.vehiclesapi.services.v1;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.tinnova.vehiclesapi.dtos.v1.VehicleRequestDTO;
import com.tinnova.vehiclesapi.entities.Vehicle;
import com.tinnova.vehiclesapi.exceptions.ResourceNotFoundException;
import com.tinnova.vehiclesapi.repositories.VehicleRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

import static com.tinnova.vehiclesapi.repositories.specifications.VehicleSpecifications.*;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleService {

    @Autowired
    private final VehicleRepository vehicleRepository;

    @Transactional(readOnly = true)
    public List<Vehicle> findAll(
            String brand,
            Integer year,
            String color,
            BigDecimal minPrice,
            BigDecimal maxPrice
    ) {
        Specification<Vehicle> spec =
            hasBrand(brand)
            .and(hasYear(year))
            .and(hasColor(color))
            .and(priceBetween(minPrice, maxPrice));

        return vehicleRepository.findAll(spec);
    }

    @Transactional(readOnly = true)
    public Vehicle findById(Long id) {
        return
            vehicleRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Vehicle not found with id: " + id)
            );
    }

    public Vehicle create(VehicleRequestDTO dto) {
        Vehicle vehicle = new Vehicle();
        vehicle.setBrand(dto.brand());
        vehicle.setModel(dto.model());
        vehicle.setColor(dto.color());
        vehicle.setYear(dto.year());
        vehicle.setPrice(dto.price());

        return vehicleRepository.save(vehicle);
    }

    public Vehicle update(Long id, VehicleRequestDTO dto) {
        Vehicle vehicle = findById(id);

        vehicle.setBrand(dto.brand());
        vehicle.setModel(dto.model());
        vehicle.setColor(dto.color());
        vehicle.setYear(dto.year());
        vehicle.setPrice(dto.price());

        return vehicleRepository.save(vehicle);
    }

    public Vehicle partialUpdate(Long id, VehicleRequestDTO dto) {
        Vehicle vehicle = findById(id);

        if (dto.brand() != null) vehicle.setBrand(dto.brand());
        if (dto.model() != null) vehicle.setModel(dto.model());
        if (dto.color() != null) vehicle.setColor(dto.color());
        if (dto.year() != null) vehicle.setYear(dto.year());
        if (dto.price() != null) vehicle.setPrice(dto.price());

        return vehicleRepository.save(vehicle);
    }

    public void delete(Long id) {
        Vehicle vehicle = findById(id);
        vehicleRepository.delete(vehicle);
    }

}
