package com.example.guess_the_number.application;

import com.example.guess_the_number.MatchStatus;
import com.example.guess_the_number.domain.entity.FirstOrSecond;
import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.entity.Users;
import com.example.guess_the_number.domain.factory.PlayerFactory;
import com.example.guess_the_number.domain.repository.MatchesRepository;
import com.example.guess_the_number.domain.repository.PlayersRepository;
import com.example.guess_the_number.domain.repository.UsersRepository;
import com.example.guess_the_number.domain.service.MatchDomainService;
import com.example.guess_the_number.mapper.MatchMapper;
import com.example.guess_the_number.presentation.dto.FirstSelectPieceRequest;
import com.example.guess_the_number.presentation.dto.FirstSelectPieceResponse;
import com.example.guess_the_number.presentation.dto.MatchStartRequest;
import com.example.guess_the_number.presentation.dto.MatchStartResponse;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchApplicationServiceTest {

    @InjectMocks
    private MatchApplicationService matchApplicationService;

    @Mock
    private UsersRepository usersRepository;
    @Mock
    private MatchesRepository matchesRepository;
    @Mock
    private PlayersRepository playersRepository;
    @Mock
    private PlayerFactory playerFactory;
    @Mock
    private MatchMapper matchMapper;
    @Spy // Mockではなく、本物のメソッドを動かす設定
    private MatchDomainService matchDomainService = new MatchDomainService();

    @DisplayName("正常系：一人目の参加時、新しい試合が作成されること")
    @Test
    void joinMatch_一人目参加() {

        MatchStartRequest request = new MatchStartRequest(101);
        Users user = Users.create("1人目");

        when(usersRepository.findById(101)).thenReturn(Optional.of(user));

        when(matchesRepository.findFirstByStatusOrderByMatchStartedAtAsc(MatchStatus.PREPARING))
                .thenReturn(Optional.empty());

        List<Players> players = List.of(Players.create());
        when(playerFactory.joinPlayer(any(), any())).thenReturn(players);
        MatchStartResponse mockResponse = new MatchStartResponse(MatchStatus.PREPARING, players);
        when(matchMapper.toMatchStartResponse(any(), any())).thenReturn(mockResponse);

        MatchStartResponse response = matchApplicationService.joinMatch(request);

        verify(matchesRepository, atLeastOnce()).save(any(Matches.class));
        assertEquals(MatchStatus.PREPARING, response.status());


    }

    @DisplayName("正常系：二人目の参加時、新しい試合が作成されること")
    @Test
    void joinMatch_二人目参加() {

        MatchStartRequest request = new MatchStartRequest(201);
        Users user = Users.create("2人目");
        when(usersRepository.findById(201)).thenReturn(Optional.of(user));

        Matches match = Matches.create();
        when(matchesRepository.findFirstByStatusOrderByMatchStartedAtAsc(MatchStatus.PREPARING))
                .thenReturn(Optional.of(match));

        Players p1 = Players.create();
        Players p2 = Players.create();
        ReflectionTestUtils.setField(p1, "uniquePlayerId", 101);
        ReflectionTestUtils.setField(p2, "uniquePlayerId", 201);
        p1.setFirstOrSecond(FirstOrSecond.FIRST);
        p2.setFirstOrSecond(FirstOrSecond.SECOND);
        List<Players> players = List.of(p1, p2);
        when(playerFactory.joinPlayer(any(), any())).thenReturn(players);
        MatchStartResponse mockResponse = new MatchStartResponse(MatchStatus.SELECTING, players);
        when(matchMapper.toMatchStartResponse(any(), any())).thenReturn(mockResponse);

        MatchStartResponse response = matchApplicationService.joinMatch(request);

        verify(matchesRepository, atLeastOnce()).save(any(Matches.class));
        assertEquals(MatchStatus.SELECTING, response.status());

    }

    @DisplayName("異常系：ユーザーが存在しない")
    @Test
    void joinMatch_ユーザーが存在しない() {

        MatchStartRequest request = new MatchStartRequest(101);
        when(usersRepository.findById(101)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchApplicationService.joinMatch(request))
                .isInstanceOf(EntityNotFoundException.class);

    }

    @DisplayName("異常系：待機中の試合が取得直後に削除されていた場合")
    @Test
    void joinMatch_待機中の試合が取得直後に削除されていた場合() {

        Matches match = Matches.create();
        MatchStartRequest request = new MatchStartRequest(101);
        Users user = Users.create("1人目");
        when(usersRepository.findById(101)).thenReturn(Optional.of(user));
        when(matchesRepository.findFirstByStatusOrderByMatchStartedAtAsc(MatchStatus.PREPARING)).thenReturn(Optional.of(match));
        ReflectionTestUtils.setField(match, "status", MatchStatus.SELECTING);
        when(matchesRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchApplicationService.joinMatch(request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("試合が存在しません");

    }


    @DisplayName("正常系：初期数選択1周目")
    @Test
    void firstSelectPiece_初期数選択1周目() {
        FirstSelectPieceRequest request = new FirstSelectPieceRequest(1, 1, 5);

        Matches match = Matches.create();
        Players player = Players.create();

        when(matchesRepository.findById(any())).thenReturn(Optional.of(match));
        when(playersRepository.findByMatchMatchIdAndUniquePlayerId(any(), any())).thenReturn(Optional.of(player));
        when(matchesRepository.getReadyPlayerCount(any())).thenReturn(1);
        FirstSelectPieceResponse response = new FirstSelectPieceResponse(1, null, "一人目", MatchStatus.SELECTING);
        when(matchMapper.toFirstSelectPieceResponse(any(), any())).thenReturn(response);

        FirstSelectPieceResponse result = matchApplicationService.firstSelectPiece(request);

        assertEquals(1, result.matchId(), "試合IDが変わっていないこと");
        assertEquals("一人目", result.playerName(), "名前が変わっていないこと");
        assertEquals(MatchStatus.SELECTING, result.status(), "ステータスが変わっていないこと");


    }

    @DisplayName("正常系：初期数選択2周目")
    @Test
    void firstSelectPiece_初期数選択2周目() {
        FirstSelectPieceRequest request = new FirstSelectPieceRequest(1, 2, 6);

        Matches match = Matches.create();
        Players player1 = Players.create();
        Players player2 = Players.create();

        when(matchesRepository.findById(any())).thenReturn(Optional.of(match));
        when(playersRepository.findByMatchMatchIdAndUniquePlayerId(any(), any())).thenReturn(Optional.of(player2));
        when(matchesRepository.getReadyPlayerCount(any())).thenReturn(2);

        List<Players> players = new ArrayList<>();
        ReflectionTestUtils.setField(player1, "firstSelectPiece", 5);
        players.add(player1);
        players.add(player2);
        when(playersRepository.findByMatchMatchId(any())).thenReturn(players);

        FirstSelectPieceResponse response = new FirstSelectPieceResponse(1, null, "二人目", MatchStatus.NUMBER_DECLARATION);
        when(matchMapper.toFirstSelectPieceResponse(any(), any())).thenReturn(response);

        FirstSelectPieceResponse result = matchApplicationService.firstSelectPiece(request);

        assertEquals(11, match.getTotalPiece(), "合計数が合ってる");
        assertEquals(MatchStatus.NUMBER_DECLARATION, result.status(), "ステータスが変わっていること");

    }

    @DisplayName("異常系：試合が存在しない")
    @Test
    void firstSelectPiece_試合が存在しない() {

        FirstSelectPieceRequest request = new FirstSelectPieceRequest(1,1,1);
        when(matchesRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchApplicationService.firstSelectPiece(request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("試合が見つかりません");

    }

    @DisplayName("異常系：プレイヤーが存在しない")
    @Test
    void firstSelectPiece_プレイヤーが存在しない() {
        Matches match = Matches.create();
        when(matchesRepository.findById(any())).thenReturn(Optional.of(match));
        FirstSelectPieceRequest request = new FirstSelectPieceRequest(1,1,1);
        when(playersRepository.findByMatchMatchIdAndUniquePlayerId(any(),any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchApplicationService.firstSelectPiece(request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("プレイヤーが見つかりません");

    }


}
