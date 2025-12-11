package com.tinnova.vehiclesapi.dtos.v1;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VehicleRequestDTO(

    @NotBlank
    @Size(max = 100)
    String brand,

    @NotBlank
    @Size(max = 100)
    String model,

    @Size(max = 50)
    String color,

    @NotNull
    @Min(1886)
    Integer year,

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    BigDecimal price

) {}
