package com.example.guess_the_number.presentation.dto;

import com.example.guess_the_number.domain.entity.Players;

public record DeclarationPieceRequest(

        Integer uniquePlayerId,
        Integer declarationPiece
) {
}
