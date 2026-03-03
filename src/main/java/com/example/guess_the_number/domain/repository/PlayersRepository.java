package com.example.guess_the_number.domain.repository;

import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayersRepository extends JpaRepository<Players, Integer> {

    Optional<Players> findByMatch_MatchIdAndPlayerId(Integer matchId, Integer playerId);

    List<Players> findByMatch_MatchId(Integer matchMatchId);
}
