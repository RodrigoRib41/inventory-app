package com.inventory.model;

import java.math.BigDecimal;

/**
 * Reporte de inventario. Objeto de valor inmutable.
 * Usamos Java 17 Record: genera constructor, getters, equals, hashCode y toString.
 *
 * Un Record es perfecto para DTOs y Value Objects donde no hay lógica mutable.
 */
public record InventoryReport(
        int totalProducts,
        int totalStock,
        BigDecimal totalValue,
        int lowStockCount,
        int outOfStockCount
) {
    // Validación compacta (constructor canónico compacto de Record)
    public InventoryReport {
        if (totalProducts < 0) throw new IllegalArgumentException("totalProducts no puede ser negativo");
        if (totalStock < 0)    throw new IllegalArgumentException("totalStock no puede ser negativo");
        if (totalValue == null || totalValue.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("totalValue debe ser >= 0");
    }

    /**
     * Factory method semántico.
     */
    public static InventoryReport empty() {
        return new InventoryReport(0, 0, BigDecimal.ZERO, 0, 0);
    }

    public String summary() {
        return """
               ╔══════════════════════════════════╗
               ║       RESUMEN DE INVENTARIO      ║
               ╠══════════════════════════════════╣
               ║ Productos distintos : %5d      ║
               ║ Unidades totales    : %5d      ║
               ║ Valor total (€)     : %9.2f ║
               ║ Con poco stock (<5) : %5d      ║
               ║ Sin stock           : %5d      ║
               ╚══════════════════════════════════╝
               """.formatted(totalProducts, totalStock, totalValue, lowStockCount, outOfStockCount);
    }
}
