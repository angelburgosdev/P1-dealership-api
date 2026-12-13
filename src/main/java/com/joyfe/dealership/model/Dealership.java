package com.joyfe.dealership.model;

// Recurso principal: texto, número, enum y boolean (además del id)
public record Dealership(Long id, String name, String city, int foundedYear,
                         DealershipType type, boolean active) { }
