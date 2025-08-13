package com.softwyx.scrabla.core.moves;

import com.google.gson.annotations.Expose;

public abstract class Move{
    @Expose
    protected String   playerId;
    @Expose
    protected MoveType type;

    public Move(String playerId, MoveType type){
        this.playerId = playerId;
        this.type     = type;
    }

    public String getPlayerId(){
        return playerId;
    }

    public MoveType getType(){
        return type;
    }
}
