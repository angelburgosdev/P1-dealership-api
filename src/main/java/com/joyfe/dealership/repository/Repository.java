package com.joyfe.dealership.repository;

import java.util.List;
import java.util.Optional;

// Contrato genérico de un repositorio: T es el modelo e ID el tipo de su id.
// El servicio depende de esta interfaz, no de la implementación en memoria:
// si mañana guardamos en una base de datos, solo cambia la implementación.
public interface Repository<T, ID> {

    List<T> findAll();

    Optional<T> findById(ID id);

    // Si el id es null, crea (genera un id nuevo); si no, reemplaza el que hay con ese id
    T save(T entity);

    void deleteById(ID id);

    boolean existsById(ID id);
}
