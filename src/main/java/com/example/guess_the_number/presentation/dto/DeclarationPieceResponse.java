package com.example.guess_the_number.presentation.dto;

import com.example.guess_the_number.MatchStatus;

public record DeclarationPieceResponse(
        Integer matchId,
        Integer turnPlayerId,
        String playerName,
        MatchStatus status
) {
}


