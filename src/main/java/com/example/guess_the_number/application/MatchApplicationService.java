package com.example.guess_the_number.application;

import com.example.guess_the_number.domain.entity.FirstOrSecond;
import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.entity.Users;
import com.example.guess_the_number.domain.repository.MatchesRepository;
import com.example.guess_the_number.domain.repository.PlayersRepository;
import com.example.guess_the_number.domain.repository.UsersRepository;
import com.example.guess_the_number.domain.service.MatchDomainService;
import com.example.guess_the_number.presentation.dto.MatchRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class MatchApplicationService {
    private final UsersRepository usersRepository;
    private final MatchesRepository matchesRepository;
    private final PlayersRepository playersRepository;
    private final MatchDomainService matchDomainService;


    /*開始～数選択直前まで*/
    //TODO NotfoundUserExeption　作ったほうがいいかな？
    @Transactional
    //登録済みのユーザーか審査
    public void joinMatch(MatchRequest matchRequest) {
        Users user1 = usersRepository.findById(matchRequest.getPlayerId1())
                .orElseThrow(() -> new IllegalArgumentException("プレイヤー1が見つからない"));

        Users user2 = usersRepository.findById(matchRequest.getPlayerId2())
                .orElseThrow(() -> new IllegalArgumentException("プレイヤー2が見つからない"));

        //試合開始
        Matches newMatch = Matches.createStartMatch();

        //先攻と後攻を決める
        List<Players> players = Players.joinPlayer(user1, user2 ,newMatch);
        newMatch.determineTurnPlayerId(players);

        matchesRepository.save(newMatch);
        playersRepository.saveAll(players);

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
