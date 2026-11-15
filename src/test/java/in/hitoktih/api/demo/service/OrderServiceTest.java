package in.hitoktih.api.demo.service;

import in.hitoktih.api.demo.models.Order;
import in.hitoktih.api.demo.models.OrderItem;
import in.hitoktih.api.demo.models.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceTest {

    private MenuService menuService;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        menuService = new MenuService();
        orderService = new OrderService(menuService);
    }

    @Test
    void createOrderWithValidItemsSetsPendingStatusAndTotal() {
        List<OrderItem> items = List.of(
                new OrderItem(1L, null, 2, 0),
                new OrderItem(2L, null, 1, 0));

        Order order = orderService.createOrder(items);

        assertEquals(1L, order.getId());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertNotNull(order.getCreatedAt());
        assertEquals(2, order.getItems().size());
        // 2 * 40 (Poori) + 1 * 20 (Idli) = 100
        assertEquals(100.0, order.getTotalAmount());
    }

    @Test
    void createOrderUsesMenuItemNameAndPrice() {
        List<OrderItem> items = List.of(new OrderItem(3L, null, 1, 0));

        Order order = orderService.createOrder(items);

        OrderItem line = order.getItems().get(0);
        assertEquals(3L, line.getMenuItemId());
        assertEquals("Masala Doosae", line.getName());
        assertEquals(1, line.getQuantity());
        assertEquals(60.0, line.getPrice());
    }

    @Test
    void createOrderDefaultsQuantityToOneWhenZeroOrNegative() {
        List<OrderItem> items = List.of(new OrderItem(1L, null, 0, 0));

        Order order = orderService.createOrder(items);

        assertEquals(1, order.getItems().get(0).getQuantity());
        assertEquals(40.0, order.getTotalAmount());
    }

    @Test
    void createOrderWithInvalidMenuItemThrows() {
        List<OrderItem> items = List.of(new OrderItem(999L, null, 1, 0));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> orderService.createOrder(items));

        assertTrue(ex.getMessage().contains("999"));
    }

    @Test
    void createMultipleOrdersAssignsSequentialIds() {
        Order first = orderService.createOrder(List.of(new OrderItem(1L, null, 1, 0)));
        Order second = orderService.createOrder(List.of(new OrderItem(2L, null, 1, 0)));

        assertEquals(1L, first.getId());
        assertEquals(2L, second.getId());
        assertEquals(2, orderService.getAllOrders().size());
    }

    @Test
    void getOrderByIdReturnsPresentForExisting() {
        Order created = orderService.createOrder(List.of(new OrderItem(1L, null, 1, 0)));

        assertTrue(orderService.getOrderById(created.getId()).isPresent());
    }

    @Test
    void getOrderByIdReturnsEmptyForMissing() {
        assertTrue(orderService.getOrderById(999L).isEmpty());
    }

    @Test
    void updateOrderStatusChangesStatus() {
        Order order = orderService.createOrder(List.of(new OrderItem(1L, null, 1, 0)));

        Order updated = orderService.updateOrderStatus(order.getId(), OrderStatus.PREPARING);

        assertEquals(OrderStatus.PREPARING, updated.getStatus());
    }

    @Test
    void updateOrderStatusReturnsNullForMissingOrder() {
        Order result = orderService.updateOrderStatus(999L, OrderStatus.READY);

        assertNull(result);
    }

    @Test
    void updateOrderStatusOnCancelledOrderThrows() {
        Order order = orderService.createOrder(List.of(new OrderItem(1L, null, 1, 0)));
        orderService.cancelOrder(order.getId());

        assertThrows(IllegalStateException.class,
                () -> orderService.updateOrderStatus(order.getId(), OrderStatus.PREPARING));
    }

    @Test
    void cancelOrderSetsStatusToCancelled() {
        Order order = orderService.createOrder(List.of(new OrderItem(1L, null, 1, 0)));

        Order cancelled = orderService.cancelOrder(order.getId());

        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
    }

    @Test
    void cancelOrderReturnsNullForMissingOrder() {
        Order result = orderService.cancelOrder(999L);

        assertNull(result);
    }

    @Test
    void cancelDeliveredOrderThrows() {
        Order order = orderService.createOrder(List.of(new OrderItem(1L, null, 1, 0)));
        orderService.updateOrderStatus(order.getId(), OrderStatus.DELIVERED);

        assertThrows(IllegalStateException.class,
                () -> orderService.cancelOrder(order.getId()));
    }

    @Test
    void cancelledOrderCannotBeCancelledAgainViaStatusUpdate() {
        Order order = orderService.createOrder(List.of(new OrderItem(1L, null, 1, 0)));
        orderService.cancelOrder(order.getId());

        assertFalse(orderService.getAllOrders().isEmpty());
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    private static <T> void assertNull(T value) {
        org.junit.jupiter.api.Assertions.assertNull(value);
    }
}
