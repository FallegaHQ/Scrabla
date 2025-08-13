package com.softwyx.scrabla.core.engine;

import androidx.annotation.NonNull;

import com.softwyx.scrabla.core.dictionary.Dictionary;
import com.softwyx.scrabla.core.dictionary.DictionaryFactory;
import com.softwyx.scrabla.network.managers.ClientNetworkManager;
import com.softwyx.scrabla.network.managers.NetworkMessageSender;

import org.jetbrains.annotations.Contract;

public class ScrabbleGameFactory{
    @NonNull
    @Contract("_, _ -> new")
    public static ScrabbleGameEngine createHostGame(String gameId, String dictionaryPath){
        try{
            Dictionary dictionary = DictionaryFactory.createTextFileDictionary(dictionaryPath);
            return new ScrabbleGameEngine(gameId, dictionary, true);
        }
        catch(Exception e){
            throw new RuntimeException("Failed to create host game", e);
        }
    }

    @NonNull
    public static ScrabbleGameEngine createClientGame(
        String gameId,
        String dictionaryPath,
        String playerId,
        NetworkMessageSender messageSender
    ){
        try{
            Dictionary dictionary     = DictionaryFactory.createTextFileDictionary(dictionaryPath);
            ScrabbleGameEngine engine = new ScrabbleGameEngine(gameId, dictionary, false);
            ClientNetworkManager clientNetwork = new ClientNetworkManager(playerId, messageSender);
            engine.setNetworkManager(clientNetwork);
            return engine;
        }
        catch(Exception e){
            throw new RuntimeException("Failed to create client game", e);
        }
    }
}
