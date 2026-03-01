package com.example.guess_the_number.domain.entity;

import com.example.guess_the_number.MatchStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
public class Matches {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)//自動採番
    private Integer matchId;

    @Enumerated(EnumType.STRING)
    private MatchStatus status;

    @ManyToOne
    private Players turnPlayerId;

    private Integer totalNumber;

    private Integer turnNumber;

    private LocalDateTime turnStarted_at;

    @ManyToOne
    private Players winner_playerId;//Playerクラスを作る

    private LocalDateTime matchStarted_At;

}
