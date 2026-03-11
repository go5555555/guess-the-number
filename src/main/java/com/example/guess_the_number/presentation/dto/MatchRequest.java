package com.example.guess_the_number.presentation.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MatchRequest {

    @NotNull
    private Integer playerId1;

    @NotNull
    private Integer playerId2;
}
