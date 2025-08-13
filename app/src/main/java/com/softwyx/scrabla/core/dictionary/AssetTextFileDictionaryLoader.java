package com.softwyx.scrabla.core.dictionary;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class AssetTextFileDictionaryLoader implements DictionaryLoader{
    @Override
    public Map<String, DictionaryWord> loadWords(String source) throws DictionaryLoadException{
        throw new DictionaryLoadException(
            "Failed to load dictionary from asset " + source + " because Android Context was not provided");
    }

    @Override
    public Map<String, DictionaryWord> loadWords(Context context, String filename) throws DictionaryLoadException{
        Map<String, DictionaryWord> words = new HashMap<>();
        try{
            AssetManager   assetManager = context.getAssets();
            InputStream    inputStream  = assetManager.open(filename);
            BufferedReader reader       = new BufferedReader(new InputStreamReader(inputStream));
            int            wordsLoaded  = 0;
            String         line;
            while((line = reader.readLine()) != null){
                line = line.trim();
                if(!line.isEmpty()){
                    String[] parts      = line.split("\\|", 2);
                    String   word       = parts[0].toLowerCase();
                    String   definition = parts.length > 1 ? parts[1] : "";
                    words.put(word, new SimpleDictionaryWord(word, definition));
                    wordsLoaded++;
                }
            }
            reader.close();
            inputStream.close();
            Log.i("DictionaryManager", "Dictionary loaded: " + wordsLoaded + " words");
        }
        catch(Exception e){
            throw new DictionaryLoadException("Failed to load dictionary from asset " + filename, e);
        }
        return words;
    }

}
