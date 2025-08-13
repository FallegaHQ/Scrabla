package com.softwyx.scrabla.ui.interfaces;

import com.softwyx.scrabla.core.game.GameResult;
import com.softwyx.scrabla.core.game.GameState;
import com.softwyx.scrabla.core.game.Player;
import com.softwyx.scrabla.core.game.Position;
import com.softwyx.scrabla.core.game.Tile;
import com.softwyx.scrabla.core.validation.ValidationResult;

import java.util.List;

public interface GameUICallback{
    void onGameStateChanged(GameState gameState);

    void onPlayerTurnChanged(String playerId);

    void onMoveValidated(ValidationResult result);

    void onPlayerScoreUpdated(String playerId, int newScore);

    void onTileDrawn(String playerId, List<Tile> tiles);

    void onGameEnded(GameResult result);

    void onPlayerConnected(Player player);

    void onPlayerDisconnected(String playerId);

    void onBlankTileRequested(Position position, BlankTileCallback callback);

    void showError(String error);

    void showMessage(String message);
}
