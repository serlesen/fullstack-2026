package com.sergio.fullstack.backend.dtos;

public record ItemResponse(
        Long id,
        String name,
        String description,
        Double price,
        Long userId
) {}
