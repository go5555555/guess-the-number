package com.example.guess_the_number.domain.factory;

import com.example.guess_the_number.domain.entity.FirstOrSecond;
import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.entity.Users;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class PlayerFactory {

    public List<Players> joinPlayer(Users user1, Users user2, Matches match) {

        List<Users> users = List.of(user1, user2);
        List<Players> players = new ArrayList<>();
        boolean isPlayerFirst = new Random().nextBoolean();

        for (int i = 0; i < users.size(); i++) {
            Users user = users.get(i);
            Players player = Players.create();

            player.setPlayerId(user.getUserId());
            player.setPlayerName(user.getUserName());
            player.setMatch(match);

            if (i == 0) {
                player.setFirstOrSecond(isPlayerFirst ? FirstOrSecond.FIRST : FirstOrSecond.SECOND);
            } else {
                player.setFirstOrSecond(isPlayerFirst ? FirstOrSecond.SECOND : FirstOrSecond.FIRST);
            }
            players.add(player);
        }
        return players;
    }
}
