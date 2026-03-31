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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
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

    //TODO Matchesへ保存して、その内容をActionHistoryに保存にしたほうがいいかも。そしたらMatchesにだけバリデーション作ればLOGは安全
    @Transactional
    public DeclarationPieceResponse declarationTotalPiece(DeclarationPieceRequest declarationPieceRequest) {
        Integer uniquePlayerId = declarationPieceRequest.uniquePlayerId();
        Integer declarationPiece = declarationPieceRequest.declarationPiece();

        Players player = playersRepository.findByUniquePlayer(uniquePlayerId);
        Matches match = matchesRepository.findById(player.getMatch().getMatchId()).orElseThrow(() -> new RuntimeException("試合が見つかりません"));
        //先攻後攻確認　ターン数を＋する前のチェックだから、偶数が先攻・奇数なら後攻
        actionHistoryDomainService.validatePlayerTurn(match, player);
        //ターン数を増やす
        match.setTurnCount(match.getTurnCount()+1);

        List<ActionHistory> oldActionHistory = actionHistoryRepository.findByMatch_MatchId(match.getMatchId());
        List<Integer> enemyDeclarationPiece = actionHistoryRepository.getEnemyDeclarationPiece(match.getMatchId(),player.getPlayerId());
        ActionHistory newActionHistory = actionHistoryDomainService.processDeclaration(match, player, declarationPiece,oldActionHistory,enemyDeclarationPiece);
        actionHistoryRepository.save(newActionHistory);

        Judgement judgement = newActionHistory.getJudgement();
        if(judgement.isOutOrCorrect()){
            Integer enemyId = (judgement.isOut())
                    ? playersRepository.findEnemyPlayer(match.getMatchId(), uniquePlayerId).getUniquePlayerId()
                    : null;
            match.processGameEnd(uniquePlayerId, enemyId);
        }
        return actionHistoryMapper.toDeclarationPieceResponse(match,player);
    }
}