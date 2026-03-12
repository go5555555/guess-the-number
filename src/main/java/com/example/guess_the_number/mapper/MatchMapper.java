package com.example.guess_the_number.mapper;

import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.presentation.dto.MatchStatusResponse;
import org.springframework.stereotype.Component;


@Component
public class MatchMapper {

    public MatchStatusResponse toMatchStatusResponse(Matches match) {

        return new MatchStatusResponse(
                match.getMatchId(),
                match.getTurnPlayerId(),
                match.getStatus()
        );

    }
}
