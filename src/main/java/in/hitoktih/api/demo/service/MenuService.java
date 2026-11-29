package in.hitoktih.api.demo.service;

import in.hitoktih.api.demo.models.MenuItem;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MenuService {

    private final Map<Long, MenuItem> menuItems = new HashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public MenuService() {
        // Team 01 feature simulation: prepare the starter menu for the canteen.
        // Seed a few sample menu items
        addMenuItem(new MenuItem(null, "Poori", "Poori", 40));
        addMenuItem(new MenuItem(null, "Idli", "Rice Idli", 20));
        addMenuItem(new MenuItem(null, "Masala Doosae", "Masala Doosae", 60));
    }

    public MenuItem addMenuItem(MenuItem menuItem) {
        menuItem.setId(idCounter.getAndIncrement());
        menuItems.put(menuItem.getId(), menuItem);
        return menuItem;
    }

    public Collection<MenuItem> getAllMenuItems() {
        return menuItems.values();
    }

    public Optional<MenuItem> getMenuItemById(Long id) {
        return Optional.ofNullable(menuItems.get(id));
    }

    public MenuItem updateMenuItem(Long id, MenuItem updated) {
        MenuItem existing = menuItems.get(id);
        if (existing == null) {
            return null;
        }
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setPrice(updated.getPrice());
        return existing;
    }

    public boolean deleteMenuItem(Long id) {
        return menuItems.remove(id) != null;
    }
}
