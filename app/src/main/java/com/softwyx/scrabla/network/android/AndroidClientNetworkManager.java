package com.softwyx.scrabla.network.android;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;

import com.softwyx.scrabla.network.managers.ClientNetworkManager;
import com.softwyx.scrabla.network.managers.NetworkManager;
import com.softwyx.scrabla.network.messages.NetworkMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AndroidClientNetworkManager extends ClientNetworkManager{
    private static final String TAG = "AndroidClientNetwork";
    private final ExecutorService             messageExecutor;
    private final Handler                     mainHandler;
    private       Socket                      socket;
    private       AndroidNetworkMessageSender messageSender;
    private       BufferedReader              reader;
    private       boolean                     isConnected;

    public AndroidClientNetworkManager(String playerId){
        super(playerId, null);
        this.messageExecutor = Executors.newSingleThreadExecutor();
        this.mainHandler     = new Handler(Looper.getMainLooper());
        this.isConnected     = false;
    }

    public boolean connectToHost(String hostIP, int port){
        if(isConnected){
            return true;
        }
        try{
            socket        = new Socket(hostIP, port);
            messageSender = new AndroidNetworkMessageSender(socket);
            reader        = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            // Update the parent class with the message sender
            setMessageSender(messageSender);
            isConnected = true;
            start();
            // Start listening for messages
            startMessageListener();
            Log.i(TAG, "Connected to host: " + hostIP + ":" + port);
            return true;

        }
        catch(IOException e){
            Log.e(TAG, "Failed to connect to host", e);
            return false;
        }
    }

    private void startMessageListener(){
        messageExecutor.execute(() -> {
            try{
                String line;
                while((line = reader.readLine()) != null && isConnected){
                    try{
                        NetworkMessage message = parseNetworkMessage(line);
                        if(message != null){
                            mainHandler.post(() -> handleMessageFromHost(message));
                        }
                    }
                    catch(Exception e){
                        Log.e(TAG, "Error parsing message from host", e);
                    }
                }
            }
            catch(IOException e){
                if(isConnected){
                    Log.e(TAG, "Connection lost to host", e);
                    mainHandler.post(this::disconnect);
                }
            }
        });
    }

    @Nullable
    private NetworkMessage parseNetworkMessage(String json){
        try{
            return NetworkManager.getGson()
                                 .fromJson(json, NetworkMessage.class);
        }
        catch(Exception e){
            Log.e(TAG, "Error parsing network message", e);
            return null;
        }
    }

    public void disconnect(){
        isConnected = false;
        stop();
        try{
            if(reader != null){
                reader.close();
            }
            if(messageSender != null){
                messageSender.close();
            }
            if(socket != null && !socket.isClosed()){
                socket.close();
            }
        }
        catch(IOException e){
            Log.e(TAG, "Error disconnecting", e);
        }
        messageExecutor.shutdown();
    }

    @Override
    public boolean isConnected(){
        return isConnected && socket != null && !socket.isClosed();
    }

    // Method to set message sender in parent class
    private void setMessageSender(AndroidNetworkMessageSender sender){
        // This would require modification of the parent class to allow setting the message sender
        // For now, we'll override the sendMessage method
    }

    @Override
    public void sendMessage(NetworkMessage message){
        if(messageSender != null && isConnected){
            messageSender.sendMessage(message);
        }
    }
}
