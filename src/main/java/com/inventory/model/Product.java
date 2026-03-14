package com.inventory.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidad principal del inventario.
 *
 * Usamos Record de Java 17 para el objeto de valor "inmutable".
 * Para el producto mutable (que se puede actualizar stock/precio),
 * usamos una clase normal con equals/hashCode por id.
 *
 * SOLID -> Single Responsibility: solo representa un producto.
 */
public final class Product {

    private final String id;
    private final String name;
    private final Category category;
    private int stock;
    private BigDecimal price;
    private final LocalDateTime createdAt;

    private Product(Builder builder) {
        this.id        = builder.id;
        this.name      = Objects.requireNonNull(builder.name, "El nombre no puede ser nulo");
        this.category  = Objects.requireNonNull(builder.category, "La categoría no puede ser nula");
        this.stock     = builder.stock;
        this.price     = Objects.requireNonNull(builder.price, "El precio no puede ser nulo");
        this.createdAt = builder.createdAt;

        if (this.stock < 0)        throw new IllegalArgumentException("El stock no puede ser negativo");
        if (this.price.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("El precio no puede ser negativo");
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String          getId()        { return id; }
    public String          getName()      { return name; }
    public Category        getCategory()  { return category; }
    public int             getStock()     { return stock; }
    public BigDecimal      getPrice()     { return price; }
    public LocalDateTime   getCreatedAt() { return createdAt; }

    // ── Operaciones de negocio ────────────────────────────────────────────────

    /**
     * Reduce el stock. Lanza excepción si no hay suficiente.
     */
    public void reduceStock(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("La cantidad debe ser positiva");
        if (this.stock < amount) throw new IllegalStateException(
                "Stock insuficiente. Disponible: " + this.stock + ", solicitado: " + amount);
        this.stock -= amount;
    }

    /**
     * Aumenta el stock (recepción de mercancía).
     */
    public void addStock(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("La cantidad debe ser positiva");
        this.stock += amount;
    }

    /**
     * Actualiza el precio.
     */
    public void updatePrice(BigDecimal newPrice) {
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("El precio debe ser mayor o igual a 0");
        this.price = newPrice;
    }

    public boolean isLowStock(int threshold) {
        return this.stock <= threshold;
    }

    // ── equals / hashCode / toString ──────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product p)) return false;
        return Objects.equals(id, p.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Product{id='%s', name='%s', category=%s, stock=%d, price=%s}"
                .formatted(id, name, category, stock, price);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PATRÓN BUILDER (Creacional)
    // Permite construir objetos Product paso a paso con validación en el build().
    // ══════════════════════════════════════════════════════════════════════════

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private String        id        = UUID.randomUUID().toString();
        private String        name;
        private Category      category;
        private int           stock     = 0;
        private BigDecimal    price;
        private LocalDateTime createdAt = LocalDateTime.now();

        private Builder() {}

        public Builder id(String id)               { this.id = id;               return this; }
        public Builder name(String name)           { this.name = name;           return this; }
        public Builder category(Category cat)      { this.category = cat;        return this; }
        public Builder stock(int stock)            { this.stock = stock;         return this; }
        public Builder price(BigDecimal price)     { this.price = price;         return this; }
        public Builder price(String price)         { this.price = new BigDecimal(price); return this; }
        public Builder createdAt(LocalDateTime dt) { this.createdAt = dt;        return this; }

        public Product build() { return new Product(this); }
    }
}
