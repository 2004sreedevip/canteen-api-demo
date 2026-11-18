package in.hitoktih.api.demo.controllers;

import in.hitoktih.api.demo.models.MenuItem;
import in.hitoktih.api.demo.service.MenuService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MenuControllerTest {

    private MockMvc mockMvc;
    private MenuService menuService;

    @BeforeEach
    void setUp() {
        menuService = mock(MenuService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new MenuController(menuService))
                .setMessageConverters(new MappingJackson2HttpMessageConverter())
                .build();
    }

    @Test
    void getAllMenuItemsReturns200() throws Exception {
        when(menuService.getAllMenuItems()).thenReturn(List.of(
                new MenuItem(1L, "Poori", "Poori", 40)));

        mockMvc.perform(get("/api/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Poori"))
                .andExpect(jsonPath("$[0].price").value(40));
    }

    @Test
    void getMenuItemByIdReturns200WhenFound() throws Exception {
        when(menuService.getMenuItemById(1L)).thenReturn(
                Optional.of(new MenuItem(1L, "Poori", "Poori", 40)));

        mockMvc.perform(get("/api/menu/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Poori"));
    }

    @Test
    void getMenuItemByIdReturns404WhenNotFound() throws Exception {
        when(menuService.getMenuItemById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/menu/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addMenuItemReturns201() throws Exception {
        when(menuService.addMenuItem(any(MenuItem.class)))
                .thenReturn(new MenuItem(4L, "Vada", "Vada", 30));

        mockMvc.perform(post("/api/menu")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Vada\",\"description\":\"Vada\",\"price\":30}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.name").value("Vada"));
    }

    @Test
    void updateMenuItemReturns200WhenFound() throws Exception {
        when(menuService.updateMenuItem(any(), any(MenuItem.class)))
                .thenReturn(new MenuItem(1L, "Rava Idli", "Rava Idli", 25));

        mockMvc.perform(put("/api/menu/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Rava Idli\",\"description\":\"Rava Idli\",\"price\":25}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Rava Idli"));
    }

    @Test
    void updateMenuItemReturns404WhenNotFound() throws Exception {
        when(menuService.updateMenuItem(any(), any(MenuItem.class))).thenReturn(null);

        mockMvc.perform(put("/api/menu/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"X\",\"description\":\"X\",\"price\":10}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteMenuItemReturns204WhenFound() throws Exception {
        when(menuService.deleteMenuItem(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/menu/1"))
                .andExpect(status().isNoContent());

        verify(menuService).deleteMenuItem(1L);
    }

    @Test
    void deleteMenuItemReturns404WhenNotFound() throws Exception {
        when(menuService.deleteMenuItem(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/menu/99"))
                .andExpect(status().isNotFound());
    }
}
