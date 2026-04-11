package com.example.guess_the_number.domain.valueobject;

import com.example.guess_the_number.domain.entity.Matches;

//requestUserはリクエスト↓プレイヤーのが勝ったならtrue,敗北ならfalse
public record GameEndReason(
        Matches match,
        boolean requestUserIsWin,
        Integer firstSelectPiece,
        Integer lastDeclarationPiece,
        Integer boundaryDeclarationPiece
) {

}
