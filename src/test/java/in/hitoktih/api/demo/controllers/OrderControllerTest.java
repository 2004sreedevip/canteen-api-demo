package in.hitoktih.api.demo.controllers;

import in.hitoktih.api.demo.models.Order;
import in.hitoktih.api.demo.models.OrderItem;
import in.hitoktih.api.demo.models.OrderStatus;
import in.hitoktih.api.demo.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderControllerTest {

    private MockMvc mockMvc;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = mock(OrderService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new OrderController(orderService))
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    private Order sampleOrder() {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(100.0);
        order.getItems().add(new OrderItem(1L, "Poori", 2, 80.0));
        return order;
    }

    @Test
    void createOrderReturns201() throws Exception {
        when(orderService.createOrder(any())).thenReturn(sampleOrder());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"menuItemId\":1,\"quantity\":2,\"price\":0}]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalAmount").value(100.0))
                .andExpect(jsonPath("$.items[0].name").value("Poori"));
    }

    @Test
    void createOrderReturns400ForInvalidMenuItem() throws Exception {
        when(orderService.createOrder(any()))
                .thenThrow(new IllegalArgumentException("Menu item not found with id: 999"));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"menuItemId\":999,\"quantity\":1,\"price\":0}]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Menu item not found with id: 999"));
    }

    @Test
    void getAllOrdersReturns200() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of(sampleOrder()));

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void getOrderByIdReturns200WhenFound() throws Exception {
        when(orderService.getOrderById(1L)).thenReturn(Optional.of(sampleOrder()));

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getOrderByIdReturns404WhenNotFound() throws Exception {
        when(orderService.getOrderById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/orders/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateOrderStatusReturns200() throws Exception {
        Order order = sampleOrder();
        order.setStatus(OrderStatus.PREPARING);
        when(orderService.updateOrderStatus(eq(1L), eq(OrderStatus.PREPARING))).thenReturn(order);

        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PREPARING\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PREPARING"));
    }

    @Test
    void updateOrderStatusReturns400WhenStatusMissing() throws Exception {
        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("status is required"));
    }

    @Test
    void updateOrderStatusReturns400ForInvalidStatusValue() throws Exception {
        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"COOKING\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid status: COOKING"));
    }

    @Test
    void updateOrderStatusReturns404WhenOrderMissing() throws Exception {
        when(orderService.updateOrderStatus(eq(99L), any(OrderStatus.class))).thenReturn(null);

        mockMvc.perform(put("/api/orders/99/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"READY\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateOrderStatusReturns409ForCancelledOrder() throws Exception {
        when(orderService.updateOrderStatus(eq(1L), any(OrderStatus.class)))
                .thenThrow(new IllegalStateException("Cannot update status of a cancelled order: 1"));

        mockMvc.perform(put("/api/orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PREPARING\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Cannot update status of a cancelled order: 1"));
    }

    @Test
    void cancelOrderReturns200() throws Exception {
        Order order = sampleOrder();
        order.setStatus(OrderStatus.CANCELLED);
        when(orderService.cancelOrder(1L)).thenReturn(order);

        mockMvc.perform(put("/api/orders/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void cancelOrderReturns404WhenNotFound() throws Exception {
        when(orderService.cancelOrder(99L)).thenReturn(null);

        mockMvc.perform(put("/api/orders/99/cancel"))
                .andExpect(status().isNotFound());
    }

    @Test
    void cancelOrderReturns409ForDeliveredOrder() throws Exception {
        when(orderService.cancelOrder(1L))
                .thenThrow(new IllegalStateException("Cannot cancel a delivered order: 1"));

        mockMvc.perform(put("/api/orders/1/cancel"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Cannot cancel a delivered order: 1"));
    }
}
