package com.tinnova.vehiclesapi.dtos.v1;

import java.math.BigDecimal;

import com.tinnova.vehiclesapi.entities.Vehicle;

public record VehicleResponseDTO(
    Long id,
    String brand,
    String model,
    String color,
    Integer year,
    BigDecimal price
) {

    public static VehicleResponseDTO fromEntity(Vehicle vehicle) {
        return new VehicleResponseDTO(
                vehicle.getId(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getColor(),
                vehicle.getYear(),
                vehicle.getPrice()
        );
    }

}
