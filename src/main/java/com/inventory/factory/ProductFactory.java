package com.inventory.factory;

import com.inventory.model.Category;
import com.inventory.model.Product;

import java.math.BigDecimal;

/**
 * PATRÓN FACTORY (Creacional)
 *
 * Proporciona métodos de fábrica semánticos para crear productos predefinidos.
 * Oculta la complejidad del Builder y da nombres con intención de negocio.
 *
 * Diferencia con Builder:
 *  - Builder → construyes paso a paso, tienes control total de cada campo.
 *  - Factory → usas un método con nombre de negocio que ya sabe qué construir.
 *
 * SOLID OCP: para añadir un nuevo tipo de producto de fábrica, solo se añade
 * un nuevo método aquí, sin modificar los existentes.
 */
public final class ProductFactory {

    private ProductFactory() {
        // Clase utilitaria: no se instancia
        throw new UnsupportedOperationException("Clase utilitaria, no instanciar");
    }

    /**
     * Crea un libro con valores por defecto razonables.
     */
    public static Product createBook(String title, BigDecimal price) {
        return Product.builder()
                .name(title)
                .category(Category.BOOKS)
                .price(price)
                .stock(10) // stock inicial estándar para libros
                .build();
    }

    /**
     * Crea un artículo electrónico.
     */
    public static Product createElectronics(String name, BigDecimal price, int initialStock) {
        return Product.builder()
                .name(name)
                .category(Category.ELECTRONICS)
                .price(price)
                .stock(initialStock)
                .build();
    }

    /**
     * Crea un producto de ropa con stock estándar de temporada.
     */
    public static Product createClothing(String name, BigDecimal price) {
        return Product.builder()
                .name(name)
                .category(Category.CLOTHING)
                .price(price)
                .stock(50) // más stock para ropa
                .build();
    }

    /**
     * Crea un producto de alimentación.
     */
    public static Product createFood(String name, BigDecimal price, int initialStock) {
        return Product.builder()
                .name(name)
                .category(Category.FOOD)
                .price(price)
                .stock(initialStock)
                .build();
    }

    /**
     * Producto genérico con stock en cero (recién dado de alta, pendiente de recibir).
     */
    public static Product createDraft(String name, Category category, BigDecimal price) {
        return Product.builder()
                .name(name)
                .category(category)
                .price(price)
                .stock(0)
                .build();
    }
}
