package com.example.guess_the_number.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@AllArgsConstructor
public class Players {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer playerId;

    @ManyToOne
    @JoinColumn(name = "match_id")
    private Matches match;

    private Integer firstSelectNumber;

    public static Players createForMatch(Matches match, Integer number) {
        Players player = new Players();
        player.match = match;
        player.firstSelectNumber = number;
        return player;
    }

}
