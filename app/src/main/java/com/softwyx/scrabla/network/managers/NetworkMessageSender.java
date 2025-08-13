package com.softwyx.scrabla.network.managers;

import com.softwyx.scrabla.network.messages.NetworkMessage;

public interface NetworkMessageSender{
    void sendMessage(NetworkMessage message);
}
