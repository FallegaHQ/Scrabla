package com.softwyx.scrabla.network.managers;

import com.softwyx.scrabla.network.NetworkListener;
import com.softwyx.scrabla.network.messages.HeartbeatMessage;
import com.softwyx.scrabla.network.messages.HeartbeatResponseMessage;
import com.softwyx.scrabla.network.messages.NetworkMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class HostNetworkManager implements NetworkManager{
    private final List<NetworkListener>         listeners;
    private final Map<String, PlayerConnection> playerConnections;
    private final ScheduledExecutorService      heartbeatExecutor;
    private final int                           heartbeatInterval;
    private final int                           heartbeatTimeout;
    private       boolean                       isRunning;
    private       int                           heartbeatSequence;

    public HostNetworkManager(int heartbeatInterval, int heartbeatTimeout){
        this.listeners         = new ArrayList<>();
        this.playerConnections = new ConcurrentHashMap<>();
        this.heartbeatExecutor = Executors.newScheduledThreadPool(2);
        this.heartbeatInterval = heartbeatInterval;
        this.heartbeatTimeout  = heartbeatTimeout;
        this.isRunning         = false;
        this.heartbeatSequence = 0;
    }

    @Override
    public void start(){
        if(isRunning){
            return;
        }
        isRunning = true;
        startHeartbeatService();
    }

    @Override
    public void stop(){
        isRunning = false;
        heartbeatExecutor.shutdown();
        try{
            if(!heartbeatExecutor.awaitTermination(5, TimeUnit.SECONDS)){
                heartbeatExecutor.shutdownNow();
            }
        }
        catch(InterruptedException e){
            heartbeatExecutor.shutdownNow();
            Thread.currentThread()
                  .interrupt();
        }
    }

    private void startHeartbeatService(){
        // Send heartbeat every interval
        heartbeatExecutor.scheduleWithFixedDelay(
            () -> {
                if(isRunning){
                    sendHeartbeat();
                }
            }, heartbeatInterval, heartbeatInterval, TimeUnit.SECONDS
        );
        // Check for timeouts every interval
        heartbeatExecutor.scheduleWithFixedDelay(
            () -> {
                if(isRunning){
                    checkHeartbeatTimeouts();
                }
            }, heartbeatTimeout, heartbeatTimeout, TimeUnit.SECONDS
        );
    }

    private void sendHeartbeat(){
        heartbeatSequence++;
        HeartbeatMessage heartbeat = new HeartbeatMessage("HOST", heartbeatSequence);
        broadcastMessage(heartbeat);
    }

    private void checkHeartbeatTimeouts(){
        List<String> timedOutPlayers = new ArrayList<>();
        long         currentTime     = System.currentTimeMillis();
        for(Map.Entry<String, PlayerConnection> entry : playerConnections.entrySet()){
            PlayerConnection connection = entry.getValue();
            if(currentTime - connection.getLastHeartbeatResponse() > heartbeatTimeout * 1000L){
                timedOutPlayers.add(entry.getKey());
            }
        }
        for(String playerId : timedOutPlayers){
            handlePlayerTimeout(playerId);
        }
    }

    private void handlePlayerTimeout(String playerId){
        PlayerConnection connection = playerConnections.get(playerId);
        if(connection != null){
            connection.setConnected(false);
            notifyPlayerDisconnected(playerId);
        }
    }

    public void addPlayerConnection(String playerId, PlayerConnection connection){
        playerConnections.put(playerId, connection);
        notifyPlayerConnected(playerId);
    }

    public void removePlayerConnection(String playerId){
        playerConnections.remove(playerId);
        notifyPlayerDisconnected(playerId);
    }

    @Override
    public void sendMessage(NetworkMessage message){
        // Host sending to all players
        broadcastMessage(message);
    }

    @Override
    public void sendMessageToPlayer(String playerId, NetworkMessage message){
        PlayerConnection connection = playerConnections.get(playerId);
        if(connection != null && connection.isConnected()){
            connection.sendMessage(message);
        }
    }

    @Override
    public void broadcastMessage(NetworkMessage message){
        for(PlayerConnection connection : playerConnections.values()){
            if(connection.isConnected()){
                connection.sendMessage(message);
            }
        }
    }

    public void handleMessageFromPlayer(String playerId, NetworkMessage message){
        if(message instanceof HeartbeatResponseMessage){
            PlayerConnection connection = playerConnections.get(playerId);
            if(connection != null){
                connection.updateLastHeartbeatResponse();
            }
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
        return isRunning;
    }

    private void notifyMessageReceived(NetworkMessage message){
        for(NetworkListener listener : listeners){
            try{
                listener.onMessageReceived(message);
            }
            catch(Exception e){
                // Log error but continue with other listeners
                System.err.println("Error in network listener: " + e.getMessage());
            }
        }
    }

    private void notifyPlayerConnected(String playerId){
        for(NetworkListener listener : listeners){
            try{
                listener.onPlayerConnected(playerId);
            }
            catch(Exception e){
                System.err.println("Error in network listener: " + e.getMessage());
            }
        }
    }

    private void notifyPlayerDisconnected(String playerId){
        for(NetworkListener listener : listeners){
            try{
                listener.onPlayerDisconnected(playerId);
            }
            catch(Exception e){
                System.err.println("Error in network listener: " + e.getMessage());
            }
        }
    }
}
