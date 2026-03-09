package com.example.guess_the_number.application;

import com.example.guess_the_number.domain.entity.FirstOrSecond;
import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.repository.MatchesRepository;
import com.example.guess_the_number.domain.repository.PlayersRepository;
import com.example.guess_the_number.domain.service.MatchDomainService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class MatchApplicationService {
    private final MatchesRepository matchesRepository;
    private final PlayersRepository playersRepository;
    private final MatchDomainService matchDomainService;

    /*開始～数選択直前まで*/
    //TODO Usersテーブルがある前提の書き方に変える。受け取ったuserIDがDBに存在しているかチェックなければ例外
    //User u1 = userRepository.findById(u1Id).orElseThrow(() -> new UserNotFoundException(u1Id));
    @Transactional
    public void joinMatch(Integer myPlayerId, Integer opponentPlayerId) {
        //試合開始
        Matches newMatch = Matches.createStartMatch();

        //先攻と後攻を決める
        boolean isPlayerFirst = new Random().nextBoolean();
        FirstOrSecond p1Order = isPlayerFirst ? FirstOrSecond.FIRST : FirstOrSecond.SECOND;
        FirstOrSecond p2Order = isPlayerFirst ? FirstOrSecond.SECOND : FirstOrSecond.FIRST;

        Players p1 = Players.joinPlayer(myPlayerId, newMatch, p1Order);
        Players p2 = Players.joinPlayer(opponentPlayerId, newMatch, p2Order);

        Integer firstPlayerId = (p1.getFirstOrSecond() == FirstOrSecond.FIRST)?p1.getUniquePlayerId():p2.getUniquePlayerId();
        newMatch.setTurnPlayer(firstPlayerId);
        matchesRepository.save(newMatch);
        playersRepository.save(p1);
        playersRepository.save(p2);

    }

    //TODO varsion（楽観的ロック）で実装　同時制御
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
