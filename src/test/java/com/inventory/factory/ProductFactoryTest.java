package com.inventory.factory;

import com.inventory.model.Category;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProductFactory")
class ProductFactoryTest {

    @Test
    @DisplayName("createBook() crea un libro con categoría BOOKS y stock 10")
    void shouldCreateBookWithCorrectDefaults() {
        var book = ProductFactory.createBook("Clean Code", new BigDecimal("34.95"));

        assertEquals("Clean Code",       book.getName());
        assertEquals(Category.BOOKS,     book.getCategory());
        assertEquals(new BigDecimal("34.95"), book.getPrice());
        assertEquals(10,                 book.getStock());
        assertNotNull(book.getId());
    }

    @Test
    @DisplayName("createElectronics() crea un producto de electrónica con el stock indicado")
    void shouldCreateElectronicsWithGivenStock() {
        var item = ProductFactory.createElectronics("Raspberry Pi", new BigDecimal("45.00"), 20);

        assertEquals(Category.ELECTRONICS, item.getCategory());
        assertEquals(20,                   item.getStock());
    }

    @Test
    @DisplayName("createClothing() crea ropa con stock de 50 por defecto")
    void shouldCreateClothingWithDefaultStock() {
        var cloth = ProductFactory.createClothing("Camiseta L", new BigDecimal("15.00"));

        assertEquals(Category.CLOTHING, cloth.getCategory());
        assertEquals(50,                cloth.getStock());
    }

    @Test
    @DisplayName("createDraft() crea un producto con stock 0")
    void shouldCreateDraftWithZeroStock() {
        var draft = ProductFactory.createDraft("Nuevo Producto", Category.TOOLS, new BigDecimal("99.00"));

        assertEquals(0,              draft.getStock());
        assertEquals(Category.TOOLS, draft.getCategory());
    }

    @Test
    @DisplayName("ProductFactory no se puede instanciar")
    void shouldNotBeInstantiable() {
        assertThrows(UnsupportedOperationException.class, () -> {
            var constructor = ProductFactory.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            try {
                constructor.newInstance();
            } catch (java.lang.reflect.InvocationTargetException e) {
                throw e.getCause();
            }
        });
    }
}
