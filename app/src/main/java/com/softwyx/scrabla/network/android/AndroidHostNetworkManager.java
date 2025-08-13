package com.softwyx.scrabla.network.android;

import android.content.Context;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.softwyx.scrabla.network.NetworkListener;
import com.softwyx.scrabla.network.managers.HostNetworkManager;
import com.softwyx.scrabla.network.managers.NetworkManager;
import com.softwyx.scrabla.network.managers.PlayerConnection;
import com.softwyx.scrabla.network.messages.NetworkMessage;

import org.jetbrains.annotations.Contract;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class AndroidHostNetworkManager extends HostNetworkManager{
    private static final String TAG          = "AndroidHostNetwork";
    private static final int    DEFAULT_PORT = 8888;
    private final ExecutorService connectionExecutor;
    private final Handler         mainHandler;
    private       ServerSocket    serverSocket;
    private       boolean         isListening;

    public AndroidHostNetworkManager(){
        super(10, 30); // 10s heartbeat, 30s timeout
        this.connectionExecutor = Executors.newCachedThreadPool();
        this.mainHandler        = new Handler(Looper.getMainLooper());
        this.isListening        = false;
    }

    public static int getDefaultPort(){
        return DEFAULT_PORT;
    }

    @Override
    public void start(){
        super.start();
        startServer();
    }

    @Override
    public void stop(){
        super.stop();
        stopServer();
    }

    private void startServer(){
        if(isListening){
            return;
        }
        connectionExecutor.execute(() -> {
            try{
                serverSocket = new ServerSocket(DEFAULT_PORT);
                isListening  = true;
                Log.i(TAG, "Server started on port " + DEFAULT_PORT);
                while(isListening && !serverSocket.isClosed()){
                    try{
                        Socket clientSocket = serverSocket.accept();
                        Log.i(TAG, "Client connected: " + clientSocket.getInetAddress());
                        handleNewClient(clientSocket);
                    }
                    catch(IOException e){
                        if(isListening){
                            Log.e(TAG, "Error accepting client connection", e);
                        }
                    }
                }
            }
            catch(IOException e){
                Log.e(TAG, "Error starting server", e);
                mainHandler.post(() -> {
                    for(NetworkListener listener : getListeners()){
                        listener.onNetworkError("Failed to start server: " + e.getMessage());
                    }
                });
            }
        });
    }

    private void handleNewClient(Socket clientSocket){
        connectionExecutor.execute(() -> {
            try{
                // Create unique player ID
                String playerId = "PLAYER_" + System.currentTimeMillis();
                // Create message sender
                AndroidNetworkMessageSender messageSender = new AndroidNetworkMessageSender(clientSocket);
                PlayerConnection            connection    = new PlayerConnection(playerId, messageSender);
                // Add to connections
                addPlayerConnection(playerId, connection);
                // Start listening for messages from this client
                BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                String         line;
                while((line = reader.readLine()) != null && isListening){
                    try{
                        NetworkMessage message = parseNetworkMessage(line);
                        if(message != null){
                            mainHandler.post(() -> handleMessageFromPlayer(playerId, message));
                        }
                    }
                    catch(Exception e){
                        Log.e(TAG, "Error parsing message from " + playerId, e);
                    }
                }
                // Client disconnected
                Log.i(TAG, "Client disconnected: " + playerId);
                removePlayerConnection(playerId);
                messageSender.close();

            }
            catch(IOException e){
                Log.e(TAG, "Error handling client connection", e);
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

    private void stopServer(){
        isListening = false;
        try{
            if(serverSocket != null && !serverSocket.isClosed()){
                serverSocket.close();
            }
        }
        catch(IOException e){
            Log.e(TAG, "Error stopping server", e);
        }
        connectionExecutor.shutdown();
        try{
            if(!connectionExecutor.awaitTermination(5, TimeUnit.SECONDS)){
                connectionExecutor.shutdownNow();
            }
        }
        catch(InterruptedException e){
            connectionExecutor.shutdownNow();
            Thread.currentThread()
                  .interrupt();
        }
    }

    public String getServerIP(@NonNull Context context){
        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        int         ipAddress   = wifiManager.getConnectionInfo()
                                             .getIpAddress();
        return String.format(
            Locale.getDefault(),
            "%d.%d.%d.%d",
            (ipAddress & 0xff),
            (ipAddress >> 8 & 0xff),
            (ipAddress >> 16 & 0xff),
            (ipAddress >> 24 & 0xff)
        );
    }

    // Access to listeners for error reporting
    @NonNull
    @Contract(" -> new")
    private java.util.List<NetworkListener> getListeners(){
        return new java.util.ArrayList<>(); // This would need to be exposed from parent class
    }
}
