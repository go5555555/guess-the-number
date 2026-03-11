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

    @Setter
    private String playerName;

    @ManyToOne
    @JoinColumn(name = "match_id")
    @Setter
    private Matches match;

    @Enumerated(EnumType.STRING)
    @Setter
    private FirstOrSecond firstOrSecond;

    private Integer firstSelectPiece;


    public void selectPiece(Integer firstSelectPiece) {
        if (this.firstSelectPiece != null) {
            throw new IllegalStateException("一度選んだ駒は変更できません！");
        }
        this.firstSelectPiece = firstSelectPiece;
    }

    public boolean isFirst() {
        return this.firstOrSecond.isFirst();
    }

}
