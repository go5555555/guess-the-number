package com.example.guess_the_number.domain.repository;

import com.example.guess_the_number.domain.entity.Matches;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MatchesRepository extends JpaRepository<Matches, Integer> {
}
