package com.softwyx.scrabla.core.dictionary;

import android.content.Context;

import java.util.Map;

// Strategy Pattern for Dictionary Loading
public interface DictionaryLoader{
    Map<String, DictionaryWord> loadWords(String source) throws DictionaryLoadException;
    Map<String, DictionaryWord> loadWords(Context context, String source) throws DictionaryLoadException;
}
