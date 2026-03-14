package com.inventory.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de la entidad Product.
 *
 * Estructura con @Nested classes → agrupa tests por comportamiento.
 * @DisplayName → nombres legibles en el reporte de tests.
 * Patrón AAA: Arrange / Act / Assert en cada test.
 */
@DisplayName("Product")
class ProductTest {

    // ── Builder ───────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Builder")
    class BuilderTest {

        @Test
        @DisplayName("crea producto con todos los campos correctamente")
        void shouldCreateProductWithAllFields() {
            // Arrange + Act
            Product product = Product.builder()
                    .name("Laptop")
                    .category(Category.ELECTRONICS)
                    .stock(10)
                    .price(new BigDecimal("999.99"))
                    .build();

            // Assert
            assertNotNull(product.getId());
            assertEquals("Laptop",              product.getName());
            assertEquals(Category.ELECTRONICS,  product.getCategory());
            assertEquals(10,                    product.getStock());
            assertEquals(new BigDecimal("999.99"), product.getPrice());
            assertNotNull(product.getCreatedAt());
        }

        @Test
        @DisplayName("genera un ID único por cada instancia")
        void shouldGenerateUniqueIds() {
            Product p1 = Product.builder().name("A").category(Category.BOOKS).price(new BigDecimal("1.00")).build();
            Product p2 = Product.builder().name("B").category(Category.BOOKS).price(new BigDecimal("1.00")).build();

            assertNotEquals(p1.getId(), p2.getId());
        }

        @Test
        @DisplayName("lanza NullPointerException si el nombre es nulo")
        void shouldThrowWhenNameIsNull() {
            assertThrows(NullPointerException.class, () ->
                Product.builder()
                        .category(Category.BOOKS)
                        .price(new BigDecimal("1.00"))
                        .build()
            );
        }

        @Test
        @DisplayName("lanza NullPointerException si la categoría es nula")
        void shouldThrowWhenCategoryIsNull() {
            assertThrows(NullPointerException.class, () ->
                Product.builder()
                        .name("X")
                        .price(new BigDecimal("1.00"))
                        .build()
            );
        }

        @Test
        @DisplayName("lanza IllegalArgumentException si el stock es negativo")
        void shouldThrowWhenStockIsNegative() {
            assertThrows(IllegalArgumentException.class, () ->
                Product.builder()
                        .name("X").category(Category.TOOLS)
                        .price(new BigDecimal("1.00"))
                        .stock(-1)
                        .build()
            );
        }

        @Test
        @DisplayName("lanza IllegalArgumentException si el precio es negativo")
        void shouldThrowWhenPriceIsNegative() {
            assertThrows(IllegalArgumentException.class, () ->
                Product.builder()
                        .name("X").category(Category.TOOLS)
                        .price(new BigDecimal("-0.01"))
                        .build()
            );
        }
    }

    // ── reduceStock ───────────────────────────────────────────────────────────

    @Nested
    @DisplayName("reduceStock()")
    class ReduceStockTest {

        @Test
        @DisplayName("reduce el stock correctamente")
        void shouldReduceStock() {
            Product p = buildProduct(10);
            p.reduceStock(3);
            assertEquals(7, p.getStock());
        }

        @Test
        @DisplayName("permite reducir hasta cero")
        void shouldReduceToZero() {
            Product p = buildProduct(5);
            p.reduceStock(5);
            assertEquals(0, p.getStock());
        }

        @Test
        @DisplayName("lanza IllegalStateException si no hay stock suficiente")
        void shouldThrowWhenInsufficientStock() {
            Product p = buildProduct(2);
            assertThrows(IllegalStateException.class, () -> p.reduceStock(3));
        }

        @Test
        @DisplayName("lanza IllegalArgumentException si la cantidad es cero o negativa")
        void shouldThrowWhenAmountIsNotPositive() {
            Product p = buildProduct(10);
            assertThrows(IllegalArgumentException.class, () -> p.reduceStock(0));
            assertThrows(IllegalArgumentException.class, () -> p.reduceStock(-1));
        }
    }

    // ── addStock ──────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("addStock()")
    class AddStockTest {

        @Test
        @DisplayName("aumenta el stock correctamente")
        void shouldAddStock() {
            Product p = buildProduct(5);
            p.addStock(10);
            assertEquals(15, p.getStock());
        }

        @Test
        @DisplayName("lanza IllegalArgumentException si la cantidad es cero o negativa")
        void shouldThrowWhenAmountIsNotPositive() {
            Product p = buildProduct(5);
            assertThrows(IllegalArgumentException.class, () -> p.addStock(0));
            assertThrows(IllegalArgumentException.class, () -> p.addStock(-5));
        }
    }

    // ── isLowStock ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("isLowStock()")
    class LowStockTest {

        @Test
        @DisplayName("devuelve true si el stock es menor o igual al umbral")
        void shouldReturnTrueWhenBelowThreshold() {
            Product p = buildProduct(3);
            assertTrue(p.isLowStock(5));
            assertTrue(p.isLowStock(3));
        }

        @Test
        @DisplayName("devuelve false si el stock supera el umbral")
        void shouldReturnFalseWhenAboveThreshold() {
            Product p = buildProduct(6);
            assertFalse(p.isLowStock(5));
        }
    }

    // ── equals / hashCode ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("equals() y hashCode()")
    class EqualsTest {

        @Test
        @DisplayName("dos productos con el mismo ID son iguales")
        void shouldBeEqualWithSameId() {
            Product p1 = Product.builder().id("abc").name("A").category(Category.BOOKS).price(new BigDecimal("1")).build();
            Product p2 = Product.builder().id("abc").name("B").category(Category.FOOD).price(new BigDecimal("99")).build();
            assertEquals(p1, p2);
            assertEquals(p1.hashCode(), p2.hashCode());
        }

        @Test
        @DisplayName("dos productos con distinto ID son distintos")
        void shouldNotBeEqualWithDifferentId() {
            Product p1 = Product.builder().id("aaa").name("X").category(Category.BOOKS).price(new BigDecimal("1")).build();
            Product p2 = Product.builder().id("bbb").name("X").category(Category.BOOKS).price(new BigDecimal("1")).build();
            assertNotEquals(p1, p2);
        }
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Product buildProduct(int stock) {
        return Product.builder()
                .name("Test Product")
                .category(Category.OTHER)
                .price(new BigDecimal("10.00"))
                .stock(stock)
                .build();
    }
}
