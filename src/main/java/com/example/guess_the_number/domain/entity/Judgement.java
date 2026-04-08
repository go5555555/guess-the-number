package com.example.guess_the_number.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Judgement {

    SAFE("セーフ"),
    OUT1("アウト(自身の初期選択数+1~+10の範囲外の数を宣言)"),
    OUT2("アウト(既に宣言済みの数を宣言)"),
    OUT3_1("アウト(相手の12以上の最大宣言数から推測できる相手の初期数+自身の初期数の範囲外を宣言)"),
    OUT3_2("アウト(相手のi0以下の最小宣言数から推測できる相手の初期数+自身の初期数の範囲外を宣言)"),
    CORRECT("正解");

    private final String displayName;

    public boolean isOutOrCorrect() {
        return this == OUT1 || this == OUT2 || this == OUT3_1 || this == OUT3_2|| this == CORRECT;
    }

    public boolean isOut() {
        return this == OUT1 || this == OUT2 || this == OUT3_1 || this == OUT3_2;
    }

    public boolean isOut1() {
        return this == OUT1;
    }

    public boolean isOut2() {
        return this == OUT2;
    }

    public boolean isOut3_1() {
        return this == OUT3_1;
    }

    public boolean isOut3_2() {
        return this == OUT3_2;
    }

    public boolean isCorrect() {
        return this == CORRECT;
    }

}

