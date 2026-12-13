package com.joyfe.dealership.repository;

import com.joyfe.dealership.model.Car;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@org.springframework.stereotype.Repository
public class InMemoryCarRepository implements CarRepository {

    private final Map<Long, Car> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    // Genera el siguiente id. No uso count() + 1 porque si borro un coche,
    // el siguiente id podria repetirse y pisar a otro que ya existe.
    private Long nextId() {
        return sequence.incrementAndGet();
    }

    @Override
    public List<Car> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Car::id))
                .toList();
    }

    @Override
    public Optional<Car> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Car save(Car car) {
        Long id = car.id() != null ? car.id() : nextId();
        Car saved = new Car(id, car.brand(), car.model(), car.fuelType(), car.year(),
                car.price(), car.km(), car.status(), car.dealershipId());
        store.put(id, saved);
        return saved;
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }

    @Override
    public boolean existsById(Long id) {
        return store.containsKey(id);
    }

    @Override
    public List<Car> findByDealershipId(Long dealershipId) {
        return findAll().stream()
                .filter(car -> car.dealershipId().equals(dealershipId))
                .toList();
    }

    @Override
    public long countByDealershipId(Long dealershipId) {
        return store.values().stream()
                .filter(car -> car.dealershipId().equals(dealershipId))
                .count();
    }
}
