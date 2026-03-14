package com.inventory.ui;

import com.inventory.factory.ProductFactory;
import com.inventory.model.Category;
import com.inventory.model.Product;
import com.inventory.repository.InMemoryProductRepository;
import com.inventory.service.InventoryService;
import com.inventory.service.InventoryServiceImpl;
import com.inventory.service.exception.InsufficientStockException;
import com.inventory.service.exception.ProductNotFoundException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Capa de presentación: aplicación de consola.
 *
 * SOLID SRP: esta clase solo maneja la interacción con el usuario.
 * Toda la lógica de negocio está en InventoryService.
 *
 * Nota: La UI no crea instancias de ProductRepository directamente
 * más allá del punto de entrada (main). En Spring, esto lo haría
 * el contenedor de IoC automáticamente.
 */
public class ConsoleApp {

    private final InventoryService service;
    private final Scanner          scanner;
    private boolean                running = true;

    public ConsoleApp(InventoryService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        // Composición de dependencias manual (en Spring: @SpringBootApplication lo hace)
        var repository = new InMemoryProductRepository();
        var service    = new InventoryServiceImpl(repository);
        var app        = new ConsoleApp(service, new Scanner(System.in));

        // Carga datos de ejemplo
        app.loadSampleData();
        app.run();
    }

    public void run() {
        printBanner();
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            handleChoice(choice);
        }
    }

    void handleChoice(String choice) {
        switch (choice) {
            case "1" -> listAllProducts();
            case "2" -> addProduct();
            case "3" -> sellProduct();
            case "4" -> restockProduct();
            case "5" -> searchProduct();
            case "6" -> showLowStock();
            case "7" -> showReport();
            case "8" -> listByCategory();
            case "0" -> {
                println("\n👋 ¡Hasta luego!");
                running = false;
            }
            default  -> println("⚠️  Opción no válida. Elige entre 0 y 8.");
        }
    }

    // ── Acciones ─────────────────────────────────────────────────────────────

    private void listAllProducts() {
        List<Product> products = service.listAll();
        if (products.isEmpty()) {
            println("No hay productos en el inventario.");
            return;
        }
        println("\n📦 INVENTARIO COMPLETO (%d productos)".formatted(products.size()));
        println("─".repeat(70));
        println("%-36s %-20s %6s %10s".formatted("ID (corto)", "NOMBRE", "STOCK", "PRECIO €"));
        println("─".repeat(70));
        products.forEach(p ->
            println("%-36s %-20s %6d %10.2f".formatted(
                    shortId(p.getId()), p.getName(), p.getStock(), p.getPrice()))
        );
        println("─".repeat(70));
    }

    private void addProduct() {
        println("\n➕ AÑADIR PRODUCTO");
        print("Nombre: ");
        String name = scanner.nextLine().trim();

        println("Categorías disponibles:");
        for (Category c : Category.values()) {
            println("  %d. %s".formatted(c.ordinal() + 1, c.getDisplayName()));
        }
        print("Elige categoría (número): ");
        Category category = parseCategory(scanner.nextLine().trim());
        if (category == null) { println("⚠️  Categoría no válida."); return; }

        print("Stock inicial: ");
        int stock = parseInt(scanner.nextLine().trim());
        if (stock < 0) { println("⚠️  Stock no válido."); return; }

        print("Precio (€): ");
        BigDecimal price = parseBigDecimal(scanner.nextLine().trim());
        if (price == null) { println("⚠️  Precio no válido."); return; }

        Product saved = service.addProduct(name, category, stock, price);
        println("✅ Producto añadido: [%s] %s".formatted(shortId(saved.getId()), saved.getName()));
    }

    private void sellProduct() {
        println("\n💸 REGISTRAR VENTA");
        print("ID del producto: ");
        String id = scanner.nextLine().trim();
        print("Cantidad vendida: ");
        int qty = parseInt(scanner.nextLine().trim());
        if (qty <= 0) { println("⚠️  Cantidad no válida."); return; }

        try {
            Product updated = service.sellProduct(id, qty);
            println("✅ Venta registrada. Stock actualizado: %d unidades.".formatted(updated.getStock()));
        } catch (ProductNotFoundException e) {
            println("❌ " + e.getMessage());
        } catch (InsufficientStockException e) {
            println("❌ " + e.getMessage());
        }
    }

    private void restockProduct() {
        println("\n📥 REPOSICIÓN DE STOCK");
        print("ID del producto: ");
        String id = scanner.nextLine().trim();
        print("Cantidad a añadir: ");
        int qty = parseInt(scanner.nextLine().trim());
        if (qty <= 0) { println("⚠️  Cantidad no válida."); return; }

        try {
            Product updated = service.restockProduct(id, qty);
            println("✅ Stock actualizado: %d unidades.".formatted(updated.getStock()));
        } catch (ProductNotFoundException e) {
            println("❌ " + e.getMessage());
        }
    }

    private void searchProduct() {
        println("\n🔍 BUSCAR PRODUCTO");
        print("Nombre (parcial): ");
        String query = scanner.nextLine().trim();
        List<Product> results = service.searchByName(query);
        if (results.isEmpty()) {
            println("No se encontraron productos con '" + query + "'.");
        } else {
            println("%d resultado(s):".formatted(results.size()));
            results.forEach(p ->
                println("  [%s] %s — %s — Stock: %d — €%.2f"
                        .formatted(shortId(p.getId()), p.getName(),
                                   p.getCategory().getDisplayName(),
                                   p.getStock(), p.getPrice()))
            );
        }
    }

    private void showLowStock() {
        println("\n⚠️  PRODUCTOS CON POCO STOCK (< 5 unidades)");
        List<Product> low = service.findLowStock(5);
        if (low.isEmpty()) {
            println("✅ Todos los productos tienen stock suficiente.");
        } else {
            low.forEach(p ->
                println("  ⚠️  [%s] %s — %d unidades".formatted(shortId(p.getId()), p.getName(), p.getStock()))
            );
        }
    }

    private void showReport() {
        println(service.generateReport().summary());
    }

    private void listByCategory() {
        println("\n🗂️  FILTRAR POR CATEGORÍA");
        for (Category c : Category.values()) {
            println("  %d. %s".formatted(c.ordinal() + 1, c.getDisplayName()));
        }
        print("Elige categoría: ");
        Category category = parseCategory(scanner.nextLine().trim());
        if (category == null) { println("⚠️  Categoría no válida."); return; }

        List<Product> products = service.listByCategory(category);
        println("\n%s (%d productos):".formatted(category.getDisplayName(), products.size()));
        products.forEach(p ->
            println("  [%s] %s — Stock: %d — €%.2f"
                    .formatted(shortId(p.getId()), p.getName(), p.getStock(), p.getPrice()))
        );
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void loadSampleData() {
        // Usamos el Factory para crear productos con semántica de negocio
        service.addProduct("Laptop Pro 15\"",      Category.ELECTRONICS, 8,  new BigDecimal("999.99"));
        service.addProduct("Teclado Mecánico",      Category.ELECTRONICS, 15, new BigDecimal("89.99"));
        service.addProduct("Clean Code - R.Martin", Category.BOOKS,       3,  new BigDecimal("34.95"));
        service.addProduct("Camiseta Básica M",     Category.CLOTHING,    50, new BigDecimal("12.50"));
        service.addProduct("Café Molido 500g",      Category.FOOD,        0,  new BigDecimal("8.90"));
        // Producto con Factory
        Product book = ProductFactory.createBook("Effective Java", new BigDecimal("42.00"));
        // El Factory crea un Product, luego lo añadimos al servicio vía nombre/cat/stock/precio
        service.addProduct(book.getName(), book.getCategory(), book.getStock(), book.getPrice());
    }

    private String shortId(String fullId) {
        return fullId.length() > 8 ? fullId.substring(0, 8) + "..." : fullId;
    }

    private int parseInt(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return -1; }
    }

    private BigDecimal parseBigDecimal(String s) {
        try { return new BigDecimal(s.replace(",", ".")); } catch (Exception e) { return null; }
    }

    private Category parseCategory(String s) {
        try {
            int idx = Integer.parseInt(s) - 1;
            Category[] values = Category.values();
            return (idx >= 0 && idx < values.length) ? values[idx] : null;
        } catch (NumberFormatException e) { return null; }
    }

    private void printBanner() {
        println("""
                ╔══════════════════════════════════════════╗
                ║   SISTEMA DE GESTIÓN DE INVENTARIO v1.0  ║
                ║   Java 17 · SOLID · Streams · Patterns   ║
                ╚══════════════════════════════════════════╝
                """);
    }

    private void printMenu() {
        println("""
                \n┌──────────────── MENÚ ─────────────────┐
                │ 1. Ver todos los productos             │
                │ 2. Añadir producto                     │
                │ 3. Registrar venta                     │
                │ 4. Reponer stock                       │
                │ 5. Buscar por nombre                   │
                │ 6. Ver productos con poco stock        │
                │ 7. Generar reporte                     │
                │ 8. Filtrar por categoría               │
                │ 0. Salir                               │
                └───────────────────────────────────────┘""");
        print("Opción: ");
    }

    // Separamos print de System.out para facilitar el testing (se podría inyectar PrintStream)
    void println(String msg) { System.out.println(msg); }
    void print(String msg)   { System.out.print(msg);   }
}
