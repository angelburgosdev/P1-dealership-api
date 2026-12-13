package com.joyfe.dealership.dto;

import com.joyfe.dealership.model.DealershipType;

public record DealershipResponse(Long id, String name, String city, int foundedYear,
                                 DealershipType type, boolean active) { }
