package com.example.guess_the_number.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.catalina.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = {"match_id", "player_id"})
})
public class Players {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer uniquePlayerId;

    private Integer playerId;

    private String playerName;

    @ManyToOne
    @JoinColumn(name = "match_id")
    private Matches match;

    @Enumerated(EnumType.STRING)
    private FirstOrSecond firstOrSecond;

    private Integer firstSelectPiece;

    public static List<Players> joinPlayer(Users user1, Users user2, Matches match) {
        Players player1 = new Players();
        Players player2 = new Players();

        player1.playerId = user1.getUserId();
        player2.playerId = user2.getUserId();
        player1.playerName = user1.getUserName();
        player2.playerName = user2.getUserName();
        player1.match = match;
        player2.match = match;

        boolean isPlayerFirst = new Random().nextBoolean();
        player1.firstOrSecond = isPlayerFirst ? FirstOrSecond.FIRST : FirstOrSecond.SECOND;
        player2.firstOrSecond = isPlayerFirst ? FirstOrSecond.SECOND : FirstOrSecond.FIRST;

        List<Players> players = new ArrayList<>();
        players.add(player1);
        players.add(player2);
        return players;
    }

    public void selectPiece(Integer firstSelectPiece){
        if (this.firstSelectPiece != null) {
            throw new IllegalStateException("一度選んだ駒は変更できません！");
        }
        this.firstSelectPiece = firstSelectPiece;
    }

    public boolean isFirst() {
        return this.firstOrSecond.isFirst();
    }

}
