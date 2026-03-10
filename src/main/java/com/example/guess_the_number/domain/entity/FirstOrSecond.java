package com.example.guess_the_number.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FirstOrSecond {
    FIRST("先攻"),
    SECOND("後攻");

    private final String displayName;

    public boolean isFirst() {
        return this == FIRST;
    }
}
