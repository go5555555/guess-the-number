package com.example.guess_the_number.presentation.dto;

import com.example.guess_the_number.MatchStatus;

public record FirstSelectPieceResponse(
        Integer matchId,
        Integer turnPlayerId,
        MatchStatus status
) {
}


