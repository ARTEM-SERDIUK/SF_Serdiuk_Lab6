package com.example.lab6.controller;

import com.example.lab6.dto.*;
import com.example.lab6.service.PollService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/polls")
@Tag(name = "Polls API", description = "REST API для роботи з голосуваннями")
public class PollRestController {

    private final PollService pollService;

    public PollRestController(PollService pollService) {
        this.pollService = pollService;
    }

    @Schema(description = "Відповідь з квитанцією після голосування")
    public record VoteResponse(
            @Schema(description = "Текст квитанції", example = "Квитанція #A1B2C3D4 (17:15:00): Діма -> Java")
            String receipt
    ) {}

    @Operation(
            summary = "Отримати список голосувань",
            description = "Повертає список голосувань з можливістю фільтрації по статусу, автору та назві, а також з пагінацією."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Успішно отримано список"),
            @ApiResponse(responseCode = "400", description = "Неправильні параметри пагінації",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<PagedResponse<PollResponse>> getAllPolls(
            @Parameter(description = "Фільтр по активності (true або false)")
            @RequestParam(required = false) Boolean active,

            @Parameter(description = "Фільтр по імені автора")
            @RequestParam(required = false) String ownerName,

            @Parameter(description = "Пошук по частині назви")
            @RequestParam(required = false) String title,

            @Parameter(description = "Номер сторінки (від 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Кількість записів на сторінці", example = "5")
            @RequestParam(defaultValue = "5") int size
    ) {
        return ResponseEntity.ok(pollService.findPollsFiltered(active, ownerName, title, page, size));
    }

    @Operation(
            summary = "Отримати голосування по ID",
            description = "Шукає конкретне голосування по його ідентифікатору та повертає всі дані разом із голосами."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Голосування знайдено"),
            @ApiResponse(responseCode = "404", description = "Голосування з таким ID немає",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<PollResponse> getPollById(
            @Parameter(description = "ID голосування", example = "1")
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(PollResponse.from(pollService.getPollOrThrow(id)));
    }

    @Operation(
            summary = "Створити нове голосування",
            description = "Додає нове голосування з назвою, автором та мінімум двома варіантами відповіді."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Голосування створено"),
            @ApiResponse(responseCode = "400", description = "Помилка в переданих даних",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<PollResponse> createPoll(@Valid @RequestBody PollRequest request) {
        PollResponse created = pollService.createPollRest(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(
            summary = "Повністю оновити голосування",
            description = "Перезаписує всі поля голосування на нові. Попередні голоси при цьому обнуляються."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Голосування оновлено"),
            @ApiResponse(responseCode = "400", description = "Некоректні дані",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Голосування не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<PollResponse> updatePoll(
            @Parameter(description = "ID голосування", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody PollRequest request
    ) {
        return ResponseEntity.ok(pollService.updatePollFull(id, request));
    }

    @Operation(
            summary = "Часткове оновлення (Merge Patch)",
            description = "Змінює тільки ті поля, які передані в JSON (формат RFC 7386, application/merge-patch+json)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Поля оновлено"),
            @ApiResponse(responseCode = "400", description = "Неправильне значення поля",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Голосування не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping(value = "/{id}", consumes = "application/merge-patch+json")
    public ResponseEntity<PollResponse> mergePatchPoll(
            @Parameter(description = "ID голосування", example = "1")
            @PathVariable Long id,
            @RequestBody PollMergePatchRequest patch
    ) {
        return ResponseEntity.ok(pollService.applyMergePatch(id, patch));
    }

    @Operation(
            summary = "Часткове оновлення (JSON Patch)",
            description = "Виконує масив операцій replace, test або remove над полями голосування (формат RFC 6902, application/json-patch+json)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Операції виконано"),
            @ApiResponse(responseCode = "400", description = "Помилка в операції або шляху",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Голосування не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping(value = "/{id}", consumes = "application/json-patch+json")
    public ResponseEntity<PollResponse> jsonPatchPoll(
            @Parameter(description = "ID голосування", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody List<JsonPatchOperation> operations
    ) {
        return ResponseEntity.ok(pollService.applyJsonPatch(id, operations));
    }

    @Operation(
            summary = "Видалити голосування",
            description = "Видаляє голосування по ID і повертає статус 204 без тіла відповіді."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Успішно видалено"),
            @ApiResponse(responseCode = "404", description = "Голосування не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePoll(
            @Parameter(description = "ID голосування", example = "1")
            @PathVariable Long id
    ) {
        pollService.deletePoll(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Проголосувати",
            description = "Додає голос за вибраного кандидата та повертає квитанцію з кодом."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Голос зараховано"),
            @ApiResponse(responseCode = "400", description = "Опитування закрите або людина вже голосувала",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Голосування або кандидата не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/{id}/votes")
    public ResponseEntity<VoteResponse> voteInPoll(
            @Parameter(description = "ID голосування", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody VoteRequest request
    ) {
        String receipt = pollService.voteRest(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new VoteResponse(receipt));
    }
}