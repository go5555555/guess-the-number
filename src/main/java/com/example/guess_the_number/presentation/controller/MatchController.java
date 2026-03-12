package com.example.guess_the_number.presentation.controller;

import com.example.guess_the_number.application.MatchApplicationService;
import com.example.guess_the_number.presentation.dto.MatchRequest;
import com.example.guess_the_number.presentation.dto.MatchStatusResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/match")
@RequiredArgsConstructor
public class MatchController {

    private final MatchApplicationService matchApplicationService;

    @GetMapping("/start")
    public void testStart(@ModelAttribute MatchRequest matchRequest) {
        matchApplicationService.joinMatch(matchRequest);
    }

    @GetMapping("/set")
    public void selectPiece(Integer matchId, Integer playerId, Integer firstSelectPiece) {
        MatchStatusResponse matchStatusResponse = matchApplicationService.firstSelectPiece(matchId, playerId, firstSelectPiece);
    }

}