package com.example.lab6.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Часткове оновлення опитування (RFC 7386)")
public record PollMergePatchRequest(
        @Schema(description = "Нова назва", example = "Оновлене опитування")
        String title,

        @Schema(description = "Новий автор", example = "Максим")
        String ownerName,

        @Schema(description = "Статус активності", example = "false")
        Boolean active
) {}