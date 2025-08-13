package com.softwyx.scrabla.network.adapters;

import androidx.annotation.NonNull;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.softwyx.scrabla.core.moves.ExchangeTilesMove;
import com.softwyx.scrabla.core.moves.Move;
import com.softwyx.scrabla.core.moves.MoveType;
import com.softwyx.scrabla.core.moves.PassMove;
import com.softwyx.scrabla.core.moves.PlaceWordMove;

import java.lang.reflect.Type;

public class MoveTypeAdapter implements JsonSerializer<Move>, JsonDeserializer<Move>{
    @Override
    public JsonElement serialize(@NonNull Move src, Type typeOfSrc, @NonNull JsonSerializationContext context){
        JsonObject result = new JsonObject();
        result.add("type", context.serialize(src.getType()));
        result.add("playerId", context.serialize(src.getPlayerId()));
        result.add("moveData", context.serialize(src, src.getClass()));
        return result;
    }

    @Override
    public Move deserialize(@NonNull JsonElement json, Type typeOfT, @NonNull JsonDeserializationContext context) throws
                                                                                                JsonParseException{
        JsonObject jsonObject = json.getAsJsonObject();
        MoveType   type       = context.deserialize(jsonObject.get("type"), MoveType.class);
        switch(type){
            case PLACE_WORD:
                return context.deserialize(jsonObject.get("moveData"), PlaceWordMove.class);
            case PASS:
                return context.deserialize(jsonObject.get("moveData"), PassMove.class);
            case EXCHANGE_TILES:
                return context.deserialize(jsonObject.get("moveData"), ExchangeTilesMove.class);
            default:
                throw new JsonParseException("Unknown move type: " + type);
        }
    }
}
