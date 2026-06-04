package com.library.dao;

import java.util.List;
import java.util.Optional;

/**
 * SOLID: Dependency Inversion Principle
 * High-level modules tidak bergantung pada low-level modules,
 * keduanya bergantung pada abstraksi (interface ini).
 *
 * Interface generik untuk semua operasi CRUD (Object Relational Mapping)
 * @param <T> tipe entity
 */
public interface GenericDAO<T> {
    void save(T entity);
    void update(T entity);
    void delete(int id);
    Optional<T> findById(int id);
    List<T> findAll();
}
