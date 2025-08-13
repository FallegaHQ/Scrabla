package com.softwyx.scrabla.core.dictionary;

import java.util.Set;

public interface Dictionary{
    boolean isValidWord(String word);

    DictionaryWord getWord(String word);

    Set<String> getAllWords();

    void loadDictionary() throws DictionaryLoadException;
}
