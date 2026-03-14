package com.inventory.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("InventoryReport (Record)")
class InventoryReportTest {

    @Test
    @DisplayName("empty() devuelve un reporte con todos los valores en cero")
    void shouldCreateEmptyReport() {
        InventoryReport report = InventoryReport.empty();

        assertEquals(0, report.totalProducts());
        assertEquals(0, report.totalStock());
        assertEquals(BigDecimal.ZERO, report.totalValue());
        assertEquals(0, report.lowStockCount());
        assertEquals(0, report.outOfStockCount());
    }

    @Test
    @DisplayName("crea un reporte válido con datos")
    void shouldCreateReportWithData() {
        InventoryReport report = new InventoryReport(10, 100, new BigDecimal("500.00"), 2, 1);

        assertEquals(10,  report.totalProducts());
        assertEquals(100, report.totalStock());
        assertEquals(new BigDecimal("500.00"), report.totalValue());
        assertEquals(2,   report.lowStockCount());
        assertEquals(1,   report.outOfStockCount());
    }

    @Test
    @DisplayName("lanza excepción si totalProducts es negativo")
    void shouldThrowWhenTotalProductsNegative() {
        assertThrows(IllegalArgumentException.class, () ->
            new InventoryReport(-1, 0, BigDecimal.ZERO, 0, 0));
    }

    @Test
    @DisplayName("lanza excepción si totalValue es nulo")
    void shouldThrowWhenTotalValueNull() {
        assertThrows(IllegalArgumentException.class, () ->
            new InventoryReport(0, 0, null, 0, 0));
    }

    @Test
    @DisplayName("summary() contiene los datos del reporte")
    void shouldContainDataInSummary() {
        InventoryReport report = new InventoryReport(5, 50, new BigDecimal("250.00"), 1, 0);
        String summary = report.summary();

        assertTrue(summary.contains("5"));
        assertTrue(summary.contains("50"));
        assertTrue(summary.contains("250"));
    }

    @Test
    @DisplayName("dos records con los mismos datos son iguales (equals de Record)")
    void shouldBeEqualWithSameData() {
        InventoryReport r1 = new InventoryReport(5, 50, new BigDecimal("100"), 1, 0);
        InventoryReport r2 = new InventoryReport(5, 50, new BigDecimal("100"), 1, 0);
        assertEquals(r1, r2);
    }
}
