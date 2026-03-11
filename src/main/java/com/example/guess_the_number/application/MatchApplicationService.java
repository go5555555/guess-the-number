package com.example.guess_the_number.application;

import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.entity.Users;
import com.example.guess_the_number.domain.factory.PlayerFactory;
import com.example.guess_the_number.domain.repository.MatchesRepository;
import com.example.guess_the_number.domain.repository.PlayersRepository;
import com.example.guess_the_number.domain.repository.UsersRepository;
import com.example.guess_the_number.domain.service.MatchDomainService;
import com.example.guess_the_number.presentation.dto.MatchRequest;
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


    /*開始～数選択直前まで*/
    //TODO NotfoundUserException　作る　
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
    public void firstSelectPiece(Integer matchId, Integer playerId, Integer firstSelectPiece) {

        Players player = playersRepository.findByMatch_MatchIdAndPlayerId(matchId, playerId)
                .orElseThrow(() -> new RuntimeException("プレイヤーが見つかりません"));

        player.selectPiece(firstSelectPiece);

        playersRepository.save(player);

        matchesRepository.incrementReadyPlayerCount(matchId);

        Integer count = matchesRepository.getReadyPlayerCount(matchId);

        if (count == 2) {
            Matches matches = matchesRepository.findById(matchId)
                    .orElseThrow(() -> new IllegalArgumentException("試合が見つかりません"));
            List<Players> players = playersRepository.findByMatch_MatchId(matchId);
            matchDomainService.calculateTotal(matches, players);
            matchesRepository.save(matches);
            System.out.println("全員揃った！試合開始フェーズへ移行します。");
        }
    }

}
