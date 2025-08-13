package com.softwyx.scrabla.core.moves;

import com.google.gson.annotations.Expose;
import com.softwyx.scrabla.core.game.Tile;

import java.util.ArrayList;
import java.util.List;

public class ExchangeTilesMove extends Move{
    @Expose
    private final List<Tile> tilesToExchange;

    public ExchangeTilesMove(String playerId, List<Tile> tilesToExchange){
        super(playerId, MoveType.EXCHANGE_TILES);
        this.tilesToExchange = new ArrayList<>(tilesToExchange);
    }

    public List<Tile> getTilesToExchange(){
        return new ArrayList<>(tilesToExchange);
    }
}
