package com.example.guess_the_number.mapper;

import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.presentation.dto.MatchStartResponse;
import com.example.guess_the_number.presentation.dto.FirstSelectPieceResponse;
import org.springframework.stereotype.Component;


@Component
public class MatchMapper {

    public MatchStartResponse toMatchStartResponse(Matches targetMatch) {

        return new MatchStartResponse(
                targetMatch.getStatus()
        );

    }

    public FirstSelectPieceResponse toFirstSelectPieceResponse(Matches match) {

        return new FirstSelectPieceResponse(
                match.getMatchId(),
                match.getTurnPlayerId(),
                match.getStatus()
        );

    }
}
