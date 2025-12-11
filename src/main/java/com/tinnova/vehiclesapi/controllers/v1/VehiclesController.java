package com.tinnova.vehiclesapi.controllers.v1;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.tinnova.vehiclesapi.dtos.v1.VehicleRequestDTO;
import com.tinnova.vehiclesapi.dtos.v1.VehicleResponseDTO;
import com.tinnova.vehiclesapi.entities.Vehicle;
import com.tinnova.vehiclesapi.services.v1.VehicleService;

import jakarta.validation.Valid;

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

    @PostMapping
    public ResponseEntity<VehicleResponseDTO> create(
        @Valid @RequestBody VehicleRequestDTO dto
    ) {
        Vehicle created = vehicleService.create(dto);
        return
            ResponseEntity
            .status(HttpStatus.CREATED)
            .body(VehicleResponseDTO.fromEntity(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponseDTO> update(
        @PathVariable Long id,
        @Valid @RequestBody VehicleRequestDTO dto
    ) {
        Vehicle updated = vehicleService.update(id, dto);
        return ResponseEntity.ok(VehicleResponseDTO.fromEntity(updated));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<VehicleResponseDTO> partialUpdate(
        @PathVariable Long id,
        @RequestBody VehicleRequestDTO dto
    ) {
        Vehicle updated = vehicleService.partialUpdate(id, dto);
        return ResponseEntity.ok(VehicleResponseDTO.fromEntity(updated));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        vehicleService.delete(id);
    }

}
