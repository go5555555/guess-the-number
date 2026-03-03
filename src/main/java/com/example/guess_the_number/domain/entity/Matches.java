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
    private Integer turnPlayer;

    private Integer readyPlayerCount = 0;

    @Setter
    private Integer totalPiece;

    private Integer turnNumber;

    @Setter
    private LocalDateTime matchStartedAt;

    private LocalDateTime turnStartedAt;

    private Integer winnerPlayerId;

    public static Matches createStartMatch(){
        Matches match = new Matches();
        match.setStatus(MatchStatus.IN_PROGRESS);
        match.setMatchStartedAt(LocalDateTime.now());
        return match;
    }
}
