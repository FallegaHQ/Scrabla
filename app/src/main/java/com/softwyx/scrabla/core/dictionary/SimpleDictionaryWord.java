package com.softwyx.scrabla.core.dictionary;

import androidx.annotation.NonNull;

public class SimpleDictionaryWord implements DictionaryWord{
    private final String word;
    private final String definition;

    public SimpleDictionaryWord(@NonNull String word, String definition){
        this.word       = word.toLowerCase();
        this.definition = definition;
    }

    @Override
    public String getWord(){
        return word;
    }

    @Override
    public String getDefinition(){
        return definition;
    }

    @Override
    public boolean isValid(){
        return word != null && !word.trim()
                                    .isEmpty();
    }
}
