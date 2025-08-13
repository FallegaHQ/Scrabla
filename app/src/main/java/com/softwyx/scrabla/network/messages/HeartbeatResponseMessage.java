package com.softwyx.scrabla.network.messages;

import com.google.gson.annotations.Expose;

public class HeartbeatResponseMessage extends BaseNetworkMessage{
    @Expose
    private final int sequenceNumber;

    public HeartbeatResponseMessage(String fromPlayerId, int sequenceNumber){
        super(MessageType.HEARTBEAT_RESPONSE, fromPlayerId);
        this.sequenceNumber = sequenceNumber;
    }

    public int getSequenceNumber(){
        return sequenceNumber;
    }
}
