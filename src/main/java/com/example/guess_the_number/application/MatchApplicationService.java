package com.example.guess_the_number.application;

import com.example.guess_the_number.MatchStatus;
import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.entity.Users;
import com.example.guess_the_number.domain.factory.PlayerFactory;
import com.example.guess_the_number.domain.repository.MatchesRepository;
import com.example.guess_the_number.domain.repository.PlayersRepository;
import com.example.guess_the_number.domain.repository.UsersRepository;
import com.example.guess_the_number.domain.service.MatchDomainService;
import com.example.guess_the_number.mapper.MatchMapper;
import com.example.guess_the_number.presentation.dto.MatchStartRequest;
import com.example.guess_the_number.presentation.dto.MatchStartResponse;
import com.example.guess_the_number.presentation.dto.FirstSelectPieceResponse;
import com.example.guess_the_number.presentation.dto.FirstSelectPieceRequest;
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
    //TODO Not foundUserException　作る
    //TODO どっちのplayerが見つからないのか分かるようにする。今のままだとプレイヤー１がない場合どっちもいないのか１だけなのか分からない。
    //TODO エラーメッセージの定数化
    @Transactional
    public MatchStartResponse joinMatch(MatchStartRequest matchStartRequest) {
        //登録済みのユーザーか審査
        Users user = usersRepository.findById(matchStartRequest.playerId())
                .orElseThrow(() -> new IllegalArgumentException("プレイヤーが見つからない"));

        Optional<Matches> waitingMatch = matchesRepository.findFirstByStatusOrderByMatchStartedAtAsc(MatchStatus.PREPARING);
        //試合開始
        Matches targetMatch;
        if (waitingMatch.isEmpty()) {
            targetMatch = Matches.create();
            matchesRepository.save(targetMatch);
        } else {
            targetMatch = waitingMatch.get();
            targetMatch.setStatus(MatchStatus.SELECTING);
        }

        // 3. プレイヤー参加（共通処理）
        List<Players> players = playersRepository.findByMatchMatchId(targetMatch.getMatchId());
        playersRepository.saveAll(playerFactory.joinPlayer(user,players, targetMatch));

        // プレイヤーが2人揃った時だけの処理
        if (targetMatch.getStatus() == MatchStatus.SELECTING) {
            //List<Players> matchPlayers = playersRepository.findByMatchMatchId(targetMatch.getMatchId());
            targetMatch.determineTurnPlayerId(players);
            matchesRepository.save(targetMatch);
        }
        return matchMapper.toMatchStartResponse(targetMatch);

    }

    //TODO version（楽観的ロック）で実装　同時制御
    @Transactional
    public FirstSelectPieceResponse firstSelectPiece(FirstSelectPieceRequest firstSelectPieceRequest) {
        Integer matchId = firstSelectPieceRequest.matchId();
        Integer playerId = firstSelectPieceRequest.playerId();
        Integer firstSelectPiece = firstSelectPieceRequest.firstSelectPiece();


        Matches match = matchesRepository.findById(matchId).orElseThrow(() -> new IllegalArgumentException("試合が見つかりません"));
        Players player = playersRepository.findByMatchMatchIdAndPlayerId(matchId, playerId)
                .orElseThrow(() -> new RuntimeException("プレイヤーが見つかりません"));
        //数選択
        player.selectPiece(firstSelectPiece);
        //プレイヤーが選択した回数を増やす
        matchesRepository.incrementReadyPlayerCount(matchId);
        Integer count = matchesRepository.getReadyPlayerCount(matchId);

        //二人が数選択済みなら
        if (count == 2) {
            List<Players> players = playersRepository.findByMatchMatchId(matchId);
            //この試合にプレイヤーが二人いることをチェック（一応）
            matchDomainService.checkNumberOfPlayer(players);
            matchDomainService.calculateTotalPiece(match, players);
            match.changeStatusToDeclaration();
        }
        return matchMapper.toFirstSelectPieceResponse(match);
    }

}