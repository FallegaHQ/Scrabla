package com.softwyx.scrabla.core.moves;

import com.google.gson.annotations.Expose;
import com.softwyx.scrabla.core.game.TilePlacement;

import java.util.ArrayList;
import java.util.List;

public class PlaceWordMove extends Move{
    @Expose
    private final List<TilePlacement> placements;
    @Expose
    private final String              formedWord;

    public PlaceWordMove(String playerId, List<TilePlacement> placements, String formedWord){
        super(playerId, MoveType.PLACE_WORD);
        this.placements = new ArrayList<>(placements);
        this.formedWord = formedWord;
    }

    public List<TilePlacement> getPlacements(){
        return new ArrayList<>(placements);
    }

    public String getFormedWord(){
        return formedWord;
    }
}
