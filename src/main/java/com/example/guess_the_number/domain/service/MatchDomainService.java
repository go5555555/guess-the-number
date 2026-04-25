package com.example.guess_the_number.domain.service;

import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.exception.GameBusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchDomainService {

    public void calculateTotalPiece(Matches matches, List<Players> players) {
        Integer totalPiece = 0;

        for (Players p : players) {
            if (p.getFirstSelectPiece() != null) {
                totalPiece += p.getFirstSelectPiece();
            }
        }

        if (totalPiece == 0 || totalPiece == players.get(0).getFirstSelectPiece() || totalPiece == players.get(1).getFirstSelectPiece()) {
            throw new GameBusinessException("初期数が上手くセットされていません");
        }

        if (totalPiece > 20) {
            throw new GameBusinessException("あり得ない初期数が選択されています");
        }

        matches.setTotalPiece(totalPiece);
    }

    public void checkNumberOfPlayer(List<Players> players) {
        // 1. null 対策を先にする
        if (players == null || players.isEmpty()) {
            throw new IllegalArgumentException("プレイヤーが見つかりません");
        }

        if (players.size() == 1) {
            // null が混じっていても、最初の要素を取得して安全に例外に含める
            Players player = players.get(0);
            String name = (player != null) ? player.getPlayerName() : "不明なプレイヤー";
            throw new IllegalArgumentException(name + " 以外のプレイヤーが見つかりません");
        }

        if (players.size() > 2) {
            throw new IllegalArgumentException("プレイヤーが多すぎます");
        }
    }
}
