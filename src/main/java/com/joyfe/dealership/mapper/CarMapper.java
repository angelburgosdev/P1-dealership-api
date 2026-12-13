package com.joyfe.dealership.mapper;

import com.joyfe.dealership.dto.CarRequest;
import com.joyfe.dealership.dto.CarResponse;
import com.joyfe.dealership.model.Car;
import com.joyfe.dealership.model.CarStatus;
import org.springframework.stereotype.Component;

@Component
public class CarMapper {

    // El status no viene en el Request: lo decide el servicio (AVAILABLE al crear, el que tenía al reemplazar)
    public Car toModel(Long id, CarRequest request, CarStatus status) {
        return new Car(id, request.brand(), request.model(), request.fuelType(), request.year(),
                request.price(), request.km(), status, request.dealershipId());
    }

    // El nombre del concesionario lo busca el servicio y nos lo pasa: el mapper no usa repositorios
    public CarResponse toResponse(Car car, String dealershipName) {
        return new CarResponse(car.id(), car.brand(), car.model(), car.fuelType(), car.year(),
                car.price(), car.km(), car.status(), car.dealershipId(), dealershipName);
    }
}
