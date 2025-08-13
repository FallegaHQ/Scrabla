package com.softwyx.scrabla.core.dictionary;

import android.content.Context;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class TextFileDictionaryLoader implements DictionaryLoader{
    @Override
    public Map<String, DictionaryWord> loadWords(String filename) throws DictionaryLoadException{
        Map<String, DictionaryWord> words = new HashMap<>();
        try(BufferedReader reader = new BufferedReader(new FileReader(filename))){
            String line;
            while((line = reader.readLine()) != null){
                line = line.trim();
                if(!line.isEmpty()){
                    String[] parts      = line.split("\\|", 2);
                    String   word       = parts[0].toLowerCase();
                    String   definition = parts.length > 1 ? parts[1] : "";
                    words.put(word, new SimpleDictionaryWord(word, definition));
                }
            }
        }
        catch(IOException e){
            throw new DictionaryLoadException("Failed to load dictionary from " + filename, e);
        }
        return words;
    }

    @Override
    public Map<String, DictionaryWord> loadWords(Context context, String source) throws DictionaryLoadException{
        return this.loadWords(source);
    }
}
