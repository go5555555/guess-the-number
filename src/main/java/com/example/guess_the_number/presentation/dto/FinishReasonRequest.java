package com.example.guess_the_number.presentation.dto;

public record FinishReasonRequest(
        Integer matchId,
        Integer uniquePlayerId
) {
}