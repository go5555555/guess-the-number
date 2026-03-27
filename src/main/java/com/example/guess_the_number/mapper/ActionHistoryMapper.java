package com.example.guess_the_number.mapper;

import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.presentation.dto.DeclarationPieceResponse;
import org.springframework.stereotype.Component;


@Component
public class ActionHistoryMapper {

    public DeclarationPieceResponse toDeclarationPieceResponse(Matches match, Players player) {

        return new DeclarationPieceResponse(

                match.getMatchId(),
                player.getUniquePlayerId(),
                player.getPlayerName(),
                match.getStatus()

        );

    }
}
