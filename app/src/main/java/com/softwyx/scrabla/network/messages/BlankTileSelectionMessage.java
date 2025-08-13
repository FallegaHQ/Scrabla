package com.softwyx.scrabla.network.messages;

import com.google.gson.annotations.Expose;
import com.softwyx.scrabla.core.game.Position;

public class BlankTileSelectionMessage extends BaseNetworkMessage{
    @Expose
    private final Position position;
    @Expose
    private final char     selectedLetter;

    public BlankTileSelectionMessage(String fromPlayerId, Position position, char selectedLetter){
        super(MessageType.BLANK_TILE_SELECTION, fromPlayerId);
        this.position       = position;
        this.selectedLetter = selectedLetter;
    }

    public Position getPosition(){
        return position;
    }

    public char getSelectedLetter(){
        return selectedLetter;
    }
}
