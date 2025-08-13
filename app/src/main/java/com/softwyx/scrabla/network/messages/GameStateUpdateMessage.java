package com.softwyx.scrabla.network.messages;

import com.google.gson.annotations.Expose;
import com.softwyx.scrabla.core.game.GameState;

public class GameStateUpdateMessage extends BaseNetworkMessage{
    @Expose
    private final GameState gameState;

    public GameStateUpdateMessage(String fromPlayerId, GameState gameState){
        super(MessageType.GAME_STATE_UPDATE, fromPlayerId);
        this.gameState = gameState;
    }

    public GameState getGameState(){
        return gameState;
    }
}
