package com.sergio.fullstack.backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemRequest(
        @NotBlank String name,
        String description,
        @NotNull @Positive Double price,
        @NotNull Long userId
) {}
