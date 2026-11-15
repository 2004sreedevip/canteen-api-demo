package in.hitoktih.api.demo.service;

import in.hitoktih.api.demo.models.MenuItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuServiceTest {

    private MenuService menuService;

    @BeforeEach
    void setUp() {
        menuService = new MenuService();
    }

    @Test
    void constructorSeedsThreeMenuItems() {
        assertEquals(3, menuService.getAllMenuItems().size());
    }

    @Test
    void getAllMenuItemsReturnsSeededItems() {
        Collection<MenuItem> items = menuService.getAllMenuItems();
        assertTrue(items.stream().anyMatch(i -> "Poori".equals(i.getName())));
        assertTrue(items.stream().anyMatch(i -> "Idli".equals(i.getName())));
        assertTrue(items.stream().anyMatch(i -> "Masala Doosae".equals(i.getName())));
    }

    @Test
    void addMenuItemAssignsIdAndStores() {
        MenuItem newItem = new MenuItem(null, "Vada", "Vada", 30);
        MenuItem saved = menuService.addMenuItem(newItem);

        assertNotNull(saved.getId());
        assertEquals(4, saved.getId());
        assertEquals("Vada", saved.getName());
        assertEquals(30, saved.getPrice());
        assertEquals(4, menuService.getAllMenuItems().size());
    }

    @Test
    void addMultipleMenuItemsAssignsSequentialIds() {
        MenuItem first = menuService.addMenuItem(new MenuItem(null, "Vada", "Vada", 30));
        MenuItem second = menuService.addMenuItem(new MenuItem(null, "Bonda", "Bonda", 25));

        assertEquals(4, first.getId());
        assertEquals(5, second.getId());
    }

    @Test
    void getMenuItemByIdReturnsPresentForExisting() {
        Optional<MenuItem> found = menuService.getMenuItemById(1L);

        assertTrue(found.isPresent());
        assertEquals("Poori", found.get().getName());
    }

    @Test
    void getMenuItemByIdReturnsEmptyForMissing() {
        Optional<MenuItem> found = menuService.getMenuItemById(999L);

        assertTrue(found.isEmpty());
    }

    @Test
    void updateMenuItemUpdatesFields() {
        MenuItem updated = new MenuItem(null, "Rava Idli", "Rava Idli", 25);
        MenuItem result = menuService.updateMenuItem(2L, updated);

        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Rava Idli", result.getName());
        assertEquals("Rava Idli", result.getDescription());
        assertEquals(25, result.getPrice());
    }

    @Test
    void updateMenuItemReturnsNullForMissingId() {
        MenuItem updated = new MenuItem(null, "X", "X", 10);
        MenuItem result = menuService.updateMenuItem(999L, updated);

        assertNull(result);
    }

    @Test
    void deleteMenuItemRemovesAndReturnsTrue() {
        boolean deleted = menuService.deleteMenuItem(1L);

        assertTrue(deleted);
        assertEquals(2, menuService.getAllMenuItems().size());
        assertTrue(menuService.getMenuItemById(1L).isEmpty());
    }

    @Test
    void deleteMenuItemReturnsFalseForMissingId() {
        boolean deleted = menuService.deleteMenuItem(999L);

        assertFalse(deleted);
        assertEquals(3, menuService.getAllMenuItems().size());
    }

    private static <T> void assertNull(T value) {
        org.junit.jupiter.api.Assertions.assertNull(value);
    }
}
