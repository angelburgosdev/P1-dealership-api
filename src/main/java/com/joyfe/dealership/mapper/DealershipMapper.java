package com.joyfe.dealership.mapper;

import com.joyfe.dealership.dto.DealershipRequest;
import com.joyfe.dealership.dto.DealershipResponse;
import com.joyfe.dealership.model.Dealership;
import org.springframework.stereotype.Component;

@Component
public class DealershipMapper {

    // id = null al crear (lo asigna el repositorio); id existente al reemplazar (PUT)
    public Dealership toModel(Long id, DealershipRequest request) {
        return new Dealership(id, request.name(), request.city(), request.foundedYear(),
                request.type(), request.active());
    }

    public DealershipResponse toResponse(Dealership dealership) {
        return new DealershipResponse(dealership.id(), dealership.name(), dealership.city(),
                dealership.foundedYear(), dealership.type(), dealership.active());
    }
}
