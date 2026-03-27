package com.example.guess_the_number.presentation.controller;

import com.example.guess_the_number.application.MatchApplicationService;
import com.example.guess_the_number.presentation.dto.MatchStartRequest;
import com.example.guess_the_number.presentation.dto.MatchStartResponse;
import com.example.guess_the_number.presentation.dto.FirstSelectPieceResponse;
import com.example.guess_the_number.presentation.dto.FirstSelectPieceRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/match")
@RequiredArgsConstructor
public class MatchController {

    private final MatchApplicationService matchApplicationService;

    @PostMapping("/start")
    public ResponseEntity<MatchStartResponse> matchStart(@RequestBody MatchStartRequest matchStartRequest) {
        MatchStartResponse response = matchApplicationService.joinMatch(matchStartRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/set")
    public ResponseEntity<FirstSelectPieceResponse> selectPiece(@RequestBody FirstSelectPieceRequest firstSelectPieceRequest) {
        FirstSelectPieceResponse response = matchApplicationService.firstSelectPiece(firstSelectPieceRequest);
        return ResponseEntity.ok(response);
    }

}