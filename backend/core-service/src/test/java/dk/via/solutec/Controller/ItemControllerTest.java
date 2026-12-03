package dk.via.solutec.Controller;

import dk.via.solutec.Model.Item;
import dk.via.solutec.Service.Item.ItemService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)
@AutoConfigureMockMvc(addFilters = false)
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ItemService itemService;

    private Item panel() {
        Item item = new Item("Solar panel", null, List.of());
        item.setId(3L);
        return item;
    }

    @Test
    @DisplayName("ITM_C01 Zero: GET with no items returns an empty list")
    void getAll_none_returnsEmptyList() throws Exception {
        when(itemService.getAllItems()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("ITM_C02 One: GET by id returns the item")
    void getById_existing_returnsItem() throws Exception {
        when(itemService.getItemById(3L)).thenReturn(panel());

        mockMvc.perform(get("/api/v1/items/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Solar panel"));
    }

    @Test
    @DisplayName("ITM_C03 Interface: POST a new item returns 201 Created")
    void create_valid_returnsCreated() throws Exception {
        when(itemService.addItem(any())).thenReturn(panel());

        mockMvc.perform(post("/api/v1/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Solar panel\",\"itemWorkflow\":[1]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3));
    }

    @Test
    @DisplayName("ITM_C04 Interface: DELETE returns 204 No Content")
    void delete_existing_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/items/3"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("ITM_C05 Exceptions: GET an unknown item returns 404")
    void getById_unknown_returnsNotFound() throws Exception {
        when(itemService.getItemById(99L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));

        mockMvc.perform(get("/api/v1/items/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("ITM_C06 Exceptions: POST an item without steps returns 400")
    void create_noSteps_returnsBadRequest() throws Exception {
        when(itemService.addItem(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Item workflow can't be empty"));

        mockMvc.perform(post("/api/v1/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Solar panel\",\"itemWorkflow\":[]}"))
                .andExpect(status().isBadRequest());
    }
}
