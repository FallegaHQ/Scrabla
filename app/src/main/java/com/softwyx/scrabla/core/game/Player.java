package com.softwyx.scrabla.core.game;

import com.google.gson.annotations.Expose;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Player{
    @Expose
    private final String        id;
    @Expose
    private final String        name;
    @Expose
    private final List<Tile>    rack;
    @Expose
    private       int           score;
    @Expose
    private       boolean       isConnected;
    @Expose
    private       LocalDateTime lastHeartbeat;

    public Player(String id, String name){
        this.id            = id;
        this.name          = name;
        this.rack          = new ArrayList<>();
        this.score         = 0;
        this.isConnected   = true;
        this.lastHeartbeat = LocalDateTime.now();
    }

    public void addTileToRack(Tile tile){
        if(rack.size() < 7){
            rack.add(tile);
        }
    }

    public boolean removeTileFromRack(Tile tile){
        return rack.remove(tile);
    }

    public void addScore(int points){
        score += points;
    }

    public void updateHeartbeat(){
        lastHeartbeat = LocalDateTime.now();
    }

    public boolean isTimedOut(int timeoutSeconds){
        return ChronoUnit.SECONDS.between(lastHeartbeat, LocalDateTime.now()) > timeoutSeconds;
    }

    // Getters and setters
    public String getId(){
        return id;
    }

    public String getName(){
        return name;
    }

    public List<Tile> getRack(){
        return new ArrayList<>(rack);
    }

    public int getScore(){
        return score;
    }

    public boolean isConnected(){
        return isConnected;
    }

    public void setConnected(boolean connected){
        isConnected = connected;
    }

    public LocalDateTime getLastHeartbeat(){
        return lastHeartbeat;
    }

    @Override
    public boolean equals(Object obj){
        if(this == obj){
            return true;
        }
        if(obj == null || getClass() != obj.getClass()){
            return false;
        }
        Player player = (Player) obj;
        return Objects.equals(id, player.id);
    }

    @Override
    public int hashCode(){
        return Objects.hash(id);
    }
}
