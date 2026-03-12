package com.example.guess_the_number.application;

import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.entity.Users;
import com.example.guess_the_number.domain.factory.PlayerFactory;
import com.example.guess_the_number.domain.repository.MatchesRepository;
import com.example.guess_the_number.domain.repository.PlayersRepository;
import com.example.guess_the_number.domain.repository.UsersRepository;
import com.example.guess_the_number.domain.service.MatchDomainService;
import com.example.guess_the_number.mapper.MatchMapper;
import com.example.guess_the_number.presentation.dto.MatchRequest;
import com.example.guess_the_number.presentation.dto.MatchStatusResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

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
    //TODO NotfoundUserException　作る
    //TODO どっちのplayerが見つからないのか分かるようにする。今のままだとプレイヤー１がない場合どっちもいないのか１だけなのか分からない。
    //TODO エラーメッセージの定数化
    @Transactional
    public void joinMatch(MatchRequest matchRequest) {
        //登録済みのユーザーか審査
        Users user1 = usersRepository.findById(matchRequest.getPlayerId1())
                .orElseThrow(() -> new IllegalArgumentException("プレイヤー1が見つからない"));

        Users user2 = usersRepository.findById(matchRequest.getPlayerId2())
                .orElseThrow(() -> new IllegalArgumentException("プレイヤー2が見つからない"));

        //試合開始
        Matches newMatch = Matches.createStartMatch();
        //参加プレイヤー二人を試合に参加させる
        List<Players> players = playerFactory.joinPlayer(user1, user2, newMatch);
        //プレイヤーを保存
        playersRepository.saveAll(players);
        //先攻と後攻を決める
        newMatch.determineTurnPlayerId(players);
        //試合情報を保存
        matchesRepository.save(newMatch);

    }

    //TODO version（楽観的ロック）で実装　同時制御
    @Transactional
    public MatchStatusResponse firstSelectPiece(Integer matchId, Integer playerId, Integer firstSelectPiece) {
        Matches match = matchesRepository.findById(matchId).orElseThrow(() -> new IllegalArgumentException("試合が見つかりません"));
        Players player = playersRepository.findByMatch_MatchIdAndPlayerId(matchId, playerId)
                .orElseThrow(() -> new RuntimeException("プレイヤーが見つかりません"));
        //数選択
        player.selectPiece(firstSelectPiece);
        //プレイヤーが選択した回数を増やす
        matchesRepository.incrementReadyPlayerCount(matchId);
        Integer count = matchesRepository.getReadyPlayerCount(matchId);

        //二人が数選択済みなら
        if (count == 2) {
            List<Players> players = playersRepository.findByMatch_MatchId(matchId);
            //この試合にプレイヤーが二人いることをチェック（一応）
            matchDomainService.checkNumberOfPlayer(players);
            matchDomainService.calculateTotalPiece(match, players);
            match.changeStatusToDeclaration();
    }
        return matchMapper.toMatchStatusResponse(match);
    }

//    @Transactional
//    public void declarationTotalPiece(Integer matchId, Integer playerId, Integer declarationPiece){
//        //
//        Matches match = matchesRepository.findById(matchId).orElseThrow(() -> new RuntimeException("試合が見つかりません"));
//        match.getTurnPlayerId();
//
//    }


}
