package com.joyfe.dealership.service;

import com.joyfe.dealership.dto.CarResponse;
import com.joyfe.dealership.dto.DealershipRequest;
import com.joyfe.dealership.dto.DealershipResponse;
import com.joyfe.dealership.dto.DealershipStatsResponse;
import com.joyfe.dealership.exception.DealershipAlreadyExistsException;
import com.joyfe.dealership.exception.DealershipHasCarsException;
import com.joyfe.dealership.exception.DealershipNotFoundException;
import com.joyfe.dealership.exception.InvalidDataException;
import com.joyfe.dealership.mapper.CarMapper;
import com.joyfe.dealership.mapper.DealershipMapper;
import com.joyfe.dealership.model.Car;
import com.joyfe.dealership.model.CarStatus;
import com.joyfe.dealership.model.Dealership;
import com.joyfe.dealership.model.FuelType;
import com.joyfe.dealership.repository.CarRepository;
import com.joyfe.dealership.repository.DealershipRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DealershipService {

    private final DealershipRepository dealershipRepository;
    private final CarRepository carRepository;
    private final DealershipMapper dealershipMapper;
    private final CarMapper carMapper;

    // Inyección por constructor: Spring nos pasa los beans al crear el servicio
    public DealershipService(DealershipRepository dealershipRepository, CarRepository carRepository,
                             DealershipMapper dealershipMapper, CarMapper carMapper) {
        this.dealershipRepository = dealershipRepository;
        this.carRepository = carRepository;
        this.dealershipMapper = dealershipMapper;
        this.carMapper = carMapper;
    }

    public List<DealershipResponse> findAll() {
        return dealershipRepository.findAll().stream()
                .map(dealershipMapper::toResponse)
                .toList();
    }

    public DealershipResponse findById(Long id) {
        return dealershipMapper.toResponse(getDealership(id));
    }

    public DealershipResponse create(DealershipRequest request) {
        validate(request);
        if (dealershipRepository.findByNameIgnoreCase(request.name()).isPresent()) {
            throw new DealershipAlreadyExistsException(request.name());
        }
        Dealership saved = dealershipRepository.save(dealershipMapper.toModel(null, request));
        return dealershipMapper.toResponse(saved);
    }

    public DealershipResponse replace(Long id, DealershipRequest request) {
        getDealership(id); // 404 si no existe
        validate(request);
        // 409 solo si el nombre lo tiene OTRO concesionario (mantener su propio nombre está permitido)
        dealershipRepository.findByNameIgnoreCase(request.name())
                .filter(other -> !other.id().equals(id))
                .ifPresent(other -> {
                    throw new DealershipAlreadyExistsException(request.name());
                });
        Dealership saved = dealershipRepository.save(dealershipMapper.toModel(id, request));
        return dealershipMapper.toResponse(saved);
    }

    public void delete(Long id) {
        getDealership(id);
        long carCount = carRepository.countByDealershipId(id);
        if (carCount > 0) {
            throw new DealershipHasCarsException(id, carCount);
        }
        dealershipRepository.deleteById(id);
    }

    // Subrecurso: GET /dealerships/{id}/cars
    public List<CarResponse> findCars(Long id) {
        Dealership dealership = getDealership(id);
        return carRepository.findByDealershipId(id).stream()
                .map(car -> carMapper.toResponse(car, dealership.name()))
                .toList();
    }

    // Ampliación: resumen calculado con Streams
    public DealershipStatsResponse getStats(Long id) {
        Dealership dealership = getDealership(id);
        List<Car> cars = carRepository.findByDealershipId(id);

        long availableCars = cars.stream()
                .filter(car -> car.status() == CarStatus.AVAILABLE)
                .count();

        Map<FuelType, Long> carsByFuelType = cars.stream()
                .collect(Collectors.groupingBy(Car::fuelType, Collectors.counting()));

        double averagePrice = cars.stream()
                .mapToDouble(Car::price)
                .average()
                .orElse(0);

        return new DealershipStatsResponse(id, dealership.name(), cars.size(), availableCars,
                carsByFuelType, Math.round(averagePrice * 100) / 100.0);
    }

    private Dealership getDealership(Long id) {
        return dealershipRepository.findById(id)
                .orElseThrow(() -> new DealershipNotFoundException(id));
    }

    private void validate(DealershipRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new InvalidDataException("El nombre del concesionario es obligatorio");
        }
        if (request.type() == null) {
            throw new InvalidDataException("El tipo del concesionario es obligatorio (NEW, USED o MULTIBRAND)");
        }
    }
}
