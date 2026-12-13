package com.joyfe.dealership.service;

import com.joyfe.dealership.dto.CarRequest;
import com.joyfe.dealership.dto.CarResponse;
import com.joyfe.dealership.dto.CarStatusRequest;
import com.joyfe.dealership.exception.CarNotFoundException;
import com.joyfe.dealership.exception.DealershipNotFoundException;
import com.joyfe.dealership.exception.InvalidDataException;
import com.joyfe.dealership.mapper.CarMapper;
import com.joyfe.dealership.model.Car;
import com.joyfe.dealership.model.CarStatus;
import com.joyfe.dealership.model.Dealership;
import com.joyfe.dealership.model.FuelType;
import com.joyfe.dealership.repository.CarRepository;
import com.joyfe.dealership.repository.DealershipRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class CarService {

    private static final int MIN_YEAR = 1990;

    private final CarRepository carRepository;
    private final DealershipRepository dealershipRepository;
    private final CarMapper carMapper;

    public CarService(CarRepository carRepository, DealershipRepository dealershipRepository,
                      CarMapper carMapper) {
        this.carRepository = carRepository;
        this.dealershipRepository = dealershipRepository;
        this.carMapper = carMapper;
    }

    // Los dos filtros son opcionales: si llegan a null, no filtran
    public List<CarResponse> findAll(FuelType fuelType, Long dealershipId) {
        return carRepository.findAll().stream()
                .filter(car -> fuelType == null || car.fuelType() == fuelType)
                .filter(car -> dealershipId == null || car.dealershipId().equals(dealershipId))
                .map(this::toResponse)
                .toList();
    }

    public CarResponse findById(Long id) {
        return toResponse(getCar(id));
    }

    public CarResponse create(CarRequest request) {
        validate(request);
        checkDealershipExists(request.dealershipId()); // 404 antes de guardar
        Car saved = carRepository.save(carMapper.toModel(null, request, CarStatus.AVAILABLE));
        return toResponse(saved);
    }

    // Ampliación: PUT del secundario. Reemplaza los datos y mantiene el estado que tenía
    public CarResponse replace(Long id, CarRequest request) {
        Car current = getCar(id);
        validate(request);
        checkDealershipExists(request.dealershipId());
        Car saved = carRepository.save(carMapper.toModel(id, request, current.status()));
        return toResponse(saved);
    }

    // Ampliación: PATCH que cambia solo el estado
    public CarResponse updateStatus(Long id, CarStatusRequest request) {
        Car current = getCar(id);
        if (request.status() == null) {
            throw new InvalidDataException("El estado es obligatorio (AVAILABLE, RESERVED o SOLD)");
        }
        Car updated = new Car(current.id(), current.brand(), current.model(), current.fuelType(),
                current.year(), current.price(), current.km(), request.status(), current.dealershipId());
        return toResponse(carRepository.save(updated));
    }

    public void delete(Long id) {
        getCar(id);
        carRepository.deleteById(id);
    }

    private Car getCar(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new CarNotFoundException(id));
    }

    private void checkDealershipExists(Long dealershipId) {
        if (!dealershipRepository.existsById(dealershipId)) {
            throw new DealershipNotFoundException(dealershipId);
        }
    }

    // Añade el nombre del concesionario a la respuesta
    private CarResponse toResponse(Car car) {
        String dealershipName = dealershipRepository.findById(car.dealershipId())
                .map(Dealership::name)
                .orElse(null);
        return carMapper.toResponse(car, dealershipName);
    }

    // Reglas de negocio del coche (400)
    private void validate(CarRequest request) {
        if (request.brand() == null || request.brand().isBlank()
                || request.model() == null || request.model().isBlank()) {
            throw new InvalidDataException("La marca y el modelo son obligatorios");
        }
        if (request.fuelType() == null) {
            throw new InvalidDataException("El combustible es obligatorio (GASOLINE, DIESEL, HYBRID o ELECTRIC)");
        }
        if (request.dealershipId() == null) {
            throw new InvalidDataException("El id del concesionario (dealershipId) es obligatorio");
        }
        if (request.price() <= 0) {
            throw new InvalidDataException("El precio debe ser mayor que 0");
        }
        if (request.km() < 0) {
            throw new InvalidDataException("Los kilómetros no pueden ser negativos");
        }
        int currentYear = LocalDate.now().getYear();
        if (request.year() < MIN_YEAR || request.year() > currentYear) {
            throw new InvalidDataException("El año debe estar entre " + MIN_YEAR + " y " + currentYear);
        }
    }
}
