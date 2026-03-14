package com.inventory.service.exception;

/**
 * Excepción de dominio: producto no encontrado.
 * Extiende RuntimeException → no obliga al llamador a hacer try/catch
 * (unchecked exception), que es la práctica moderna en Java.
 */
public class ProductNotFoundException extends RuntimeException {

    private final String productId;

    public ProductNotFoundException(String productId) {
        super("Producto no encontrado con id: " + productId);
        this.productId = productId;
    }

    public String getProductId() {
        return productId;
    }
}
