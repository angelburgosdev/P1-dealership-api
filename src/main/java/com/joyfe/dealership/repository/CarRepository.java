package com.joyfe.dealership.repository;

import com.joyfe.dealership.model.Car;

import java.util.List;

public interface CarRepository extends Repository<Car, Long> {

    // Consultas propias
    List<Car> findByDealershipId(Long dealershipId);

    long countByDealershipId(Long dealershipId);
}
