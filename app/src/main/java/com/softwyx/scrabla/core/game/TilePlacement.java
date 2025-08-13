package com.softwyx.scrabla.core.game;

import com.google.gson.annotations.Expose;

public class TilePlacement{
    @Expose
    private final Tile     tile;
    @Expose
    private final Position position;
    @Expose
    private       boolean  isTemporary;

    public TilePlacement(Tile tile, Position position, boolean isTemporary){
        this.tile        = new Tile(tile);
        this.position    = position;
        this.isTemporary = isTemporary;
    }

    // Getters
    public Tile getTile(){
        return tile;
    }

    public Position getPosition(){
        return position;
    }

    public boolean isTemporary(){
        return isTemporary;
    }

    public void setTemporary(boolean temporary){
        isTemporary = temporary;
    }
}
