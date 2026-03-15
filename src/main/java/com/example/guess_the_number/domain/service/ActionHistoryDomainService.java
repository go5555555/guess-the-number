package com.example.guess_the_number.domain.service;

import com.example.guess_the_number.domain.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ActionHistoryDomainService {

    public void validatePlayerTurn(Matches match, Players player) {
        //enumなので==でOK
        boolean isMyTurn = (player.getFirstOrSecond() == FirstOrSecond.FIRST)
                ? (match.getTurnCount() % 2 != 0)
                : (match.getTurnCount() % 2 == 0);

        if (!isMyTurn) {
            throw new IllegalStateException("お前のターンじゃないよ");
        }

    }

    public ActionHistory processDeclaration(Matches match, Players player, Integer declarationPiece, List<ActionHistory> oldActionHistory) {
        Integer totalPiece = Objects.requireNonNull(match.getTotalPiece(), "合計数の登録がありません");
        Integer firstSelectPiece = Objects.requireNonNull(player.getFirstSelectPiece(), player.getPlayerName() + "に初期登録数がありません");

        if (isCorrectDeclaration(totalPiece, declarationPiece)) {
            Judgement judgement = Judgement.CORRECT;
            return ActionHistory.create(match, player, declarationPiece, judgement);
        }
        if (isOutDeclaration(totalPiece, firstSelectPiece, declarationPiece, oldActionHistory)) {
            Judgement judgement = Judgement.OUT;
            return ActionHistory.create(match, player, declarationPiece, judgement);
        }
        //上二つ以外はセーフ
        Judgement judgement = Judgement.SAFE;
        return ActionHistory.create(match, player, declarationPiece, judgement);
    }

    //今後ロジック追加する可能性を考えるとこれだけでもメソッドを分けた方が良いので分離した
    private boolean isCorrectDeclaration(Integer totalPiece, Integer declarationPiece) {
        return totalPiece.equals(declarationPiece);
    }


    //TODO 【作成途中】ロジックの切り分けをこれから考える
    private boolean isOutDeclaration(Integer totalPiece, Integer firstSelectPiece, Integer declarationPiece, List<ActionHistory> oldActionHistory) {
        List<Integer> declarationPieceLog = oldActionHistory.stream()
                .map(ActionHistory::getDeclarationPiece)
                .filter(Objects::nonNull)
                .toList();

        //大前提自分の初期数を宣言したら即負け
        if (firstSelectPiece.equals(declarationPiece)) {
            return true;
        }
        //空なら初回
        if (!declarationPieceLog.isEmpty()) {
            return true;
        }
        return false;
    }


}