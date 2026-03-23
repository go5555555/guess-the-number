package com.example.guess_the_number.presentation.dto;

public record MatchRequest(

        Integer playerId1,
        Integer playerId2
) {
}