package com.example.guess_the_number.presentation;

import com.example.guess_the_number.application.MatchApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/match")
@RequiredArgsConstructor
public class MatchController {

    private final MatchApplicationService matchApplicationService;

    @GetMapping("/start")
    public void testStart(Integer myPlayerId, Integer opponentPlayerId) {
        matchApplicationService.joinMatch(myPlayerId, opponentPlayerId);
    }

    @GetMapping("/set")
    public void selectPiece(Integer matchId, Integer playerId, Integer firstSelectPiece) {
        matchApplicationService.firstSelectPiece(matchId, playerId, firstSelectPiece);
    }

}