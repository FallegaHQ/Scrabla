package com.softwyx.scrabla.network.adapters;

import androidx.annotation.NonNull;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.softwyx.scrabla.network.messages.BaseNetworkMessage;
import com.softwyx.scrabla.network.messages.BlankTileSelectionMessage;
import com.softwyx.scrabla.network.messages.GameStateUpdateMessage;
import com.softwyx.scrabla.network.messages.HeartbeatMessage;
import com.softwyx.scrabla.network.messages.HeartbeatResponseMessage;
import com.softwyx.scrabla.network.messages.MessageType;
import com.softwyx.scrabla.network.messages.MoveMessage;
import com.softwyx.scrabla.network.messages.NetworkMessage;

import java.lang.reflect.Type;

public class NetworkMessageTypeAdapter implements JsonSerializer<NetworkMessage>, JsonDeserializer<NetworkMessage>{
    @Override
    public JsonElement serialize(@NonNull NetworkMessage src, Type typeOfSrc, @NonNull JsonSerializationContext context){
        JsonObject result = new JsonObject();
        result.add("type", context.serialize(src.getType()));
        result.add("messageData", context.serialize(src, src.getClass()));
        return result;
    }

    @Override
    public NetworkMessage deserialize(@NonNull JsonElement json, Type typeOfT, @NonNull JsonDeserializationContext context) throws
                                                                                                          JsonParseException{
        JsonObject  jsonObject = json.getAsJsonObject();
        MessageType type       = context.deserialize(jsonObject.get("type"), MessageType.class);
        switch(type){
            case HEARTBEAT:
                return context.deserialize(jsonObject.get("messageData"), HeartbeatMessage.class);
            case HEARTBEAT_RESPONSE:
                return context.deserialize(jsonObject.get("messageData"), HeartbeatResponseMessage.class);
            case MOVE:
                return context.deserialize(jsonObject.get("messageData"), MoveMessage.class);
            case GAME_STATE_UPDATE:
                return context.deserialize(jsonObject.get("messageData"), GameStateUpdateMessage.class);
            case BLANK_TILE_SELECTION:
                return context.deserialize(jsonObject.get("messageData"), BlankTileSelectionMessage.class);
            default:
                return context.deserialize(jsonObject.get("messageData"), BaseNetworkMessage.class);
        }
    }
}
