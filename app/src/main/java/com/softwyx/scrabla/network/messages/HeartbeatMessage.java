package com.softwyx.scrabla.network.messages;

import com.google.gson.annotations.Expose;

public class HeartbeatMessage extends BaseNetworkMessage{
    @Expose
    private final int sequenceNumber;

    public HeartbeatMessage(String fromPlayerId, int sequenceNumber){
        super(MessageType.HEARTBEAT, fromPlayerId);
        this.sequenceNumber = sequenceNumber;
    }

    public int getSequenceNumber(){
        return sequenceNumber;
    }
}
