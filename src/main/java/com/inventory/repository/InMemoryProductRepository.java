package com.inventory.repository;

import com.inventory.model.Category;
import com.inventory.model.Product;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Implementación en memoria del repositorio.
 * sin tocar el servicio — eso es Dependency Inversion en acción.
 * ConcurrentHashMap: thread-safe para acceso concurrente básico.
 *
 */
public class InMemoryProductRepository implements ProductRepository {

    // Genérico: Map<K,V> con tipos concretos → el compilador valida en compile-time
    private final Map<String, Product> store = new ConcurrentHashMap<>();

    @Override
    public Product save(Product product) {
        Objects.requireNonNull(product, "El producto no puede ser nulo");
        store.put(product.getId(), product);
        return product;
    }

    @Override
    public Optional<Product> findById(String id) {
        Objects.requireNonNull(id, "El id no puede ser nulo");
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Product> findAll() {
        // Devolvemos copia inmutable para evitar modificaciones externas
        return List.copyOf(store.values());
    }

    @Override
    public List<Product> findByCategory(Category category) {
        Objects.requireNonNull(category, "La categoría no puede ser nula");
        // Stream API: filter + collect
        return store.values().stream()
                .filter(p -> p.getCategory() == category)
                .collect(Collectors.toUnmodifiableList());
    }

    @Override
    public boolean deleteById(String id) {
        Objects.requireNonNull(id, "El id no puede ser nulo");
        return store.remove(id) != null;
    }

    @Override
    public boolean existsById(String id) {
        Objects.requireNonNull(id, "El id no puede ser nulo");
        return store.containsKey(id);
    }

    @Override
    public int count() {
        return store.size();
    }
}
