package com.example.guess_the_number.domain.service;

import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.repository.MatchesRepository;
import com.example.guess_the_number.domain.repository.PlayersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchDomainService {

    public void calculateTotal(Matches matches, List<Players>players) {

        Integer totalPiece = 0;

        for (Players p : players) {
            if (p.getFirstSelectPiece() != null) {
                totalPiece += p.getFirstSelectPiece();
            }
        }
        matches.setTotalPiece(totalPiece);
    }


}
