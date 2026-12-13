package com.joyfe.dealership.repository;

import com.joyfe.dealership.model.Dealership;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

// Nombre completo de la anotación: en este paquete "Repository" ya es nuestra interfaz genérica
@org.springframework.stereotype.Repository
public class InMemoryDealershipRepository implements DealershipRepository {

    // ConcurrentHashMap y AtomicLong: Spring atiende cada petición en un hilo distinto,
    // y con dos peticiones a la vez un HashMap o un contador normal podrían corromperse o repetir ids
    private final Map<Long, Dealership> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    private Long nextId() {
        return sequence.incrementAndGet();
    }

    @Override
    public List<Dealership> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Dealership::id))
                .toList();
    }

    @Override
    public Optional<Dealership> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Dealership save(Dealership dealership) {
        Long id = dealership.id() != null ? dealership.id() : nextId();
        Dealership saved = new Dealership(id, dealership.name(), dealership.city(),
                dealership.foundedYear(), dealership.type(), dealership.active());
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
    public Optional<Dealership> findByNameIgnoreCase(String name) {
        return store.values().stream()
                .filter(d -> d.name().equalsIgnoreCase(name))
                .findFirst();
    }
}
