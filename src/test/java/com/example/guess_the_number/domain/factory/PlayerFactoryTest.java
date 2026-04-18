package com.example.guess_the_number.domain.factory;

import com.example.guess_the_number.domain.entity.Matches;
import com.example.guess_the_number.domain.entity.Players;
import com.example.guess_the_number.domain.entity.Users;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PlayerFactoryTest {
    private final PlayerFactory factory = new PlayerFactory();

    @DisplayName("正常系：二人目がセットされた際に先攻後攻フラグがセットされること")
    @Test
    void joinPlayer_二人目がセットされた際に先攻後攻フラグがセットされること() {
        Matches match = Matches.create();
        Users user1 = Users.create("1人目");
        ReflectionTestUtils.setField(user1, "userId", 101);
        List<Players> result1 = factory.joinPlayer(user1, match);
        assertEquals(1, result1.size(), "参加人数が1人になっていること");

        Users user2 = Users.create("2人目");
        ReflectionTestUtils.setField(user2, "userId", 201);
        List<Players> result2 = factory.joinPlayer(user2, match);

        assertEquals(2, result2.size(), "参加人数が2人になっていること");
        assertNotNull(result2.get(0).getFirstOrSecond(), "1人目に先攻後攻がセットされていること");
        assertNotNull(result2.get(1).getFirstOrSecond(), "2人目に先攻後攻がセットされていること");
    }

}