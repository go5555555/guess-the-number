package com.example.guess_the_number.presentation.controller;

import com.example.guess_the_number.application.ActionHistoryApplicationService;
import com.example.guess_the_number.presentation.dto.ActionRequest;
import lombok.RequiredArgsConstructor;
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
    public void startTurn(@RequestBody ActionRequest actionRequest) {
        actionHistoryApplicationService.declarationTotalPiece(actionRequest);
    }

}