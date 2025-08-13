package com.softwyx.scrabla.core.dictionary;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class StandardDictionary implements Dictionary{
    private final String                      source;
    private final DictionaryLoader            loader;
    private final Context                     context;
    private       Map<String, DictionaryWord> words;

    public StandardDictionary(String source, DictionaryLoader loader, @Nullable Context context){
        this.source  = source;
        this.loader  = loader;
        this.words   = new HashMap<>();
        this.context = context;
    }

    public StandardDictionary(String source, DictionaryLoader loader){
        this.source  = source;
        this.loader  = loader;
        this.words   = new HashMap<>();
        this.context = null;
    }

    @Override
    public void loadDictionary() throws DictionaryLoadException{
        if(context != null){
            words = loader.loadWords(context, source);
        }
        else{
            words = loader.loadWords(source);
        }
    }

    @Override
    public boolean isValidWord(@NonNull String word){
        return words.containsKey(word.toLowerCase());
    }

    @Override
    public DictionaryWord getWord(@NonNull String word){
        return words.get(word.toLowerCase());
    }

    @Override
    public Set<String> getAllWords(){
        return new HashSet<>(words.keySet());
    }
}
