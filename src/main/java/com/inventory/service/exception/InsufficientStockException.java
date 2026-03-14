package com.inventory.service.exception;

/**
 * Excepción de dominio: stock insuficiente para completar la venta.
 */
public class InsufficientStockException extends RuntimeException {

    private final String productId;
    private final int    requested;
    private final int    available;

    public InsufficientStockException(String productId, int requested, int available) {
        super("Stock insuficiente para '%s'. Solicitado: %d, disponible: %d"
                .formatted(productId, requested, available));
        this.productId = productId;
        this.requested = requested;
        this.available = available;
    }

    public String getProductId() { return productId; }
    public int    getRequested() { return requested; }
    public int    getAvailable() { return available; }
}
