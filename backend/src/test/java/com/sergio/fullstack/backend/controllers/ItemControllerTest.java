package com.sergio.fullstack.backend.controllers;

import tools.jackson.databind.ObjectMapper;
import com.sergio.fullstack.backend.dtos.ItemRequest;
import com.sergio.fullstack.backend.dtos.ItemResponse;
import com.sergio.fullstack.backend.services.ItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)
@Import({JacksonAutoConfiguration.class})
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ItemService itemService;

    private ItemResponse itemResponse;
    private ItemRequest itemRequest;

    @BeforeEach
    void setUp() {
        itemResponse = new ItemResponse(1L, "Laptop", "A laptop", 999.99, 1L);
        itemRequest = new ItemRequest("Laptop", "A laptop", 999.99, 1L);
    }

    @Test
    void create_shouldReturn201WithItemResponse() throws Exception {
        when(itemService.create(any(ItemRequest.class))).thenReturn(itemResponse);

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(999.99));
    }

    @Test
    void create_shouldReturn400_whenRequestIsInvalid() throws Exception {
        ItemRequest invalidRequest = new ItemRequest("", null, -1.0, null);

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getById_shouldReturn200WithItemResponse() throws Exception {
        when(itemService.getById(1L)).thenReturn(itemResponse);

        mockMvc.perform(get("/api/items/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Laptop"));
    }

    @Test
    void getById_shouldReturn404_whenItemNotFound() throws Exception {
        when(itemService.getById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));

        mockMvc.perform(get("/api/items/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAll_shouldReturn200WithItemList() throws Exception {
        when(itemService.getAll()).thenReturn(List.of(itemResponse));

        mockMvc.perform(get("/api/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Laptop"));
    }

    @Test
    void getByUserId_shouldReturn200WithItemsForUser() throws Exception {
        when(itemService.getByUserId(1L)).thenReturn(List.of(itemResponse));

        mockMvc.perform(get("/api/items/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(1L));
    }

    @Test
    void update_shouldReturn200WithUpdatedItem() throws Exception {
        ItemResponse updatedResponse = new ItemResponse(1L, "Phone", "A phone", 499.99, 1L);
        when(itemService.update(eq(1L), any(ItemRequest.class))).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/items/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ItemRequest("Phone", "A phone", 499.99, 1L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Phone"));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        doNothing().when(itemService).delete(1L);

        mockMvc.perform(delete("/api/items/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_shouldReturn404_whenItemNotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"))
                .when(itemService).delete(99L);

        mockMvc.perform(delete("/api/items/99"))
                .andExpect(status().isNotFound());
    }
}
