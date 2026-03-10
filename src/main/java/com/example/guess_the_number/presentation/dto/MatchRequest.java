package com.example.guess_the_number.presentation.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class MatchRequest {

    @NotNull
    private Integer playerId1;

    @NotNull
    private Integer playerId2;
}
