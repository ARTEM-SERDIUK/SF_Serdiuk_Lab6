package com.example.lab6.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Операція для JSON Patch (RFC 6902)")
public record JsonPatchOperation(
        @Schema(description = "Операція: replace, test або remove", example = "replace")
        @NotBlank(message = "Вкажіть op")
        String op,

        @Schema(description = "Шлях до поля (/title, /ownerName, /active)", example = "/active")
        @NotBlank(message = "Вкажіть path")
        String path,

        @Schema(description = "Нове значення", example = "false")
        Object value
) {}