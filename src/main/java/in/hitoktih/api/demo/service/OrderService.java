package in.hitoktih.api.demo.service;

import in.hitoktih.api.demo.models.Order;
import in.hitoktih.api.demo.models.OrderItem;
import in.hitoktih.api.demo.models.OrderStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrderService {

    private final Map<Long, Order> orders = new HashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    private final MenuService menuService;

    public OrderService(MenuService menuService) {
        this.menuService = menuService;
    }

    public Order createOrder(List<OrderItem> requestedItems) {
        Order order = new Order();
        order.setId(idCounter.getAndIncrement());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        double total = 0.0;
        for (OrderItem requested : requestedItems) {
            var menuItem = menuService.getMenuItemById(requested.getMenuItemId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Menu item not found with id: " + requested.getMenuItemId()));
            int quantity = requested.getQuantity() <= 0 ? 1 : requested.getQuantity();
            OrderItem item = new OrderItem(
                    menuItem.getId(),
                    menuItem.getName(),
                    quantity,
                    menuItem.getPrice() * quantity);
            order.getItems().add(item);
            total += item.getPrice();
        }
        order.setTotalAmount(total);
        orders.put(order.getId(), order);
        return order;
    }

    public Collection<Order> getAllOrders() {
        return orders.values();
    }

    public Optional<Order> getOrderById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public Order updateOrderStatus(Long id, OrderStatus status) {
        Order order = orders.get(id);
        if (order == null) {
            return null;
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cannot update status of a cancelled order: " + id);
        }
        order.setStatus(status);
        return order;
    }

    public Order cancelOrder(Long id) {
        Order order = orders.get(id);
        if (order == null) {
            return null;
        }
        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot cancel a delivered order: " + id);
        }
        order.setStatus(OrderStatus.CANCELLED);
        return order;
    }
}
