package com.example.guess_the_number.presentation.dto;

public record MatchStartRequest(
        //ここだけはuserIdと一致する方のplayerId
        Integer playerId
) {
}