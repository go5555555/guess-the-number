package com.example.guess_the_number.domain.service;

import com.example.guess_the_number.domain.entity.*;
import com.example.guess_the_number.domain.valueobject.GameEndReason;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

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
            match.setJudgement(Judgement.OUT1);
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
            match.setJudgement(Judgement.OUT2);
            return true;
        }
        //相手が宣言した数字から推測して矛盾した数字を言ったらアウト
        if (isContradictoryDeclarationPiece(match, firstSelectPiece, declarationPiece, enemyDeclarationPiece)) {
            return true;
        }
        //全部抜けてきたらセーフなのでfalseを返す
        return false;

    }

    private boolean isAlreadyDeclarationPiece(Integer declarationPiece, List<Integer> declarationPieceLog) {
        return declarationPieceLog.contains(declarationPiece);
    }

    private boolean isContradictoryDeclarationPiece(Matches match, Integer firstSelectPiece, Integer declarationPiece, List<Integer> enemyDeclarationPiece) {

        boolean isOverMax = minDeclarationPiece(enemyDeclarationPiece)
                .map(min -> min + firstSelectPiece <= declarationPiece)//trueだったらOUT
                .orElse(false);

        if (isOverMax) {
            match.setJudgement(Judgement.OUT3_1);
            return true;
        }

        boolean isUnderMin = maxDeclarationPiece(enemyDeclarationPiece)
                .map(max -> max - MAX_ADJUSTMENT + firstSelectPiece > declarationPiece)
                .orElse(false);

        if (isUnderMin) {
            match.setJudgement(Judgement.OUT3_2);
            return true;
        }

        return false;

    }

    //uniquePlayerIdは誰がリクエストを送ってきたのか識別するために使用
    public GameEndReason finishReasonFetch(Matches match, Players player, Integer lastDeclarationPiece, List<Integer> myDeclarationPiece, List<Integer> enemyDeclarationPiece) {
        Integer myFirstSelectPiece = player.getFirstSelectPiece();
        Integer enemyFirstSelectPiece = match.getTotalPiece() - player.getFirstSelectPiece();
        boolean isWinner = match.getWinnerPlayerId().equals(player.getUniquePlayerId());


        //CORRECTの場合
        if (match.getJudgement().isCorrect()) {
            return new GameEndReason(match, isWinner, 0, 0, 0);
        }

        //OUT1の場合
        if (match.getJudgement().isOut1()) {
            Integer relevantPiece = isWinner ? enemyFirstSelectPiece : myFirstSelectPiece;
            return new GameEndReason(match, isWinner, relevantPiece, lastDeclarationPiece, 0);
        }

        //OUT2の場合
        if (match.getJudgement().isOut2()) {
            return new GameEndReason(match, isWinner, 0, lastDeclarationPiece, 0);
        }

        Integer firstSelectPiece = isWinner ? enemyFirstSelectPiece : myFirstSelectPiece;
        List<Integer> declarationPiece = isWinner ? myDeclarationPiece : enemyDeclarationPiece;

        //OUT3_1の場合
        if (match.getJudgement().isOut3_1()) {
            Integer minDeclarationPiece = minDeclarationPiece(declarationPiece).orElseThrow();
            return new GameEndReason(match, isWinner, firstSelectPiece, lastDeclarationPiece, minDeclarationPiece);
        }
        //OUT3_2の場合
        if (match.getJudgement().isOut3_2()) {
            Integer maxDeclarationPiece = maxDeclarationPiece(declarationPiece).orElseThrow();
            return new GameEndReason(match, isWinner, firstSelectPiece, lastDeclarationPiece, maxDeclarationPiece);
        }
        throw new IllegalStateException("未定義の判定ステータスです: " + match.getJudgement());
    }

    private Optional<Integer> minDeclarationPiece(List<Integer> enemyDeclarationPiece) {
        return enemyDeclarationPiece.stream()
                .filter(n -> n <= ENEMY_LOWER_BOUNDARY) // 10以下の数字だけに絞り込む
                .min(Integer::compare);//一番小さい数字
    }

    private Optional<Integer> maxDeclarationPiece(List<Integer> enemyDeclarationPiece) {
        return enemyDeclarationPiece.stream()
                .filter(n -> n >= ENEMY_UPPER_BOUNDARY)  // 12以上の数字だけに絞り込む
                .max(Integer::compare);//一番大きい数字
    }

}