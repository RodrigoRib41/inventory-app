package com.inventory.repository;

import java.util.List;
import java.util.Optional;

import com.inventory.model.Category;
import com.inventory.model.Product;

/*
 SOLID:
 - Interface Segregation: solo operaciones de persistencia de productos.
 - Dependency Inversion: el servicio depende de esta interfaz, NO de la implementación concreta.
 */
public interface ProductRepository {

    /*
    Guarda o actualiza un producto.
     */
    Product save(Product product);

    /*
    Busca por ID. Devuelve Optional vacío si no existe.
     */
    Optional<Product> findById(String id);

    /*
    Devuelve todos los productos.
     */
    List<Product> findAll();

    /*
    Devuelve productos de una categoría específica.
     */
    List<Product> findByCategory(Category category);

    /*
    Elimina un producto por ID.
     */
    boolean deleteById(String id);

    /*
    ¿Existe un producto con ese ID?
     */
    boolean existsById(String id);

    /*
    Número total de productos distintos.
     */
    int count();
}
