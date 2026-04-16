package com.example.guess_the_number.domain.service;

import com.example.guess_the_number.domain.entity.FirstOrSecond;
import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class ActionHistoryDomainServiceTest {
    private final ActionHistoryDomainService actionHistoryDomainService = new ActionHistoryDomainService();

    @DisplayName("先攻の0ターン目はバリデーションを通過すること")

    @ParameterizedTest
    @CsvSource({
            "FIRST, 0, true",  // 先攻、0ターン目、成功
            "SECOND, 1, true", // 後攻、1ターン目、成功
            "FIRST,  1, false", // 先攻、1ターン目、失敗
            "SECOND, 0, false",  // 後攻、0ターン目、失敗
            "FIRST, 999, false",//先攻、999ターン目、失敗
            "SECOND, 999, true"//後攻、999ターン目、失敗
    })
    void validatePlayerTurn_Success_FirstPlayer(FirstOrSecond type, Integer turn, boolean shouldSuccess) {
        Matches match = Matches.create();
        Players player = Players.create();
        player.setFirstOrSecond(type);
        match.setTurnCount(turn);

        if (shouldSuccess) {
            // 成功を期待する場合
            assertDoesNotThrow(() -> actionHistoryDomainService.validatePlayerTurn(match, player));
        } else {
            // 失敗を期待する場合
            assertThatThrownBy(() -> actionHistoryDomainService.validatePlayerTurn(match, player))
                    .isInstanceOf(IllegalStateException.class);
        }
    }

}
