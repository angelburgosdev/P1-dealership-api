package com.joyfe.dealership.model;

// Recurso secundario: pertenece a un concesionario (dealershipId).
// fuelType es el enum del filtro; status es el campo que cambia el PATCH.
public record Car(Long id, String brand, String model, FuelType fuelType, int year,
                  double price, int km, CarStatus status, Long dealershipId) { }
