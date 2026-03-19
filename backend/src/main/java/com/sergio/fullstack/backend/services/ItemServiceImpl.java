package com.sergio.fullstack.backend.services;

import com.sergio.fullstack.backend.dtos.ItemRequest;
import com.sergio.fullstack.backend.dtos.ItemResponse;
import com.sergio.fullstack.backend.entities.Item;
import com.sergio.fullstack.backend.repositories.ItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;

    public ItemServiceImpl(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Override
    public ItemResponse create(ItemRequest request) {
        Item item = Item.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .userId(request.userId())
                .build();
        return toResponse(itemRepository.save(item));
    }

    @Override
    public ItemResponse getById(Long id) {
        return itemRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
    }

    @Override
    public List<ItemResponse> getAll() {
        return itemRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public List<ItemResponse> getByUserId(Long userId) {
        return itemRepository.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    @Override
    public ItemResponse update(Long id, ItemRequest request) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
        item.setName(request.name());
        item.setDescription(request.description());
        item.setPrice(request.price());
        item.setUserId(request.userId());
        return toResponse(itemRepository.save(item));
    }

    @Override
    public void delete(Long id) {
        if (!itemRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found");
        }
        itemRepository.deleteById(id);
    }

    private ItemResponse toResponse(Item item) {
        return new ItemResponse(item.getId(), item.getName(), item.getDescription(), item.getPrice(), item.getUserId());
    }
}
