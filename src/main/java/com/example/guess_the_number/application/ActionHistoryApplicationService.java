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

        ActionHistory actionHistory = actionHistoryDomainService.processDeclaration(match, player, declarationPiece);

        //ActionHistory.create(match,player,declarationPiece, judgement);
        actionHistoryRepository.save(actionHistory);

    }
}