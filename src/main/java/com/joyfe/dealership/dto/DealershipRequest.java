package com.joyfe.dealership.dto;

import com.joyfe.dealership.model.DealershipType;

// Lo que envía el cliente al crear o reemplazar un concesionario. El id no se envía: lo genera el repositorio.
public record DealershipRequest(String name, String city, int foundedYear,
                                DealershipType type, boolean active) { }
