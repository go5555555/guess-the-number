package com.example.guess_the_number.application;

import com.example.guess_the_number.domain.entity.FirstOrSecond;
import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.repository.MatchesRepository;
import com.example.guess_the_number.domain.repository.PlayersRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
@RequiredArgsConstructor
public class MatchApplicationService {
    private final MatchesRepository matchesRepository;
    private final PlayersRepository playersRepository;

    @Transactional
    public void joinMatch(Integer myPlayerId, Integer opponentPlayerId) {
        //試合開始
        Matches newMatch = Matches.createStartMatch();

        //先攻と後攻を決める
        boolean isPlayerFirst = new Random().nextBoolean();
        FirstOrSecond p1Order = isPlayerFirst ? FirstOrSecond.FIRST : FirstOrSecond.SECOND;
        FirstOrSecond p2Order = isPlayerFirst ? FirstOrSecond.SECOND : FirstOrSecond.FIRST;

        Players p1 = Players.joinPlayer(myPlayerId,newMatch, p1Order);
        Players p2 = Players.joinPlayer(opponentPlayerId,newMatch, p2Order);

        if(p1.getFirstOrSecond() == FirstOrSecond.FIRST){
            newMatch.setTurnPlayer(p1);
            matchesRepository.save(newMatch);
        }
        else{
            newMatch.setTurnPlayer(p2);
            matchesRepository.save(newMatch);
        }
        playersRepository.save(p1);
        playersRepository.save(p2);

    }

}
