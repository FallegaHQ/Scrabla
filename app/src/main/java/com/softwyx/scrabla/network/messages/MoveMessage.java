package com.softwyx.scrabla.network.messages;

import com.google.gson.annotations.Expose;
import com.softwyx.scrabla.core.moves.Move;

public class MoveMessage extends BaseNetworkMessage{
    @Expose
    private final Move move;

    public MoveMessage(String fromPlayerId, Move move){
        super(MessageType.MOVE, fromPlayerId);
        this.move = move;
    }

    public Move getMove(){
        return move;
    }
}
