package com.example.lab6.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Запит на голосування")
public record VoteRequest(
        @Schema(description = "ID кандидата", example = "1")
        @NotNull(message = "Вкажіть ID кандидата")
        Long candidateId,

        @Schema(description = "Ім'я того, хто голосує", example = "Діма")
        @NotBlank(message = "Введіть ім'я")
        String voterName
) {}