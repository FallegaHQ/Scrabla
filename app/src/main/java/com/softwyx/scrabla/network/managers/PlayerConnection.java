package com.softwyx.scrabla.network.managers;

import com.softwyx.scrabla.network.messages.NetworkMessage;

public class PlayerConnection{
    private final String               playerId;
    private final NetworkMessageSender messageSender;
    private       boolean              isConnected;
    private       long                 lastHeartbeatResponse;

    public PlayerConnection(String playerId, NetworkMessageSender messageSender){
        this.playerId              = playerId;
        this.messageSender         = messageSender;
        this.isConnected           = true;
        this.lastHeartbeatResponse = System.currentTimeMillis();
    }

    public void sendMessage(NetworkMessage message){
        if(isConnected && messageSender != null){
            messageSender.sendMessage(message);
        }
    }

    public void updateLastHeartbeatResponse(){
        lastHeartbeatResponse = System.currentTimeMillis();
    }

    // Getters and setters
    public String getPlayerId(){
        return playerId;
    }

    public boolean isConnected(){
        return isConnected;
    }

    public void setConnected(boolean connected){
        isConnected = connected;
    }

    public long getLastHeartbeatResponse(){
        return lastHeartbeatResponse;
    }
}
