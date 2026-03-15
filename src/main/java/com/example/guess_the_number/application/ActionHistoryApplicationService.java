package com.example.guess_the_number.application;

import com.example.guess_the_number.domain.entity.ActionHistory;
import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.repository.ActionHistoryRepository;
import com.example.guess_the_number.domain.repository.MatchesRepository;
import com.example.guess_the_number.domain.service.ActionHistoryDomainService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActionHistoryApplicationService {
    private final MatchesRepository matchesRepository;
    private final ActionHistoryDomainService actionHistoryDomainService;
    private final ActionHistoryRepository actionHistoryRepository;

    @Transactional
    public void declarationTotalPiece(Players player, Integer declarationPiece) {
        Matches match = matchesRepository.findById(player.getMatch().getMatchId()).orElseThrow(() -> new RuntimeException("試合が見つかりません"));

        matchesRepository.incrementTurnCount(match.getMatchId());

        //先攻後攻確認
        actionHistoryDomainService.validatePlayerTurn(match, player);

        List<ActionHistory> oldActionHistory = actionHistoryRepository.findByMatch_MatchId(match.getMatchId());
        ActionHistory newActionHistory = actionHistoryDomainService.processDeclaration(match, player, declarationPiece,oldActionHistory);

        actionHistoryRepository.save(newActionHistory);

    }
}