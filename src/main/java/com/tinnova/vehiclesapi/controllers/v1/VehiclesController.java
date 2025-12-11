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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.tinnova.vehiclesapi.dtos.v1.VehicleRequestDTO;
import com.tinnova.vehiclesapi.dtos.v1.VehicleResponseDTO;
import com.tinnova.vehiclesapi.entities.Vehicle;
import com.tinnova.vehiclesapi.services.v1.VehicleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/vehicles")
@Tag(name = "Vehicles", description = "API para gerenciamento de veículos")
public class VehiclesController {

    @Autowired
    private VehicleService vehicleService;

    @GetMapping
    @Operation(summary = "Listar veículos", description = "Retorna lista de veículos com filtros opcionais")
    @ApiResponse(responseCode = "200", description = "Lista de veículos retornada com sucesso")
    public ResponseEntity<List<VehicleResponseDTO>> findAll(
        @Parameter(description = "Filtrar por marca") @RequestParam(name = "marca", required = false) String brand,
        @Parameter(description = "Filtrar por ano") @RequestParam(name = "ano", required = false) Integer year,
        @Parameter(description = "Filtrar por cor") @RequestParam(name = "cor", required = false) String color,
        @Parameter(description = "Preço mínimo") @RequestParam(name = "minPreco", required = false) BigDecimal minPrice,
        @Parameter(description = "Preço máximo") @RequestParam(name = "maxPreco", required = false) BigDecimal maxPrice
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
    @Operation(summary = "Buscar veículo por ID", description = "Retorna um veículo específico pelo ID")
    @ApiResponse(responseCode = "200", description = "Veículo encontrado")
    @ApiResponse(responseCode = "404", description = "Veículo não encontrado")
    public ResponseEntity<VehicleResponseDTO> findById(
        @Parameter(description = "ID do veículo") @PathVariable Long id) {
        Vehicle vehicle = vehicleService.findById(id);
        return ResponseEntity.ok(VehicleResponseDTO.fromEntity(vehicle));
    }

    @PostMapping
    @Operation(summary = "Criar veículo", description = "Cria um novo veículo")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "201", description = "Veículo criado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "401", description = "Não autorizado")
    public ResponseEntity<VehicleResponseDTO> create(
        @Parameter(description = "Dados do veículo") @Valid @RequestBody VehicleRequestDTO dto
    ) {
        Vehicle created = vehicleService.create(dto);
        return
            ResponseEntity
            .status(HttpStatus.CREATED)
            .body(VehicleResponseDTO.fromEntity(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar veículo", description = "Atualiza completamente um veículo")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Veículo atualizado com sucesso")
    @ApiResponse(responseCode = "404", description = "Veículo não encontrado")
    @ApiResponse(responseCode = "401", description = "Não autorizado")
    public ResponseEntity<VehicleResponseDTO> update(
        @Parameter(description = "ID do veículo") @PathVariable Long id,
        @Parameter(description = "Dados do veículo") @Valid @RequestBody VehicleRequestDTO dto
    ) {
        Vehicle updated = vehicleService.update(id, dto);
        return ResponseEntity.ok(VehicleResponseDTO.fromEntity(updated));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Atualização parcial", description = "Atualiza parcialmente um veículo")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "200", description = "Veículo atualizado com sucesso")
    @ApiResponse(responseCode = "404", description = "Veículo não encontrado")
    @ApiResponse(responseCode = "401", description = "Não autorizado")
    public ResponseEntity<VehicleResponseDTO> partialUpdate(
        @Parameter(description = "ID do veículo") @PathVariable Long id,
        @Parameter(description = "Dados parciais do veículo") @RequestBody VehicleRequestDTO dto
    ) {
        Vehicle updated = vehicleService.partialUpdate(id, dto);
        return ResponseEntity.ok(VehicleResponseDTO.fromEntity(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir veículo", description = "Exclui um veículo (soft delete)")
    @SecurityRequirement(name = "basicAuth")
    @ApiResponse(responseCode = "204", description = "Veículo excluído com sucesso")
    @ApiResponse(responseCode = "404", description = "Veículo não encontrado")
    @ApiResponse(responseCode = "401", description = "Não autorizado")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "ID do veículo") @PathVariable Long id) {
        vehicleService.delete(id);
    }

}
