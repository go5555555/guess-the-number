package com.example.guess_the_number.presentation.dto;

public record FinishReasonResponse(
        String judgementDisplayName,
        Integer totalPiece,
        boolean requestUserIsWin,
        Integer firstSelectPiece,
        Integer lastDeclarationPiece,
        Integer boundaryDeclarationPiece
) {
}


