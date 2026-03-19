package com.sergio.fullstack.backend.services;

import com.sergio.fullstack.backend.dtos.ItemRequest;
import com.sergio.fullstack.backend.dtos.ItemResponse;
import com.sergio.fullstack.backend.entities.Item;
import com.sergio.fullstack.backend.repositories.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private ItemServiceImpl itemService;

    private Item item;
    private ItemRequest itemRequest;

    @BeforeEach
    void setUp() {
        item = Item.builder().id(1L).name("Laptop").description("A laptop").price(999.99).userId(1L).build();
        itemRequest = new ItemRequest("Laptop", "A laptop", 999.99, 1L);
    }

    @Test
    void create_shouldReturnItemResponse() {
        when(itemRepository.save(any(Item.class))).thenReturn(item);

        ItemResponse response = itemService.create(itemRequest);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Laptop");
        assertThat(response.price()).isEqualTo(999.99);
    }

    @Test
    void getById_shouldReturnItemResponse_whenItemExists() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));

        ItemResponse response = itemService.getById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Laptop");
    }

    @Test
    void getById_shouldThrow_whenItemNotFound() {
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.getById(99L))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void getAll_shouldReturnAllItems() {
        when(itemRepository.findAll()).thenReturn(List.of(item));

        List<ItemResponse> responses = itemService.getAll();

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).name()).isEqualTo("Laptop");
    }

    @Test
    void getByUserId_shouldReturnItemsForUser() {
        when(itemRepository.findByUserId(1L)).thenReturn(List.of(item));

        List<ItemResponse> responses = itemService.getByUserId(1L);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).userId()).isEqualTo(1L);
    }

    @Test
    void update_shouldReturnUpdatedItem() {
        ItemRequest updateRequest = new ItemRequest("Phone", "A phone", 499.99, 1L);
        Item updatedItem = Item.builder().id(1L).name("Phone").description("A phone").price(499.99).userId(1L).build();
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(itemRepository.save(any(Item.class))).thenReturn(updatedItem);

        ItemResponse response = itemService.update(1L, updateRequest);

        assertThat(response.name()).isEqualTo("Phone");
        assertThat(response.price()).isEqualTo(499.99);
    }

    @Test
    void update_shouldThrow_whenItemNotFound() {
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.update(99L, itemRequest))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void delete_shouldCallRepository_whenItemExists() {
        when(itemRepository.existsById(1L)).thenReturn(true);

        itemService.delete(1L);

        verify(itemRepository).deleteById(1L);
    }

    @Test
    void delete_shouldThrow_whenItemNotFound() {
        when(itemRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> itemService.delete(99L))
                .isInstanceOf(ResponseStatusException.class);
    }
}
