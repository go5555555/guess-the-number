package com.example.guess_the_number.domain.repository;

import com.example.guess_the_number.domain.entity.ActionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActionHistoryRepository extends JpaRepository<ActionHistory, Integer> {
    List<ActionHistory> findByMatch_MatchId(Integer matchMatchId);
}