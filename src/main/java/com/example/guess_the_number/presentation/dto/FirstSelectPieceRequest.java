package com.example.guess_the_number.presentation.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record FirstSelectPieceRequest(
        @NotNull(message = "試合IDが送られてきてません")
        Integer matchId,

        @NotNull(message = "ユニークプレイヤーIDが送られてきてません")
        Integer uniquePlayerId,

        @Min(value = 1, message = "1以上の数字を選んでください")
        @Max(value = 10,message = "10以下の数字を選んで下さい")
        Integer firstSelectPiece
) {
}
