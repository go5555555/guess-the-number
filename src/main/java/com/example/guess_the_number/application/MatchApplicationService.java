package com.example.guess_the_number.application;

import com.example.guess_the_number.MatchStatus;
import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.entity.Users;
import com.example.guess_the_number.domain.exception.GameBusinessException;
import com.example.guess_the_number.domain.factory.PlayerFactory;
import com.example.guess_the_number.domain.repository.MatchesRepository;
import com.example.guess_the_number.domain.repository.PlayersRepository;
import com.example.guess_the_number.domain.repository.UsersRepository;
import com.example.guess_the_number.domain.service.MatchDomainService;
import com.example.guess_the_number.mapper.MatchMapper;
import com.example.guess_the_number.presentation.dto.FirstSelectPieceRequest;
import com.example.guess_the_number.presentation.dto.FirstSelectPieceResponse;
import com.example.guess_the_number.presentation.dto.MatchStartRequest;
import com.example.guess_the_number.presentation.dto.MatchStartResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MatchApplicationService {
    private final UsersRepository usersRepository;
    private final MatchesRepository matchesRepository;
    private final PlayersRepository playersRepository;
    private final MatchDomainService matchDomainService;
    private final PlayerFactory playerFactory;
    private final MatchMapper matchMapper;

    /*開始～数選択直前まで*/
    //TODO エラーメッセージの定数化
    @Transactional
    public MatchStartResponse joinMatch(MatchStartRequest matchStartRequest) {
        //登録済みのユーザーか審査
        Users user = usersRepository.findById(matchStartRequest.playerId())
                .orElseThrow(() -> new EntityNotFoundException("指定されたプレイヤー(ID:" + matchStartRequest.playerId() + ")は存在しません"));

        Optional<Matches> waitingMatch = matchesRepository.findFirstByStatusOrderByMatchStartedAtAsc(MatchStatus.PREPARING);
        //試合開始
        Matches targetMatch;
        if (waitingMatch.isEmpty()) {
            targetMatch = Matches.create();
            matchesRepository.save(targetMatch);
        } else {
            targetMatch = waitingMatch.get();
            if (targetMatch.getStatus() != MatchStatus.PREPARING) {
                matchesRepository.findById(targetMatch.getMatchId()).orElseThrow(() -> new EntityNotFoundException("試合が存在しません"));
            }
        }
        // 既に参加を許可されたプレイヤー
        List<Players> players = playerFactory.joinPlayer(user, targetMatch);
        //ここでSAVEすることで、playerのuniquePlayerIdが採番される
        matchesRepository.save(targetMatch);
        if (players.size() == 2) {
            targetMatch.determineTurnPlayerId(players);
            //ステータス変更は最後の最後がいい気がしたのでここにした
            targetMatch.changeStatusToSelecting();
        }
        return matchMapper.toMatchStartResponse(targetMatch, players);
    }

    //TODO ブラウザ強制と閉じとかの予期せぬ切断に対する対策は余裕があったら実装
    //マッチする前にキャンセルボタン押した場合の退出
    @Transactional
    public void leaveMatch(Integer matchId, Integer userId) {
        Matches match = matchesRepository.findById(matchId)
                .orElseThrow(() -> new GameBusinessException("試合が見つかりません"));

        if (match.getStatus().isPreparing()) {
            // マッチング前：潔く試合ごと削除（カスケードでPlayerも消える）
            matchesRepository.delete(match);
        } else {
            //TODO マッチした後の退出処理は後で実装
            //handleForfeiture(match, userId);
        }
    }

    @Transactional
    public FirstSelectPieceResponse firstSelectPiece(FirstSelectPieceRequest firstSelectPieceRequest) {
        Integer matchId = firstSelectPieceRequest.matchId();
        Integer uniquePlayerId = firstSelectPieceRequest.uniquePlayerId();
        Integer firstSelectPiece = firstSelectPieceRequest.firstSelectPiece();

        Matches match = matchesRepository.findById(matchId).orElseThrow(() -> new EntityNotFoundException("試合が見つかりません"));
        Players player = playersRepository.findByMatchMatchIdAndUniquePlayerId(matchId, uniquePlayerId)
                .orElseThrow(() -> new EntityNotFoundException("プレイヤーが見つかりません"));

        //数選択
        player.selectPiece(firstSelectPiece);
        //プレイヤーが選択した回数を増やす
        matchesRepository.incrementReadyPlayerCount(matchId);
        Integer count = matchesRepository.getReadyPlayerCount(matchId);

        //二人が数選択済みなら
        if (count == 2) {
            List<Players> players = playersRepository.findByMatchMatchId(matchId);
            //この試合にプレイヤーが二人いることをチェック（一応）
            matchDomainService.validationNumberOfPlayer(players);
            matchDomainService.calculateTotalPiece(match, players);
            match.changeStatusToDeclaration();
        }
        return matchMapper.toFirstSelectPieceResponse(match, player);
    }

}