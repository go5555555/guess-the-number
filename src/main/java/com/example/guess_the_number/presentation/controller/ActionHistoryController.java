package com.example.guess_the_number.presentation.controller;

import com.example.guess_the_number.application.ActionHistoryApplicationService;
import com.example.guess_the_number.presentation.dto.DeclarationPieceRequest;
import com.example.guess_the_number.presentation.dto.DeclarationPieceResponse;
import com.example.guess_the_number.presentation.dto.FinishReasonRequest;
import com.example.guess_the_number.presentation.dto.FinishReasonResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/game")
@RequiredArgsConstructor
public class ActionHistoryController {
    private final ActionHistoryApplicationService actionHistoryApplicationService;

    @PostMapping("/start")
    public ResponseEntity<DeclarationPieceResponse> startTurn(@RequestBody DeclarationPieceRequest declarationPieceRequest) {
        DeclarationPieceResponse response = actionHistoryApplicationService.declarationTotalPiece(declarationPieceRequest);
        return ResponseEntity.ok(response);
    }

    //TODO なぜ試合が終わったのか情報の取得はここでやろうかな
    @PostMapping("/finish")
    public ResponseEntity<FinishReasonResponse> finishReason(@RequestBody FinishReasonRequest finishReasonRequest) {
        FinishReasonResponse response = actionHistoryApplicationService.finishReason(finishReasonRequest);
        return ResponseEntity.ok(response);
    }

}