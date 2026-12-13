package com.joyfe.dealership.controller;

import com.joyfe.dealership.dto.CarResponse;
import com.joyfe.dealership.dto.DealershipRequest;
import com.joyfe.dealership.dto.DealershipResponse;
import com.joyfe.dealership.dto.DealershipStatsResponse;
import com.joyfe.dealership.service.DealershipService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

// El controller solo traduce HTTP: recibe la petición, llama al servicio y elige el código de estado
@RestController
@RequestMapping("/api/v1/dealerships")
public class DealershipController {

    private final DealershipService dealershipService;

    public DealershipController(DealershipService dealershipService) {
        this.dealershipService = dealershipService;
    }

    // 1
    @GetMapping
    public List<DealershipResponse> findAll() {
        return dealershipService.findAll();
    }

    // 2
    @GetMapping("/{id}")
    public DealershipResponse findById(@PathVariable Long id) {
        return dealershipService.findById(id);
    }

    // 3 → 201 Created + cabecera Location con la URL del recurso nuevo
    @PostMapping
    public ResponseEntity<DealershipResponse> create(@RequestBody DealershipRequest request) {
        DealershipResponse created = dealershipService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    // 4
    @PutMapping("/{id}")
    public DealershipResponse replace(@PathVariable Long id, @RequestBody DealershipRequest request) {
        return dealershipService.replace(id, request);
    }

    // 5 → 204 No Content, sin cuerpo
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        dealershipService.delete(id);
    }

    // 6 → subrecurso: los coches de un concesionario
    @GetMapping("/{id}/cars")
    public List<CarResponse> findCars(@PathVariable Long id) {
        return dealershipService.findCars(id);
    }

    // Ampliación: resumen con Streams
    @GetMapping("/{id}/stats")
    public DealershipStatsResponse getStats(@PathVariable Long id) {
        return dealershipService.getStats(id);
    }
}
