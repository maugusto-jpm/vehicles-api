package com.tinnova.vehiclesapi.controllers.v1;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tinnova.vehiclesapi.dtos.v1.VehicleResponseDTO;
import com.tinnova.vehiclesapi.entities.Vehicle;
import com.tinnova.vehiclesapi.services.v1.VehicleService;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehiclesController {

    @Autowired
    private VehicleService vehicleService;

    @GetMapping
    public ResponseEntity<List<VehicleResponseDTO>> findAll(
        @RequestParam(name = "marca", required = false) String brand,
        @RequestParam(name = "ano", required = false) Integer year,
        @RequestParam(name = "cor", required = false) String color,
        @RequestParam(name = "minPreco", required = false) BigDecimal minPrice,
        @RequestParam(name = "maxPreco", required = false) BigDecimal maxPrice
    ) {
        List<VehicleResponseDTO> response =
            vehicleService
            .findAll(brand, year, color, minPrice, maxPrice)
            .stream()
            .map(VehicleResponseDTO::fromEntity)
            .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponseDTO> findById(@PathVariable Long id) {
        Vehicle vehicle = vehicleService.findById(id);
        return ResponseEntity.ok(VehicleResponseDTO.fromEntity(vehicle));
    }

}
