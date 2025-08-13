package com.softwyx.scrabla.network;

import com.softwyx.scrabla.network.messages.NetworkMessage;

public interface NetworkListener{
    void onMessageReceived(NetworkMessage message);

    void onPlayerConnected(String playerId);

    void onPlayerDisconnected(String playerId);

    void onNetworkError(String error);
}
