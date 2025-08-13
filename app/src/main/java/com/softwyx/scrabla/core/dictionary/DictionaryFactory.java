package com.softwyx.scrabla.core.dictionary;

import android.content.Context;

import androidx.annotation.NonNull;

import org.jetbrains.annotations.Contract;

// Factory Pattern for Dictionary Creation
public class DictionaryFactory{
    @NonNull
    @Contract("_, _ -> new")
    public static Dictionary createDictionary(String source, DictionaryLoader loader){
        return new StandardDictionary(source, loader);
    }

    @NonNull
    @Contract("_ -> new")
    public static Dictionary createTextFileDictionary(String filename){
        return new StandardDictionary(filename, new TextFileDictionaryLoader());
    }


    @NonNull
    @Contract("_, _ -> new")
    public static Dictionary createAssetTextFileDictionary(Context context, String filename){
        return new StandardDictionary(filename, new AssetTextFileDictionaryLoader(), context);
    }

    @NonNull
    @Contract("_ -> new")
    public static Dictionary createXmlDictionary(String filename){
        return new StandardDictionary(filename, new XmlDictionaryLoader());
    }
}
