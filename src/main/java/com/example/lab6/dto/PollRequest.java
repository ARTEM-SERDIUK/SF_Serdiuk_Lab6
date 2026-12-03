package com.example.lab6.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

@Schema(description = "Запит на створення або оновлення голосування")
public record PollRequest(
        @Schema(description = "Назва опитування", example = "Яка мова краща?")
        @NotBlank(message = "Назва не може бути порожньою")
        String title,

        @Schema(description = "Автор опитування", example = "Артем")
        @NotBlank(message = "Вкажіть автора")
        String ownerName,

        @Schema(description = "Чи активне голосування", example = "true")
        Boolean active,

        @Schema(description = "Варіанти відповіді (мінімум 2)", example = "[\"Java\", \"Python\", \"C++\"]")
        @NotEmpty(message = "Список варіантів порожній")
        @Size(min = 2, message = "Потрібно мінімум 2 варіанти")
        List<@NotBlank(message = "Варіант не може бути порожнім") String> candidates
) {}