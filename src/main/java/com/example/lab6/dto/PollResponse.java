package com.example.lab6.dto;

import com.example.lab6.model.Candidate;
import com.example.lab6.model.Poll;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Дані голосування у відповіді")
public record PollResponse(
        @Schema(description = "ID голосування", example = "1")
        Long id,

        @Schema(description = "Назва", example = "Найкраща мова програмування")
        String title,

        @Schema(description = "Автор", example = "Артем")
        String ownerName,

        @Schema(description = "Чи відкрите голосування", example = "true")
        boolean active,

        @Schema(description = "Всього голосів", example = "5")
        int totalVotes,

        @Schema(description = "Список варіантів з голосами")
        List<Candidate> candidates
) {
    public static PollResponse from(Poll poll) {
        int total = poll.getCandidates().stream()
                .mapToInt(Candidate::getVotesCount)
                .sum();
        return new PollResponse(
                poll.getId(),
                poll.getTitle(),
                poll.getOwnerName(),
                poll.isActive(),
                total,
                poll.getCandidates()
        );
    }
}