package com.inventory.repository;

import com.inventory.model.Category;
import com.inventory.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("InMemoryProductRepository")
class InMemoryProductRepositoryTest {

    private InMemoryProductRepository repository;

    @BeforeEach
    void setUp() {
        // Cada test arranca con un repositorio limpio
        repository = new InMemoryProductRepository();
    }

    // ── save ──────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("save()")
    class SaveTest {

        @Test
        @DisplayName("guarda un producto y lo devuelve")
        void shouldSaveAndReturnProduct() {
            Product p = buildProduct("Laptop", Category.ELECTRONICS);
            Product saved = repository.save(p);
            assertSame(p, saved);
        }

        @Test
        @DisplayName("sobreescribe si el ID ya existe")
        void shouldOverwriteExistingProduct() {
            Product original = Product.builder()
                    .id("fixed-id").name("Old").category(Category.OTHER).price(BigDecimal.ONE).build();
            Product updated  = Product.builder()
                    .id("fixed-id").name("New").category(Category.OTHER).price(BigDecimal.TEN).build();

            repository.save(original);
            repository.save(updated);

            assertEquals(1, repository.count());
            assertEquals("New", repository.findById("fixed-id").get().getName());
        }

        @Test
        @DisplayName("lanza NullPointerException si el producto es nulo")
        void shouldThrowWhenProductIsNull() {
            assertThrows(NullPointerException.class, () -> repository.save(null));
        }
    }

    // ── findById ──────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("findById()")
    class FindByIdTest {

        @Test
        @DisplayName("devuelve Optional con el producto si existe")
        void shouldReturnProductWhenExists() {
            Product p = repository.save(buildProduct("Book", Category.BOOKS));

            Optional<Product> result = repository.findById(p.getId());

            assertTrue(result.isPresent());
            assertEquals(p.getId(), result.get().getId());
        }

        @Test
        @DisplayName("devuelve Optional vacío si no existe")
        void shouldReturnEmptyWhenNotFound() {
            Optional<Product> result = repository.findById("non-existent-id");
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("lanza NullPointerException si el id es nulo")
        void shouldThrowWhenIdIsNull() {
            assertThrows(NullPointerException.class, () -> repository.findById(null));
        }
    }

    // ── findAll ───────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("findAll()")
    class FindAllTest {

        @Test
        @DisplayName("devuelve lista vacía cuando no hay productos")
        void shouldReturnEmptyList() {
            assertTrue(repository.findAll().isEmpty());
        }

        @Test
        @DisplayName("devuelve todos los productos guardados")
        void shouldReturnAllProducts() {
            repository.save(buildProduct("A", Category.BOOKS));
            repository.save(buildProduct("B", Category.FOOD));
            repository.save(buildProduct("C", Category.TOOLS));

            assertEquals(3, repository.findAll().size());
        }

        @Test
        @DisplayName("la lista devuelta es inmutable")
        void shouldReturnImmutableList() {
            repository.save(buildProduct("X", Category.OTHER));
            List<Product> all = repository.findAll();

            assertThrows(UnsupportedOperationException.class, () -> all.add(buildProduct("Y", Category.OTHER)));
        }
    }

    // ── findByCategory ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("findByCategory()")
    class FindByCategoryTest {

        @Test
        @DisplayName("devuelve solo los productos de la categoría indicada")
        void shouldReturnOnlyMatchingCategory() {
            repository.save(buildProduct("Laptop", Category.ELECTRONICS));
            repository.save(buildProduct("Tablet", Category.ELECTRONICS));
            repository.save(buildProduct("Shirt",  Category.CLOTHING));

            List<Product> electronics = repository.findByCategory(Category.ELECTRONICS);

            assertEquals(2, electronics.size());
            assertTrue(electronics.stream().allMatch(p -> p.getCategory() == Category.ELECTRONICS));
        }

        @Test
        @DisplayName("devuelve lista vacía si no hay productos en esa categoría")
        void shouldReturnEmptyWhenNoneInCategory() {
            repository.save(buildProduct("Book", Category.BOOKS));
            assertTrue(repository.findByCategory(Category.FOOD).isEmpty());
        }
    }

    // ── deleteById ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("deleteById()")
    class DeleteByIdTest {

        @Test
        @DisplayName("elimina el producto y devuelve true")
        void shouldDeleteAndReturnTrue() {
            Product p = repository.save(buildProduct("X", Category.OTHER));
            assertTrue(repository.deleteById(p.getId()));
            assertFalse(repository.existsById(p.getId()));
        }

        @Test
        @DisplayName("devuelve false si el id no existe")
        void shouldReturnFalseWhenNotFound() {
            assertFalse(repository.deleteById("ghost-id"));
        }
    }

    // ── count ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("count() devuelve el número correcto de productos")
    void shouldReturnCorrectCount() {
        assertEquals(0, repository.count());
        repository.save(buildProduct("A", Category.BOOKS));
        repository.save(buildProduct("B", Category.BOOKS));
        assertEquals(2, repository.count());
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Product buildProduct(String name, Category category) {
        return Product.builder()
                .name(name)
                .category(category)
                .price(new BigDecimal("9.99"))
                .stock(10)
                .build();
    }
}
