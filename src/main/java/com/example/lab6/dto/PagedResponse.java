package com.example.lab6.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Відповідь з пагінацією")
public record PagedResponse<T>(
        @Schema(description = "Елементи на сторінці")
        List<T> content,

        @Schema(description = "Поточна сторінка (з 0)", example = "0")
        int page,

        @Schema(description = "Розмір сторінки", example = "5")
        int size,

        @Schema(description = "Всього елементів", example = "3")
        long totalElements,

        @Schema(description = "Всього сторінок", example = "1")
        int totalPages
) {}