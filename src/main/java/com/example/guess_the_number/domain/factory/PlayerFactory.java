package com.example.guess_the_number.domain.factory;

import com.example.guess_the_number.domain.entity.FirstOrSecond;
import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.entity.Users;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

@Component
public class PlayerFactory {

    public List<Players> joinPlayer(Users user, Matches match) {
        //ユーザー情報をプレイヤー情報としてセット（あくまで候補者）
        Players candidatePlayer = Players.create();
        candidatePlayer.setPlayerId(user.getUserId());
        candidatePlayer.setPlayerName(user.getUserName());

        //試合に候補プレイヤーを参加させるかどうか決める(返ってきたときには参加ＯＫだから変数名を変えてる)
        List<Players> participationPlayers = match.addParticipationPlayer(candidatePlayer);

        //参加プレイヤーが二人そろったら
        if (participationPlayers.size() == 2) {
            boolean isPlayerFirst = new Random().nextBoolean();
            participationPlayers.get(0).setFirstOrSecond(isPlayerFirst ? FirstOrSecond.FIRST : FirstOrSecond.SECOND);
            participationPlayers.get(1).setFirstOrSecond(isPlayerFirst ? FirstOrSecond.SECOND : FirstOrSecond.FIRST);
        }
        return participationPlayers;
    }
}
