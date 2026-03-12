package com.example.guess_the_number;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MatchStatus {
    PREPARING("準備中"), // 準備中
    IN_PROGRESS("進行中"), // 進行中
    NUMBER_DECLARATION("宣言中"),
    FINISHED("終了"); // 終了

    private final String displayName;
}
