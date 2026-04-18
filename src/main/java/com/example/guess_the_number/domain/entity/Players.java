package com.example.guess_the_number.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = {"match_id", "player_id"})
})
public class Players {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer uniquePlayerId;

    @Setter
    @NotNull
    private Integer playerId;

    @Setter
    @NotBlank
    private String playerName;

    //LAZYはプレイヤーをセレクトした際にMatchesを自動で取得しないようにする設定。（無駄なセレクトをしないため）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id")
    @Setter
    @NotNull
    private Matches match;

    @Enumerated(EnumType.STRING)
    @Setter
    private FirstOrSecond firstOrSecond;

    private Integer firstSelectPiece;

    public static Players create() {
        return new Players();
    }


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
