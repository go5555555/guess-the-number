package com.example.guess_the_number.domain.service;

import com.example.guess_the_number.domain.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ActionHistoryDomainService {
    private static final int MIN_ADJUSTMENT = 1;
    private static final int MAX_ADJUSTMENT = 10;
    private static final int ENEMY_LOWER_BOUNDARY = 10;
    private static final int ENEMY_UPPER_BOUNDARY = 12;


    public void validatePlayerTurn(Matches match, Players player) {
        //enumなので==でOK
        boolean isMyTurn = (player.getFirstOrSecond() == FirstOrSecond.FIRST)
                ? (match.getTurnCount() % 2 == 0)
                : (match.getTurnCount() % 2 != 0);

        if (!isMyTurn) {
            throw new IllegalStateException("お前のターンじゃないよ");
        }

    }

    public ActionHistory processDeclaration(Matches match, Players player, Integer declarationPiece, List<ActionHistory> oldActionHistory, List<Integer> enemyDeclarationPiece) {
        Integer totalPiece = Objects.requireNonNull(match.getTotalPiece(), "合計数の登録がありません");
        Integer firstSelectPiece = Objects.requireNonNull(player.getFirstSelectPiece(), player.getPlayerName() + "に初期登録数がありません");

        if (isCorrectDeclaration(totalPiece, declarationPiece)) {
            match.setJudgement(Judgement.CORRECT);
            return ActionHistory.create(match, player, declarationPiece);
        }
        if (isOutDeclaration(match, firstSelectPiece, declarationPiece, oldActionHistory, enemyDeclarationPiece)) {
            match.setJudgement(Judgement.OUT);
            return ActionHistory.create(match, player, declarationPiece);
        }
        //上二つ以外はセーフ
        match.setJudgement(Judgement.SAFE);
        return ActionHistory.create(match, player, declarationPiece);
    }

    //今後ロジック追加する可能性を考えるとこれだけでもメソッドを分けた方が良いので分離した
    private boolean isCorrectDeclaration(Integer totalPiece, Integer declarationPiece) {
        return totalPiece.equals(declarationPiece);
    }


    private boolean isOutDeclaration(Matches match, Integer firstSelectPiece, Integer declarationPiece, List<ActionHistory> oldActionHistory, List<Integer> enemyDeclarationPiece) {
        //初回で宣言できる最小値と最大値
        int min = firstSelectPiece + MIN_ADJUSTMENT;
        int max = firstSelectPiece + MAX_ADJUSTMENT;
        //最小値未満または、最大値より大きい数字を宣言したらアウト
        if (declarationPiece < min || declarationPiece > max) {
            match.setOutReasonId(1);
            return true;
        }

        //既に宣言された数全て
        List<Integer> declarationPieceLog = oldActionHistory.stream()
                .map(ActionHistory::getDeclarationPiece)
                .filter(Objects::nonNull)
                .toList();

        //初回ターンでここまで来てるならセーフになるのでfalseを返す
        if (declarationPieceLog.isEmpty()) {
            return false;
        }
        //宣言済みの数字を言ったらアウト
        if (isAlreadyDeclarationPiece(declarationPiece, declarationPieceLog)) {
            match.setOutReasonId(2);
            return true;
        }
        //相手が宣言した数字から推測して矛盾した数字を言ったらアウト
        //TODO 3はもう少し種類分けられそう
        if (isContradictoryDeclarationPiece(firstSelectPiece, declarationPiece, enemyDeclarationPiece)) {
            match.setOutReasonId(3);
            return true;
        }
        //全部抜けてきたらセーフなのでfalseを返す
        return false;

    }

    private boolean isAlreadyDeclarationPiece(Integer declarationPiece, List<Integer> declarationPieceLog) {
        return declarationPieceLog.contains(declarationPiece);
    }

    private boolean isContradictoryDeclarationPiece(Integer firstSelectPiece, Integer declarationPiece, List<Integer> enemyDeclarationPiece) {

        boolean isOverMax = enemyDeclarationPiece.stream()
                .filter(n -> n <= ENEMY_LOWER_BOUNDARY) // 10以下の数字だけに絞り込む
                .min(Integer::compare)
                .map(min -> min + firstSelectPiece <= declarationPiece)//trueだったらOUT
                .orElse(false);

        if (isOverMax) {
            return true;
        }

        boolean isUnderMin = enemyDeclarationPiece.stream()
                .filter(n -> n >= ENEMY_UPPER_BOUNDARY)         // 12以上の数字だけに絞り込む
                .max(Integer::compare)
                .map(max -> max - MAX_ADJUSTMENT + firstSelectPiece > declarationPiece)
                .orElse(false);


        if (isUnderMin) {
            return true;
        }
        return false;

    }

    public void finishReasonFetch(Matches match, ActionHistory actionHistory) {

    }

}