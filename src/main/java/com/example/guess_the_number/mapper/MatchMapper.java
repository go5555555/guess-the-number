package com.example.guess_the_number.mapper;

import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.presentation.dto.FirstSelectPieceResponse;
import com.example.guess_the_number.presentation.dto.MatchStartResponse;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class MatchMapper {

    public MatchStartResponse toMatchStartResponse(Matches targetMatch, List<Players> players) {

        return new MatchStartResponse(
                targetMatch.getStatus(),
                players
        );

    }

    public FirstSelectPieceResponse toFirstSelectPieceResponse(Matches match, Players player) {

        return new FirstSelectPieceResponse(
                match.getMatchId(),
                match.getTurnPlayerId(),
                player.getPlayerName(),
                match.getStatus()
        );

    }
}
