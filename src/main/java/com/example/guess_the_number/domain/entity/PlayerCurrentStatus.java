package com.example.guess_the_number.domain.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class PlayerCurrentStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)//自動採番
    private Integer playersCurrentStatusId;

    private Integer matchId;

    private String playerId;

    private char playerSide;

    private String status; //enum　使う予定

    private Integer numberPiece;

    private char priorityFlag;

    private char turnFlag;

    private Integer numberOfInputsPass;

    private Integer actionId;

    private LocalDateTime start_round_at;

    private LocalDateTime last_round_at;

    private LocalDateTime start_game_at;

}
