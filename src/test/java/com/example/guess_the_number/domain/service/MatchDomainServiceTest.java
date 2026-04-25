package com.example.guess_the_number.domain.service;

import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.exception.GameBusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MatchDomainServiceTest {
    private final MatchDomainService matchDomainService = new MatchDomainService();

    @DisplayName("正常系：初期選択数の合計値が一致すること")
    @Test
    void calculateTotalPiece_初期選択数の合計値が一致すること() {
        Matches match = Matches.create();
        List<Players> players = new ArrayList<>();
        Players player1 = Players.create();
        player1.selectPiece(10);
        players.add(player1);
        Players player2 = Players.create();
        player2.selectPiece(10);
        players.add(player2);
        Integer totalPiece = player1.getFirstSelectPiece() + player2.getFirstSelectPiece();
        matchDomainService.calculateTotalPiece(match, players);

        assertEquals(totalPiece, match.getTotalPiece(), "firstSelectPieceの合計数と一致していること");
    }

    @DisplayName("異常系：初期選択数に0が選択された場合例外が発生すること")
    @Test
    void calculateTotalPiece_初期選択数に0が選択された場合例外が発生すること() {
        Matches match = Matches.create();
        List<Players> players = new ArrayList<>();
        Players player1 = Players.create();
        player1.selectPiece(1);
        players.add(player1);
        Players player2 = Players.create();
        player2.selectPiece(0);
        players.add(player2);

        assertThatThrownBy(() -> matchDomainService.calculateTotalPiece(match, players))
                .isInstanceOf(GameBusinessException.class);
    }

    @DisplayName("異常系：合計値が20を超えている場合例外が発生すること")
    @Test
    void calculateTotalPiece_合計値が20を超えている場合例外が発生すること() {
        Matches match = Matches.create();
        List<Players> players = new ArrayList<>();
        Players player1 = Players.create();
        player1.selectPiece(10);
        players.add(player1);
        Players player2 = Players.create();
        player2.selectPiece(11);
        players.add(player2);

        assertThatThrownBy(() -> matchDomainService.calculateTotalPiece(match, players))
                .isInstanceOf(GameBusinessException.class);
    }

    @DisplayName("異常系：FirstSelectPieceがnullの場合例外が発生すること")
    @Test
    void calculateTotalPiece_FirstSelectPieceがnullの場合例外が発生すること() {
        Matches match = Matches.create();
        List<Players> players = new ArrayList<>();
        Players player1 = Players.create();
        player1.selectPiece(null);
        players.add(player1);
        Players player2 = Players.create();
        player2.selectPiece(null);
        players.add(player2);

        assertThatThrownBy(() -> matchDomainService.calculateTotalPiece(match, players))
                .isInstanceOf(GameBusinessException.class);
    }

}
