package com.softwyx.scrabla.network.android;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;

import com.softwyx.scrabla.network.managers.NetworkMessageSender;
import com.softwyx.scrabla.network.messages.NetworkMessage;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class AndroidNetworkMessageSender implements NetworkMessageSender{
    private static final String      TAG = "AndroidNetworkSender";
    private final Handler     mainHandler;
    private final Socket      socket;
    private       PrintWriter writer;

    public AndroidNetworkMessageSender(@NonNull Socket socket){
        this.socket      = socket;
        this.mainHandler = new Handler(Looper.getMainLooper());
        try{
            this.writer = new PrintWriter(socket.getOutputStream(), true);
        }
        catch(IOException e){
            Log.e(TAG, "Error creating writer", e);
        }
    }

    @Override
    public void sendMessage(NetworkMessage message){
        if(writer != null && !socket.isClosed()){
            try{
                String json = message.toJson();
                writer.println(json);
                Log.d(TAG, "Sent message: " + message.getType());
            }
            catch(Exception e){
                Log.e(TAG, "Error sending message", e);
            }
        }
    }

    public void close(){
        try{
            if(writer != null){
                writer.close();
            }
            if(socket != null && !socket.isClosed()){
                socket.close();
            }
        }
        catch(IOException e){
            Log.e(TAG, "Error closing connection", e);
        }
    }
}
