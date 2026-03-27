package com.example.guess_the_number.presentation.dto;

import com.example.guess_the_number.MatchStatus;
import com.example.guess_the_number.domain.entity.Players;

import java.util.List;

public record MatchStartResponse(
        MatchStatus status,
        List<Players> players
) {
}


