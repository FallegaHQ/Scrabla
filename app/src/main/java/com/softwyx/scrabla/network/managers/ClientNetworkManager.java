package com.softwyx.scrabla.network.managers;

import com.softwyx.scrabla.network.NetworkListener;
import com.softwyx.scrabla.network.messages.HeartbeatMessage;
import com.softwyx.scrabla.network.messages.HeartbeatResponseMessage;
import com.softwyx.scrabla.network.messages.NetworkMessage;

import java.util.ArrayList;
import java.util.List;

public class ClientNetworkManager implements NetworkManager{
    private final List<NetworkListener> listeners;
    private final NetworkMessageSender  messageSender;
    private final String                playerId;
    private       boolean               isConnected;

    public ClientNetworkManager(String playerId, NetworkMessageSender messageSender){
        this.listeners     = new ArrayList<>();
        this.messageSender = messageSender;
        this.playerId      = playerId;
        this.isConnected   = false;
    }

    @Override
    public void start(){
        isConnected = true;
    }

    @Override
    public void stop(){
        isConnected = false;
    }

    @Override
    public void sendMessage(NetworkMessage message){
        if(isConnected && messageSender != null){
            messageSender.sendMessage(message);
        }
    }

    @Override
    public void sendMessageToPlayer(String playerId, NetworkMessage message){
        // Client can only send to host
        sendMessage(message);
    }

    @Override
    public void broadcastMessage(NetworkMessage message){
        // Client sends to host
        sendMessage(message);
    }

    public void handleMessageFromHost(NetworkMessage message){
        if(message instanceof HeartbeatMessage){
            // Respond to heartbeat
            HeartbeatMessage         heartbeat = (HeartbeatMessage) message;
            HeartbeatResponseMessage response  = new HeartbeatResponseMessage(playerId, heartbeat.getSequenceNumber());
            sendMessage(response);
        }
        notifyMessageReceived(message);
    }

    @Override
    public void addListener(NetworkListener listener){
        listeners.add(listener);
    }

    @Override
    public void removeListener(NetworkListener listener){
        listeners.remove(listener);
    }

    @Override
    public boolean isConnected(){
        return isConnected;
    }

    private void notifyMessageReceived(NetworkMessage message){
        for(NetworkListener listener : listeners){
            try{
                listener.onMessageReceived(message);
            }
            catch(Exception e){
                System.err.println("Error in network listener: " + e.getMessage());
            }
        }
    }
}
