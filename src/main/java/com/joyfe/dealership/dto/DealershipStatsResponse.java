package com.joyfe.dealership.dto;

import com.joyfe.dealership.model.FuelType;

import java.util.Map;

// Resumen calculado con Streams a partir de los coches de un concesionario.
public record DealershipStatsResponse(Long dealershipId, String dealershipName,
                                      long totalCars, long availableCars,
                                      Map<FuelType, Long> carsByFuelType,
                                      double averagePrice) { }
