package com.softwyx.scrabla.network.messages;

public interface NetworkMessage{
    MessageType getType();

    String getFromPlayerId();

    long getTimestamp();

    String toJson();
}
