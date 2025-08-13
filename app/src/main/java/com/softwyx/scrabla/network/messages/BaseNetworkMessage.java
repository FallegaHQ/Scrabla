package com.softwyx.scrabla.network.messages;

import com.google.gson.annotations.Expose;
import com.softwyx.scrabla.network.managers.NetworkManager;

public abstract class BaseNetworkMessage implements NetworkMessage{
    @Expose
    protected MessageType type;
    @Expose
    protected String      fromPlayerId;
    @Expose
    protected long        timestamp;

    public BaseNetworkMessage(MessageType type, String fromPlayerId){
        this.type         = type;
        this.fromPlayerId = fromPlayerId;
        this.timestamp    = System.currentTimeMillis();
    }

    @Override
    public MessageType getType(){
        return type;
    }

    @Override
    public String getFromPlayerId(){
        return fromPlayerId;
    }

    @Override
    public long getTimestamp(){
        return timestamp;
    }

    @Override
    public String toJson(){
        return NetworkManager.getGson()
                             .toJson(this);
    }
}
