package com.example.guess_the_number.domain.entity;

import jakarta.persistence.*;

@Entity
public class Players {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer player_id;

    @ManyToOne
    @JoinColumn(name = "match_id")
    private Matches match;

    private Integer first_select_number;
}
