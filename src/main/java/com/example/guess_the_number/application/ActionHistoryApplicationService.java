package com.example.guess_the_number.application;

import com.example.guess_the_number.domain.entity.ActionHistory;
import com.example.guess_the_number.domain.entity.Judgement;
import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.repository.ActionHistoryRepository;
import com.example.guess_the_number.domain.repository.MatchesRepository;
import com.example.guess_the_number.domain.repository.PlayersRepository;
import com.example.guess_the_number.domain.service.ActionHistoryDomainService;
import com.example.guess_the_number.mapper.ActionHistoryMapper;
import com.example.guess_the_number.presentation.dto.DeclarationPieceRequest;
import com.example.guess_the_number.presentation.dto.DeclarationPieceResponse;
import com.example.guess_the_number.presentation.dto.FinishReasonRequest;
import com.example.guess_the_number.presentation.dto.FinishReasonResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActionHistoryApplicationService {
    private final MatchesRepository matchesRepository;
    private final PlayersRepository playersRepository;
    private final ActionHistoryDomainService actionHistoryDomainService;
    private final ActionHistoryRepository actionHistoryRepository;
    private final ActionHistoryMapper actionHistoryMapper;

    @Transactional
    public DeclarationPieceResponse declarationTotalPiece(DeclarationPieceRequest declarationPieceRequest) {
        Integer uniquePlayerId = declarationPieceRequest.uniquePlayerId();
        Integer declarationPiece = declarationPieceRequest.declarationPiece();

        Players player = playersRepository.findByUniquePlayer(uniquePlayerId);
        Matches match = matchesRepository.findById(player.getMatch().getMatchId()).orElseThrow(() -> new RuntimeException("試合が見つかりません"));
        //先攻後攻確認　ターン数を＋する前のチェックだから、偶数が先攻・奇数なら後攻
        actionHistoryDomainService.validatePlayerTurn(match, player);
        //ターン数を増やす
        match.setTurnCount(match.getTurnCount() + 1);

        List<ActionHistory> oldActionHistory = actionHistoryRepository.findByMatch_MatchId(match.getMatchId());
        List<Integer> enemyDeclarationPiece = actionHistoryRepository.findEnemyDeclarationPiece(match.getMatchId(), player.getUniquePlayerId());
        ActionHistory newActionHistory = actionHistoryDomainService.processDeclaration(match, player, declarationPiece, oldActionHistory, enemyDeclarationPiece);
        actionHistoryRepository.save(newActionHistory);

        Judgement judgement = newActionHistory.getJudgement();
        if (judgement.isOutOrCorrect()) {
            Integer enemyId = (judgement.isOut())
                    ? playersRepository.findEnemyPlayer(match.getMatchId(), uniquePlayerId).getUniquePlayerId()
                    : null;
            match.processGameEnd(uniquePlayerId, enemyId);
        }
        return actionHistoryMapper.toDeclarationPieceResponse(match, player);
    }

    @Transactional
    public FinishReasonResponse finishReason(FinishReasonRequest finishReasonRequest) {
        Integer matchId = finishReasonRequest.matchId();
        Integer uniquePlayerId = finishReasonRequest.uniquePlayerId();

        Matches match = matchesRepository.findById(matchId).orElseThrow(() -> new RuntimeException("試合が見つかりません"));
        Players player = playersRepository.findByMatchMatchIdAndUniquePlayerId(matchId, uniquePlayerId).orElseThrow(() -> new RuntimeException("プレイヤーが見つかりません"));

        Integer lastDeclarationPiece = actionHistoryRepository.findLastDeclarationPiece(matchId, PageRequest.of(0, 1)).orElseThrow(() -> new RuntimeException("最終宣言数が取得できませんでした"));


        List<Integer> myDeclarationPiece = actionHistoryRepository.findMyDeclarationPiece(matchId, uniquePlayerId);
        List<Integer> enemyDeclarationPiece = actionHistoryRepository.findEnemyDeclarationPiece(matchId, uniquePlayerId);

        return actionHistoryMapper.toFinishReasonResponse(actionHistoryDomainService.finishReasonFetch(match, player, lastDeclarationPiece, myDeclarationPiece, enemyDeclarationPiece));

    }

}