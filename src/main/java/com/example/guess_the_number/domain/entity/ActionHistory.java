package com.example.guess_the_number.domain.entity;


import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Getter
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

    private Integer declarationNumber;

    private LocalDateTime turnStartedAt;
}
