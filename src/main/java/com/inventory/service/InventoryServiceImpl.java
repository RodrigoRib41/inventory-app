package com.inventory.service;

import com.inventory.model.Category;
import com.inventory.model.InventoryReport;
import com.inventory.model.Product;
import com.inventory.repository.ProductRepository;
import com.inventory.service.exception.InsufficientStockException;
import com.inventory.service.exception.ProductNotFoundException;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Implementación del servicio de inventario.
 *
 * SOLID aplicado:
 *  - SRP: solo lógica de negocio del inventario.
 *  - OCP: para añadir nueva lógica (ej. descuentos), extendemos o decoramos sin tocar esto.
 *  - DIP: recibe ProductRepository por constructor → inyección de dependencias manual.
 *        En Fase 2 Spring lo hará automáticamente con @Autowired / @Service.
 *
 * STREAMS + OPTIONAL usados extensamente:
 *  - Optional.orElseThrow() en vez de if (product == null) throw ...
 *  - Stream.filter / .map / .reduce / .sorted en los métodos de consulta.
 */
public class InventoryServiceImpl implements InventoryService {

    // Dependencia inyectada → DIP (Dependency Inversion Principle)
    private final ProductRepository repository;

    public InventoryServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    // ── CRUD ─────────────────────────────────────────────────────────────────

    @Override
    public Product addProduct(String name, Category category, int initialStock, BigDecimal price) {
        Product product = Product.builder()
                .name(name)
                .category(category)
                .stock(initialStock)
                .price(price)
                .build();
        return repository.save(product);
    }

    @Override
    public Optional<Product> findProduct(String id) {
        return repository.findById(id);
    }

    @Override
    public List<Product> listAll() {
        // Ordenados por nombre para facilitar la lectura en consola
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Product::getName))
                .toList(); // Java 16+ toList() → lista inmutable
    }

    @Override
    public List<Product> listByCategory(Category category) {
        return repository.findByCategory(category).stream()
                .sorted(Comparator.comparing(Product::getName))
                .toList();
    }

    @Override
    public boolean removeProduct(String id) {
        return repository.deleteById(id);
    }

    // ── Operaciones de Stock ──────────────────────────────────────────────────

    @Override
    public Product sellProduct(String productId, int quantity) {
        // Optional.orElseThrow → sustituye el clásico if (p == null) throw new ...
        Product product = repository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if (product.getStock() < quantity) {
            throw new InsufficientStockException(productId, quantity, product.getStock());
        }

        product.reduceStock(quantity);
        return repository.save(product);
    }

    @Override
    public Product restockProduct(String productId, int quantity) {
        Product product = repository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        product.addStock(quantity);
        return repository.save(product);
    }

    // ── Búsqueda ──────────────────────────────────────────────────────────────

    @Override
    public List<Product> findLowStock(int threshold) {
        return repository.findAll().stream()
                .filter(p -> p.isLowStock(threshold))
                .sorted(Comparator.comparingInt(Product::getStock)) // los más críticos primero
                .toList();
    }

    @Override
    public List<Product> searchByName(String query) {
        if (query == null || query.isBlank()) return listAll();

        String lowerQuery = query.toLowerCase().trim();
        return repository.findAll().stream()
                .filter(p -> p.getName().toLowerCase().contains(lowerQuery))
                .sorted(Comparator.comparing(Product::getName))
                .toList();
    }

    // ── Reporting ─────────────────────────────────────────────────────────────

    @Override
    public InventoryReport generateReport() {
        List<Product> all = repository.findAll();

        if (all.isEmpty()) return InventoryReport.empty();

        int totalProducts = all.size();

        // Stream.mapToInt + sum → suma de stocks
        int totalStock = all.stream()
                .mapToInt(Product::getStock)
                .sum();

        // Stream.map + reduce → valor total del inventario (precio × stock)
        BigDecimal totalValue = all.stream()
                .map(p -> p.getPrice().multiply(BigDecimal.valueOf(p.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Stream.filter + count → productos con poco stock (< 5 unidades)
        int lowStockCount = (int) all.stream()
                .filter(p -> p.isLowStock(5))
                .count();

        // Stream.filter + count → productos sin stock
        int outOfStockCount = (int) all.stream()
                .filter(p -> p.getStock() == 0)
                .count();

        return new InventoryReport(totalProducts, totalStock, totalValue, lowStockCount, outOfStockCount);
    }
}
