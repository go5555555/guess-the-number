package com.example.guess_the_number.domain.entity;

import com.example.guess_the_number.MatchStatus;
import com.example.guess_the_number.domain.exception.GameBusinessException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Matches {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)//自動採番
    private Integer matchId;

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

    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Players> participationPlayers = new ArrayList<>();

    @Setter
    private Integer winnerPlayerId;

    @Setter
    @Enumerated(EnumType.STRING)
    private Judgement judgement;

    public static Matches create() {
        return new Matches();
    }

    public List<Players> addParticipationPlayer(Players candidatePlayer) {
        if (this.participationPlayers == null) {
            this.participationPlayers = new ArrayList<>();
        }
        boolean alreadyJoined = this.participationPlayers.stream().anyMatch(p -> p.getPlayerId().equals(candidatePlayer.getPlayerId()));
        if (alreadyJoined) {
            throw new GameBusinessException("既に参加しています（ID: " + candidatePlayer.getPlayerId() + "）");
        }

        //上の処理を抜けて参加が認められる
        this.participationPlayers.add(candidatePlayer);
        candidatePlayer.setMatch(this);
        return this.participationPlayers;

    }

    public void changeStatusToSelecting() {
        this.status = MatchStatus.SELECTING;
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
