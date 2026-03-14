package com.inventory.service;

import com.inventory.model.Category;
import com.inventory.model.InventoryReport;
import com.inventory.model.Product;
import com.inventory.repository.ProductRepository;
import com.inventory.service.exception.InsufficientStockException;
import com.inventory.service.exception.ProductNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests del servicio usando Mockito para aislar el repositorio.
 *
 * @ExtendWith(MockitoExtension.class) → integra Mockito con JUnit 5.
 * @Mock → crea un mock del repositorio (no toca el repositorio real).
 * @InjectMocks → crea InventoryServiceImpl inyectando el mock automáticamente.
 *
 * Esto es la esencia del Unit Testing: probar el servicio en AISLAMIENTO,
 * sin depender de implementaciones concretas de sus colaboradores.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("InventoryServiceImpl")
class InventoryServiceImplTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private InventoryServiceImpl service;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .id("prod-001")
                .name("Laptop")
                .category(Category.ELECTRONICS)
                .stock(10)
                .price(new BigDecimal("999.99"))
                .build();
    }

    // ── addProduct ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("addProduct()")
    class AddProductTest {

        @Test
        @DisplayName("crea y guarda el producto a través del repositorio")
        void shouldSaveProductViaRepository() {
            // Arrange: cuando se llame a save con cualquier Product, devuelve sampleProduct
            when(repository.save(any(Product.class))).thenReturn(sampleProduct);

            // Act
            Product result = service.addProduct("Laptop", Category.ELECTRONICS, 10, new BigDecimal("999.99"));

            // Assert
            assertNotNull(result);
            // Verificamos que el repositorio fue llamado exactamente una vez
            verify(repository, times(1)).save(any(Product.class));
        }
    }

    // ── findProduct ───────────────────────────────────────────────────────────

    @Nested
    @DisplayName("findProduct()")
    class FindProductTest {

        @Test
        @DisplayName("devuelve Optional con producto cuando existe")
        void shouldReturnProductWhenFound() {
            when(repository.findById("prod-001")).thenReturn(Optional.of(sampleProduct));

            Optional<Product> result = service.findProduct("prod-001");

            assertTrue(result.isPresent());
            assertEquals("Laptop", result.get().getName());
        }

        @Test
        @DisplayName("devuelve Optional vacío cuando no existe")
        void shouldReturnEmptyWhenNotFound() {
            when(repository.findById("ghost")).thenReturn(Optional.empty());

            Optional<Product> result = service.findProduct("ghost");

            assertTrue(result.isEmpty());
        }
    }

    // ── sellProduct ───────────────────────────────────────────────────────────

    @Nested
    @DisplayName("sellProduct()")
    class SellProductTest {

        @Test
        @DisplayName("reduce el stock y guarda el producto actualizado")
        void shouldReduceStockAndSave() {
            when(repository.findById("prod-001")).thenReturn(Optional.of(sampleProduct));
            when(repository.save(sampleProduct)).thenReturn(sampleProduct);

            Product result = service.sellProduct("prod-001", 3);

            assertEquals(7, result.getStock()); // 10 - 3 = 7
            verify(repository).save(sampleProduct);
        }

        @Test
        @DisplayName("lanza ProductNotFoundException si el producto no existe")
        void shouldThrowWhenProductNotFound() {
            when(repository.findById("missing")).thenReturn(Optional.empty());

            assertThrows(ProductNotFoundException.class,
                    () -> service.sellProduct("missing", 1));

            // Verifica que NUNCA se llamó a save (no se guardó nada)
            verify(repository, never()).save(any());
        }

        @Test
        @DisplayName("lanza InsufficientStockException si el stock es insuficiente")
        void shouldThrowWhenInsufficientStock() {
            when(repository.findById("prod-001")).thenReturn(Optional.of(sampleProduct));

            assertThrows(InsufficientStockException.class,
                    () -> service.sellProduct("prod-001", 999));

            verify(repository, never()).save(any());
        }
    }

    // ── restockProduct ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("restockProduct()")
    class RestockProductTest {

        @Test
        @DisplayName("incrementa el stock y guarda")
        void shouldIncreaseStockAndSave() {
            when(repository.findById("prod-001")).thenReturn(Optional.of(sampleProduct));
            when(repository.save(sampleProduct)).thenReturn(sampleProduct);

            Product result = service.restockProduct("prod-001", 5);

            assertEquals(15, result.getStock()); // 10 + 5 = 15
            verify(repository).save(sampleProduct);
        }

        @Test
        @DisplayName("lanza ProductNotFoundException si no existe")
        void shouldThrowWhenNotFound() {
            when(repository.findById("nope")).thenReturn(Optional.empty());

            assertThrows(ProductNotFoundException.class,
                    () -> service.restockProduct("nope", 5));
        }
    }

    // ── findLowStock ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("findLowStock()")
    class LowStockTest {

        @Test
        @DisplayName("devuelve solo los productos por debajo del umbral, ordenados por stock")
        void shouldReturnLowStockProductsSorted() {
            Product lowP1 = Product.builder().id("low1").name("Z").category(Category.FOOD)
                    .price(BigDecimal.ONE).stock(2).build();
            Product lowP2 = Product.builder().id("low2").name("A").category(Category.FOOD)
                    .price(BigDecimal.ONE).stock(1).build();
            Product okP   = Product.builder().id("ok1").name("B").category(Category.FOOD)
                    .price(BigDecimal.ONE).stock(100).build();

            when(repository.findAll()).thenReturn(List.of(lowP1, lowP2, okP));

            List<Product> result = service.findLowStock(5);

            assertEquals(2, result.size());
            assertEquals(1, result.get(0).getStock()); // el de stock 1 primero
            assertEquals(2, result.get(1).getStock());
        }

        @Test
        @DisplayName("devuelve lista vacía si todos tienen stock suficiente")
        void shouldReturnEmptyWhenAllSufficient() {
            when(repository.findAll()).thenReturn(List.of(sampleProduct)); // stock 10 > threshold 5

            List<Product> result = service.findLowStock(5);

            assertTrue(result.isEmpty());
        }
    }

    // ── searchByName ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("searchByName()")
    class SearchByNameTest {

        @Test
        @DisplayName("filtra por nombre sin distinción de mayúsculas")
        void shouldFilterCaseInsensitive() {
            Product p1 = Product.builder().id("1").name("Laptop Pro").category(Category.ELECTRONICS)
                    .price(BigDecimal.ONE).stock(1).build();
            Product p2 = Product.builder().id("2").name("Teclado USB").category(Category.ELECTRONICS)
                    .price(BigDecimal.ONE).stock(1).build();

            when(repository.findAll()).thenReturn(List.of(p1, p2));

            List<Product> result = service.searchByName("laptop");

            assertEquals(1, result.size());
            assertEquals("Laptop Pro", result.get(0).getName());
        }

        @Test
        @DisplayName("devuelve todos si la query está vacía")
        void shouldReturnAllWhenQueryIsBlank() {
            when(repository.findAll()).thenReturn(List.of(sampleProduct));

            List<Product> result = service.searchByName("  ");

            assertEquals(1, result.size());
        }
    }

    // ── generateReport ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("generateReport()")
    class GenerateReportTest {

        @Test
        @DisplayName("devuelve reporte vacío cuando no hay productos")
        void shouldReturnEmptyReportWhenNoProducts() {
            when(repository.findAll()).thenReturn(List.of());

            InventoryReport report = service.generateReport();

            assertEquals(InventoryReport.empty(), report);
        }

        @Test
        @DisplayName("calcula correctamente el total, valor y conteo de bajo stock")
        void shouldCalculateCorrectly() {
            Product p1 = Product.builder().id("1").name("A").category(Category.ELECTRONICS)
                    .price(new BigDecimal("100.00")).stock(10).build();
            Product p2 = Product.builder().id("2").name("B").category(Category.FOOD)
                    .price(new BigDecimal("5.00")).stock(2).build(); // low stock
            Product p3 = Product.builder().id("3").name("C").category(Category.CLOTHING)
                    .price(new BigDecimal("20.00")).stock(0).build(); // out of stock

            when(repository.findAll()).thenReturn(List.of(p1, p2, p3));

            InventoryReport report = service.generateReport();

            assertEquals(3,   report.totalProducts());
            assertEquals(12,  report.totalStock());              // 10+2+0
            assertEquals(new BigDecimal("1010.00"), report.totalValue()); // 1000+10+0
            assertEquals(2,   report.lowStockCount());           // p2 (2≤5) y p3 (0≤5)
            assertEquals(1,   report.outOfStockCount());         // p3
        }
    }
}
