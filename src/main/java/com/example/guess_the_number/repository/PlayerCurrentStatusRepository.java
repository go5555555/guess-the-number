package com.example.guess_the_number.repository;

import com.example.guess_the_number.domain.entity.PlayerCurrentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlayerCurrentStatusRepository extends JpaRepository<PlayerCurrentStatus, Integer> {
}
