package com.softwyx.scrabla.core.validation;

import com.softwyx.scrabla.core.game.GameState;
import com.softwyx.scrabla.core.game.TilePlacement;
import com.softwyx.scrabla.core.moves.Move;

public interface MoveValidator{
    ValidationResult validateMove(Move move, GameState gameState);

    ValidationResult validateTemporaryPlacement(TilePlacement placement, GameState gameState);
}
