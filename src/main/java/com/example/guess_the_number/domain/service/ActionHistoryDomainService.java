package com.example.guess_the_number.domain.service;

import com.example.guess_the_number.domain.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActionHistoryDomainService {

    public void validatePlayerTurn(Matches match, Players player) {
        boolean isMyTurn = (player.getFirstOrSecond() == FirstOrSecond.FIRST)
                ? (match.getTurnCount() % 2 != 0)
                : (match.getTurnCount() % 2 == 0);

        if (!isMyTurn) {
            throw new IllegalStateException("お前のターンじゃないよ");
        }

    }

    public ActionHistory processDeclaration(Matches match, Players player, Integer declarationPiece) {
        Judgement judgement = Judgement.SAFE;

        return ActionHistory.create(match, player, declarationPiece, judgement);
    }

}
