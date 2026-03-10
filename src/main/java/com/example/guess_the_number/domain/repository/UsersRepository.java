package com.example.guess_the_number.domain.repository;

import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsersRepository extends JpaRepository<Users, Integer> {

}
