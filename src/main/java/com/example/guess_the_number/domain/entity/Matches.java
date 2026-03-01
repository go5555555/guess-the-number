package com.example.guess_the_number.domain.entity;

import com.example.guess_the_number.MatchStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Matches {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)//自動採番
    private Integer matchId;

    @Setter
    @Enumerated(EnumType.STRING)
    private MatchStatus status;

    @ManyToOne
    private Players turnPlayerId;

    private Integer totalNumber;

    private Integer turnNumber;

    private LocalDateTime turnStartedAt;

    @ManyToOne
    private Players winnerPlayerId;//Playerクラスを作る

    @Setter
    private LocalDateTime matchStartedAt;


    public static Matches createStartMatch(){
        Matches match = new Matches();
        match.setStatus(MatchStatus.IN_PROGRESS);
        match.setMatchStartedAt(LocalDateTime.now());
        return match;
    }
}
