package com.example.guess_the_number.domain.service;

import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.exception.GameBusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MatchDomainServiceTest {

    private final MatchDomainService matchDomainService = new MatchDomainService();

    @DisplayName("正常系：参加プレイヤーが二人の場合")
    @Test
    void validationNumberOfPlayer_参加プレイヤーが二人の場合() {
        List<Players> players = new ArrayList<>();
        Players player1 = Players.create();
        players.add(player1);
        Players player2 = Players.create();
        players.add(player2);
        matchDomainService.validationNumberOfPlayer(players);

        assertEquals(players.size(),2, "firstSelectPieceの合計数と一致していること");
    }

    @DisplayName("異常系：参加プレイヤーがnullの場合例外が発生すること")
    @Test
    void validationNumberOfPlayer_参加プレイヤーがnullの場合例外が発生すること() {
        List<Players> players = null;

        assertThatThrownBy(() -> matchDomainService.validationNumberOfPlayer(players))
                .isInstanceOf(GameBusinessException.class);
    }

    @DisplayName("異常系：参加プレイヤーが空の場合例外が発生すること")
    @Test
    void validationNumberOfPlayer_参加プレイヤーが空の場合例外が発生すること() {
        List<Players> players = new ArrayList<>();

        assertThatThrownBy(() -> matchDomainService.validationNumberOfPlayer(players))
                .isInstanceOf(GameBusinessException.class);
    }

    @DisplayName("異常系：プレイヤー数が不正な場合、一律で例外が発生すること")
    @ParameterizedTest
    @CsvSource({
            "0", // 0人のケース（実際は空リストなどで検証）
            "1", // 1人のケース
            "3", // 3人のケース
            "1000"//1000人ケース
    })
    void validationNumberOfPlayer_不正な人数(int size) {
        List<Players> players = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            players.add(Players.create());
        }

        assertThatThrownBy(() -> matchDomainService.validationNumberOfPlayer(players))
                .isInstanceOf(GameBusinessException.class);
    }


    @DisplayName("正常系：参加プレイヤーが二人であること")
    @Test
    void calculateTotalPiece_参加プレイヤーが二人であること() {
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
