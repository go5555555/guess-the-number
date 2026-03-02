package com.example.guess_the_number.domain.entity;

import com.example.guess_the_number.MatchStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
public class Matches {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)//自動採番
    private Integer matchId;

    @Setter
    @Enumerated(EnumType.STRING)
    private MatchStatus status;

    @Setter
    @ManyToOne
    @JoinColumn(name = "turn_player_id")//これがないとカラム名がturn_player_unique_player_idになってしまう。
    private Players turnPlayer;

    private Integer readyPlayerCount = 0;

    private Integer totalPiece;

    private Integer turnNumber;

    @Setter
    private LocalDateTime matchStartedAt;

    private LocalDateTime turnStartedAt;

    @ManyToOne
    @JoinColumn(name = "winner_player_id")//これがないとカラム名がwinner_player_unique_player_idになってしまう。
    private Players winnerPlayer;


    public static Matches createStartMatch(){
        Matches match = new Matches();
        match.setStatus(MatchStatus.IN_PROGRESS);
        match.setMatchStartedAt(LocalDateTime.now());
        return match;
    }
}
