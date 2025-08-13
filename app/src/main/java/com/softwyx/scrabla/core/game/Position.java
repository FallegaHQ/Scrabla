package com.softwyx.scrabla.core.game;

import androidx.annotation.NonNull;

import com.google.gson.annotations.Expose;

import java.util.Objects;

public class Position{
    @Expose
    private final int row;
    @Expose
    private final int col;

    public Position(int row, int col){
        this.row = row;
        this.col = col;
    }

    public int getRow(){
        return row;
    }

    public int getCol(){
        return col;
    }

    @Override
    public boolean equals(Object obj){
        if(this == obj){
            return true;
        }
        if(obj == null || getClass() != obj.getClass()){
            return false;
        }
        Position position = (Position) obj;
        return row == position.row && col == position.col;
    }

    @Override
    public int hashCode(){
        return Objects.hash(row, col);
    }

    @NonNull
    @Override
    public String toString(){
        return "(" + row + "," + col + ")";
    }
}
