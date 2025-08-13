package com.softwyx.scrabla.core.game;

public enum SpecialSquare{
    NORMAL(1, 1),
    DOUBLE_LETTER(2, 1),
    TRIPLE_LETTER(3, 1),
    DOUBLE_WORD(1, 2),
    TRIPLE_WORD(1, 3),
    CENTER(1, 2);

    private final int letterMultiplier;
    private final int wordMultiplier;

    SpecialSquare(int letterMultiplier, int wordMultiplier){
        this.letterMultiplier = letterMultiplier;
        this.wordMultiplier   = wordMultiplier;
    }

    public int getLetterMultiplier(){
        return letterMultiplier;
    }

    public int getWordMultiplier(){
        return wordMultiplier;
    }
}
