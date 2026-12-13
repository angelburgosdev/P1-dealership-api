package com.joyfe.dealership.repository;

import com.joyfe.dealership.model.Dealership;

import java.util.Optional;

public interface DealershipRepository extends Repository<Dealership, Long> {

    // Consulta propia: para comprobar que el nombre no se repite (409)
    Optional<Dealership> findByNameIgnoreCase(String name);
}
