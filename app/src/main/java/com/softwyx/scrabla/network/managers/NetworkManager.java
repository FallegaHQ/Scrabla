package com.softwyx.scrabla.network.managers;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.softwyx.scrabla.core.moves.Move;
import com.softwyx.scrabla.network.NetworkListener;
import com.softwyx.scrabla.network.adapters.LocalDateTimeAdapter;
import com.softwyx.scrabla.network.adapters.MoveTypeAdapter;
import com.softwyx.scrabla.network.adapters.NetworkMessageTypeAdapter;
import com.softwyx.scrabla.network.messages.NetworkMessage;

import org.jetbrains.annotations.Contract;

import java.time.LocalDateTime;

public interface NetworkManager{
    @NonNull
    @Contract(" -> new")
    static Gson getGson(){
        return new GsonBuilder().excludeFieldsWithoutExposeAnnotation()
                                .registerTypeAdapter(Move.class, new MoveTypeAdapter())
                                .registerTypeAdapter(NetworkMessage.class, new NetworkMessageTypeAdapter())
                                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                                .create();
    }

    void start();

    void stop();

    void sendMessage(NetworkMessage message);

    void sendMessageToPlayer(String playerId, NetworkMessage message);

    void broadcastMessage(NetworkMessage message);

    void addListener(NetworkListener listener);

    void removeListener(NetworkListener listener);

    boolean isConnected();
}
