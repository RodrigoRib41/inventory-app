package com.inventory.model;

/**
 * Categorías del inventario.
 * SOLID -> Open/Closed: para añadir categoría, solo se agrega aquí.
 */
public enum Category {
    ELECTRONICS("Electrónica"),
    CLOTHING("Ropa"),
    FOOD("Alimentación"),
    BOOKS("Libros"),
    TOOLS("Herramientas"),
    OTHER("Otros");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
