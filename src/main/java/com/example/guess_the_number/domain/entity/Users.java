package com.example.guess_the_number.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer userId;

    private String userName;


    public static Users createUser(String userName) {
        Users user = new Users();
        user.userName = userName;
        return user;
    }

    public void changeName(String newName){
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("名前は空にできません");
        }
        this.userName = newName;
    }

}
