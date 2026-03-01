package com.example.guess_the_number.application;

import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.repository.MatchesRepository;
import com.example.guess_the_number.domain.repository.PlayersRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MatchApplicationService {
    private final MatchesRepository matchesRepository;
    private final PlayersRepository playersRepository;

    @Transactional
    public void joinMatch() {

        Matches newMatch = Matches.createStartMatch();
        matchesRepository.save(newMatch);
    }


    @Transactional
    public void joinPlayerToMatch(Matches match, Integer number) {

        Players newPlayer = Players.createForMatch(match, number);
        playersRepository.save(newPlayer);
    }
}
