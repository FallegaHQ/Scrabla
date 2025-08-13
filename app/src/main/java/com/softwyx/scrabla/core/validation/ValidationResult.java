package com.softwyx.scrabla.core.validation;

import androidx.annotation.NonNull;

import com.google.gson.annotations.Expose;

import org.jetbrains.annotations.Contract;

import java.util.ArrayList;
import java.util.List;

public class ValidationResult{
    @Expose
    private final boolean valid;
    @Expose
    private final String  errorMessage;
    @Expose
    private final List<String> warnings;
    @Expose
    private       int          calculatedScore;
    @Expose
    private final List<String> formedWords;

    public ValidationResult(boolean valid, String errorMessage){
        this.valid           = valid;
        this.errorMessage    = errorMessage;
        this.warnings        = new ArrayList<>();
        this.formedWords     = new ArrayList<>();
        this.calculatedScore = 0;
    }

    @NonNull
    @Contract(" -> new")
    public static ValidationResult valid(){
        return new ValidationResult(true, null);
    }

    @NonNull
    @Contract("_ -> new")
    public static ValidationResult invalid(String message){
        return new ValidationResult(false, message);
    }

    // Getters and setters
    public boolean isValid(){
        return valid;
    }

    public String getErrorMessage(){
        return errorMessage;
    }

    public List<String> getWarnings(){
        return new ArrayList<>(warnings);
    }

    public int getCalculatedScore(){
        return calculatedScore;
    }

    public void setCalculatedScore(int score){
        this.calculatedScore = score;
    }

    public List<String> getFormedWords(){
        return new ArrayList<>(formedWords);
    }

    public void addWarning(String warning){
        warnings.add(warning);
    }

    public void addFormedWord(String word){
        formedWords.add(word);
    }
}
