package com.example.guess_the_number.domain.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ActionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer actionId;

    @ManyToOne
    @JoinColumn(name = "match_id")
    private Matches match;

    @ManyToOne
    @JoinColumn(name = "player_id")
    private Players player;

    private Integer turnNumber;

    private Integer declarationPiece;

    @Enumerated(EnumType.STRING)
    private Judgement judgement;

    private LocalDateTime turnStartedAt;

    //
    private ActionHistory(Matches match, Players player, Integer declarationPiece, Judgement judgement) {
        if (match == null) throw new IllegalArgumentException("試合情報がnullです");
        if (player == null) throw new IllegalArgumentException("プレイヤー情報がnullです");

        this.match = match;
        this.player = player;
        this.turnNumber = match.getTurnCount();
        this.declarationPiece = declarationPiece;
        this.judgement = judgement;
        this.turnStartedAt = LocalDateTime.now();
    }

    public static ActionHistory create(Matches match, Players player, Integer declarationPiece, Judgement judgement) {
        return new ActionHistory(match, player, declarationPiece, judgement);
    }
}
