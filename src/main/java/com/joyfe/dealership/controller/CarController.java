package com.joyfe.dealership.controller;

import com.joyfe.dealership.dto.CarRequest;
import com.joyfe.dealership.dto.CarResponse;
import com.joyfe.dealership.dto.CarStatusRequest;
import com.joyfe.dealership.model.FuelType;
import com.joyfe.dealership.service.CarService;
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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/cars")
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    // 7 → GET /api/v1/cars?fuelType=DIESEL&dealershipId=1 (los dos filtros son opcionales)
    @GetMapping
    public List<CarResponse> findAll(@RequestParam(required = false) FuelType fuelType,
                                     @RequestParam(required = false) Long dealershipId) {
        return carService.findAll(fuelType, dealershipId);
    }

    // 8
    @GetMapping("/{id}")
    public CarResponse findById(@PathVariable Long id) {
        return carService.findById(id);
    }

    // 9 → el dealershipId va en el cuerpo
    @PostMapping
    public ResponseEntity<CarResponse> create(@RequestBody CarRequest request) {
        CarResponse created = carService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    // Ampliación: PUT del secundario
    @PutMapping("/{id}")
    public CarResponse replace(@PathVariable Long id, @RequestBody CarRequest request) {
        return carService.replace(id, request);
    }

    // Ampliación: PATCH del estado → { "status": "SOLD" }
    @PatchMapping("/{id}")
    public CarResponse updateStatus(@PathVariable Long id, @RequestBody CarStatusRequest request) {
        return carService.updateStatus(id, request);
    }

    // 10
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        carService.delete(id);
    }
}
