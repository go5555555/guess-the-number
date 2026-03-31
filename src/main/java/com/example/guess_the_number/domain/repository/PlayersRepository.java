package com.example.guess_the_number.domain.repository;

import com.example.guess_the_number.domain.entity.Players;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayersRepository extends JpaRepository<Players, Integer> {

    Optional<Players> findByMatchMatchIdAndUniquePlayerId(Integer matchId, Integer uniquePlayerId);

    List<Players> findByMatchMatchId(Integer matchMatchId);

    Players findByUniquePlayer(Integer uniquePlayerId);

    @Query("SELECT p FROM Players p WHERE p.match.matchId = :matchId AND p.uniquePlayerId <> :uniquePlayerId ")
    Players findEnemyPlayer(@Param("matchId") Integer matchId, @Param("uniquePlayerId") Integer uniquePlayerId);
}
