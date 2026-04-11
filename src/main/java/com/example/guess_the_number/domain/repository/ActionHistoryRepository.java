package com.example.guess_the_number.domain.repository;

import com.example.guess_the_number.domain.entity.ActionHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ActionHistoryRepository extends JpaRepository<ActionHistory, Integer> {
    List<ActionHistory> findByMatch_MatchId(Integer matchMatchId);

    @Query("SELECT a.declarationPiece FROM ActionHistory a WHERE a.match.matchId = :matchId AND a.player.uniquePlayerId <> :uniquePlayerId ")
    List<Integer> findEnemyDeclarationPiece(@Param("matchId") Integer matchId, @Param("playerId") Integer playerId);

    @Query("SELECT a.declarationPiece FROM ActionHistory a WHERE a.match.matchId = :matchId AND a.player.uniquePlayerId = :uniquePlayerId ")
    List<Integer> findMyDeclarationPiece(@Param("matchId") Integer matchId, @Param("playerId") Integer playerId);


    @Query("SELECT a.declarationPiece FROM ActionHistory a WHERE a.match.matchId = :matchId ORDER BY a.actionId DESC")
    Optional<Integer> findLastDeclarationPiece(@Param("matchId") Integer matchId, Pageable pageable);
}