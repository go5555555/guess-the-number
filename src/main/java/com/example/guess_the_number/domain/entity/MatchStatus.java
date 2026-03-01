package com.example.guess_the_number.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MatchStatus {
    PREPARING("準備中"),
    IN_PROGRESS("進行中"),
    FINISHED("終了");

    private final String displayName;
}
