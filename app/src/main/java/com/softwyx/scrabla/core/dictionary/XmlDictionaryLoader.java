package com.softwyx.scrabla.core.dictionary;

import android.content.Context;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class XmlDictionaryLoader implements DictionaryLoader{
    @Override
    public Map<String, DictionaryWord> loadWords(String filename) throws DictionaryLoadException{
        // Simplified XML parsing - in real implementation, use proper XML parser
        Map<String, DictionaryWord> words = new HashMap<>();
        try(BufferedReader reader = new BufferedReader(new FileReader(filename))){
            String line;
            String currentWord       = null;
            String currentDefinition = "";
            while((line = reader.readLine()) != null){
                line = line.trim();
                if(line.startsWith("<word>") && line.endsWith("</word>")){
                    currentWord = line.substring(6, line.length() - 7)
                                      .toLowerCase();
                }
                else if(line.startsWith("<definition>") && line.endsWith("</definition>")){
                    currentDefinition = line.substring(12, line.length() - 13);
                }
                else if(line.equals("</entry>") && currentWord != null){
                    words.put(currentWord, new SimpleDictionaryWord(currentWord, currentDefinition));
                    currentWord       = null;
                    currentDefinition = "";
                }
            }
        }
        catch(IOException e){
            throw new DictionaryLoadException("Failed to load XML dictionary from " + filename, e);
        }
        return words;
    }

    @Override
    public Map<String, DictionaryWord> loadWords(Context context, String source) throws DictionaryLoadException{
        return this.loadWords(source);
    }
}
