package com.softwyx.scrabla.core.game;

import com.google.gson.annotations.Expose;

import java.time.LocalDateTime;

public class PlayerGameData{
    @Expose
    private final String  playerId;
    @Expose
    private       boolean hasReconnected;
    @Expose
    private LocalDateTime lastActivity;
    @Expose
    private int           moveCount;

    public PlayerGameData(String playerId){
        this.playerId       = playerId;
        this.hasReconnected = false;
        this.lastActivity   = LocalDateTime.now();
        this.moveCount      = 0;
    }

    public void updateActivity(){
        lastActivity = LocalDateTime.now();
        moveCount++;
    }

    // Getters and setters
    public String getPlayerId(){
        return playerId;
    }

    public boolean hasReconnected(){
        return hasReconnected;
    }

    public void setHasReconnected(boolean reconnected){
        hasReconnected = reconnected;
    }

    public LocalDateTime getLastActivity(){
        return lastActivity;
    }

    public int getMoveCount(){
        return moveCount;
    }
}
