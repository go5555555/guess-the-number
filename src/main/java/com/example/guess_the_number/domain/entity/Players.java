package com.example.guess_the_number.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    @Setter
    private Integer playerId;

    @ManyToOne
    @JoinColumn(name = "match_id")
    private Matches match;

    @Enumerated(EnumType.STRING)
    private FirstOrSecond firstOrSecond;

    private Integer firstSelectNumber;

    public static Players joinPlayer(Integer playerId,Matches match,FirstOrSecond firstOrSecond) {
        Players player = new Players();
        player.playerId = playerId;
        player.match = match;
        player.firstOrSecond = firstOrSecond;
        return player;
    }

}
