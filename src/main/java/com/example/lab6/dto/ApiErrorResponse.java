package com.example.lab6.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "Формат відповіді при помилці")
public record ApiErrorResponse(
        @Schema(description = "Час помилки")
        LocalDateTime timestamp,

        @Schema(description = "HTTP статус", example = "404")
        int status,

        @Schema(description = "Тип помилки", example = "Not Found")
        String error,

        @Schema(description = "Опис помилки", example = "Голосування не знайдено")
        String message,

        @Schema(description = "Помилки по конкретних полях")
        Map<String, String> validationErrors
) {}