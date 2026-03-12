package com.example.guess_the_number.presentation.dto;

import com.example.guess_the_number.MatchStatus;

public record MatchStatusResponse(
            Integer matchId,
            Integer turnPlayerId,
            MatchStatus status
    ) {}


