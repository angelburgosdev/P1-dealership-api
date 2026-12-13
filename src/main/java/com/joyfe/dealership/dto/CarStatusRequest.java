package com.joyfe.dealership.dto;

import com.joyfe.dealership.model.CarStatus;

// Cuerpo del PATCH: solo el campo que cambia. Ejemplo: { "status": "SOLD" }
public record CarStatusRequest(CarStatus status) { }
