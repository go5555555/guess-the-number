package com.example.guess_the_number.domain.factory;

import com.example.guess_the_number.domain.entity.FirstOrSecond;
import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.entity.Users;
import com.example.guess_the_number.domain.exception.GameBusinessException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class PlayerFactory {

    public List<Players> joinPlayer(Users user, List<Players> players, Matches match) {

        //現状nullが入ることはなさそうだけど一応nullチェックしておく
        if (players == null) {
            players = new ArrayList<>();
        }
        boolean alreadyJoined = players.stream().anyMatch(p -> p.getPlayerId().equals(user.getUserId()));

        if (alreadyJoined) {
            throw new GameBusinessException("既に参加しています（ID: " + user.getUserId() + "）");
        }

        Players player = Players.create();
        player.setPlayerId(user.getUserId());
        player.setPlayerName(user.getUserName());
        player.setMatch(match);
        players.add(player);
        if (players.size() == 2) {
            boolean isPlayerFirst = new Random().nextBoolean();
            players.get(0).setFirstOrSecond(isPlayerFirst ? FirstOrSecond.FIRST : FirstOrSecond.SECOND);
            players.get(1).setFirstOrSecond(isPlayerFirst ? FirstOrSecond.SECOND : FirstOrSecond.FIRST);
        }
        return players;
    }
}
