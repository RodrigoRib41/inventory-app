package com.inventory.service;

import com.inventory.model.Category;
import com.inventory.model.InventoryReport;
import com.inventory.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Contrato de la capa de servicio.
 *
 * SOLID:
 *  - Single Responsibility: solo lógica de negocio del inventario.
 *  - Interface Segregation: si hubiera operaciones de reporting muy complejas,
 *    se extraerían a ReportingService.
 *
 * La UI (ConsoleApp) depende de esta interfaz, no de la implementación.
 */
public interface InventoryService {

    // ── CRUD ─────────────────────────────────────────────────────────────────

    Product addProduct(String name, Category category, int initialStock, BigDecimal price);

    Optional<Product> findProduct(String id);

    List<Product> listAll();

    List<Product> listByCategory(Category category);

    boolean removeProduct(String id);

    // ── Operaciones de Stock ──────────────────────────────────────────────────

    /**
     * Registra una venta: reduce el stock del producto.
     * @throws com.inventory.service.exception.ProductNotFoundException si no existe.
     * @throws com.inventory.service.exception.InsufficientStockException si no hay stock.
     */
    Product sellProduct(String productId, int quantity);

    /**
     * Recibe mercancía: aumenta el stock.
     * @throws com.inventory.service.exception.ProductNotFoundException si no existe.
     */
    Product restockProduct(String productId, int quantity);

    // ── Búsqueda y Reportes ───────────────────────────────────────────────────

    List<Product> findLowStock(int threshold);

    List<Product> searchByName(String query);

    InventoryReport generateReport();
}
