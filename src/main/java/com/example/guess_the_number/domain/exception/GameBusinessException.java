package com.example.guess_the_number.domain.exception;

public class GameBusinessException extends RuntimeException {
    public GameBusinessException(String message) {
        super(message);
    }
}

