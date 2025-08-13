package com.softwyx.scrabla.core.game;

import androidx.annotation.NonNull;

import com.google.gson.annotations.Expose;

import org.jetbrains.annotations.Contract;

import java.util.Objects;

public class Tile{
    @Expose
    private final char letter;
    @Expose
    private final int  points;
    @Expose
    private final boolean isBlank;
    @Expose
    private       char    chosenLetter; // For blank tiles

    public Tile(char letter, int points){
        this.letter       = letter;
        this.points       = points;
        this.isBlank      = letter == ' ';
        this.chosenLetter = letter;
    }

    // Copy constructor
    @Contract(pure = true)
    public Tile(@NonNull Tile other){
        this.letter       = other.letter;
        this.points       = other.points;
        this.isBlank      = other.isBlank;
        this.chosenLetter = other.chosenLetter;
    }

    // Getters
    public char getLetter(){
        return letter;
    }

    public int getPoints(){
        return isBlank ? 0 : points;
    }

    public boolean isBlank(){
        return isBlank;
    }

    public char getChosenLetter(){
        return chosenLetter;
    }

    public void setChosenLetter(char chosenLetter){
        if(isBlank){
            this.chosenLetter = Character.toLowerCase(chosenLetter);
        }
    }

    public char getDisplayLetter(){
        return isBlank ? chosenLetter : letter;
    }

    @Override
    public boolean equals(Object obj){
        if(this == obj){
            return true;
        }
        if(obj == null || getClass() != obj.getClass()){
            return false;
        }
        Tile tile = (Tile) obj;
        return letter == tile.letter && points == tile.points && isBlank == tile.isBlank;
    }

    @Override
    public int hashCode(){
        return Objects.hash(letter, points, isBlank);
    }

    @NonNull
    @Override
    public String toString(){
        return isBlank ? "[" + chosenLetter + "]" : String.valueOf(letter);
    }
}
