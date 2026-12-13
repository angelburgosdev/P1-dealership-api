package com.joyfe.dealership.dto;

import com.joyfe.dealership.model.FuelType;

// El id no se envía. El status tampoco: al crear, todo coche empieza AVAILABLE.
public record CarRequest(String brand, String model, FuelType fuelType, int year,
                         double price, int km, Long dealershipId) { }
