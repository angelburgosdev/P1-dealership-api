package com.joyfe.dealership.dto;

import com.joyfe.dealership.model.CarStatus;
import com.joyfe.dealership.model.FuelType;

// dealershipName no está en el modelo Car: lo añade el servicio para que el cliente no tenga que pedirlo aparte.
public record CarResponse(Long id, String brand, String model, FuelType fuelType, int year,
                          double price, int km, CarStatus status,
                          Long dealershipId, String dealershipName) { }
