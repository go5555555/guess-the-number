package com.example.guess_the_number.domain.entity;

import com.example.guess_the_number.MatchStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Matches {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)//自動採番
    private Integer matchId;

    @Setter
    @Enumerated(EnumType.STRING)
    private MatchStatus status = MatchStatus.PREPARING;

    //uniquePlayerIdを持たせてる
    private Integer turnPlayerId;

    private Integer readyPlayerCount = 0;

    @Setter
    private Integer totalPiece;

    @Setter
    private Integer turnCount = 0;

    @Setter
    private LocalDateTime matchStartedAt = LocalDateTime.now();

    @Setter
    private Integer winnerPlayerId;

    @Setter
    @Enumerated(EnumType.STRING)
    private Judgement judgement;

    @Setter
    private Integer outReasonId;

    public static Matches create() {
        return new Matches();
    }

    public void determineTurnPlayerId(List<Players> players) {
        this.turnPlayerId = players.stream()
                .filter(Players::isFirst) // isFirst()がtrueのやつを探す
                .findFirst()              // 最初の1人を見つける
                .map(Players::getUniquePlayerId) // IDを取り出す
                .orElseThrow();           // もし誰もFIRSTじゃなかったらエラーを出す
    }

    public void changeStatusToDeclaration() {
        this.status = MatchStatus.NUMBER_DECLARATION;
    }

    public void processGameEnd(Integer uniquePlayerId, Integer enemyId) {
        if (enemyId == null) {
            this.setWinnerPlayerId(uniquePlayerId);
        } else {
            this.setWinnerPlayerId(enemyId);
        }
    }

}
