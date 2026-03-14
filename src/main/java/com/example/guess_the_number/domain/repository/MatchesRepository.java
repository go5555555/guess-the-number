package com.example.guess_the_number.domain.repository;

import com.example.guess_the_number.domain.entity.Matches;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MatchesRepository extends JpaRepository<Matches, Integer> {


    @Modifying //JPAで書き換えるSQLをオリジナルで書く場合はこれを付けないと動かない
    @Query("UPDATE Matches m SET m.readyPlayerCount = m.readyPlayerCount + 1 WHERE m.matchId = :matchId")
    void incrementReadyPlayerCount(@Param("matchId") Integer matchId);

    @Query("SELECT m.readyPlayerCount FROM Matches m WHERE m.matchId = :matchId")
    Integer getReadyPlayerCount(@Param("matchId") Integer matchId);

    @Modifying //JPAで書き換えるSQLをオリジナルで書く場合はこれを付けないと動かない
    @Query("UPDATE Matches m SET m.turnCount = m.turnCount + 1 WHERE m.matchId = :matchId")
    void incrementTurnCount(@Param("matchId") Integer matchId);
}
