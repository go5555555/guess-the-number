package com.example.guess_the_number.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Judgement {

    SAFE("セーフ"),
    OUT("アウト"),
    CORRECT("正解");

    private final String displayName;

    public boolean isOutOrCorrect() {
        return this == OUT || this == CORRECT ;
    }

    public boolean isOut() {
        return this == OUT;
    }
}

