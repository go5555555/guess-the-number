package com.example.guess_the_number.presentation;

import com.example.guess_the_number.application.MatchApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class MatchController {

    private final MatchApplicationService matchApplicationService;

    @GetMapping("/start")
    public String testStart(Integer myPlayerId, Integer opponentPlayerId) {
        matchApplicationService.joinMatch( myPlayerId, opponentPlayerId);
        return "DBを確認してみて！試合が作られたはずだぞ！";
    }
}