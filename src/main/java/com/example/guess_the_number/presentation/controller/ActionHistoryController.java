package com.example.guess_the_number.presentation.controller;

import com.example.guess_the_number.application.ActionHistoryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/match")
@RequiredArgsConstructor
public class ActionHistoryController {

    private final ActionHistoryApplicationService actionHistoryApplicationService;

}