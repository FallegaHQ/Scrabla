package com.softwyx.scrabla.core.game;

import com.google.gson.annotations.Expose;

public class BoardSquare{
    @Expose
    private final SpecialSquare specialSquare;
    @Expose
    private       Tile          tile;
    @Expose
    private       boolean       isOccupied;

    public BoardSquare(SpecialSquare specialSquare){
        this.specialSquare = specialSquare;
        this.isOccupied    = false;
    }

    public void placeTile(Tile tile){
        this.tile       = new Tile(tile);
        this.isOccupied = true;
    }

    public void removeTile(){
        this.tile       = null;
        this.isOccupied = false;
    }

    // Getters
    public Tile getTile(){
        return tile;
    }

    public SpecialSquare getSpecialSquare(){
        return specialSquare;
    }

    public boolean isOccupied(){
        return isOccupied;
    }
}
