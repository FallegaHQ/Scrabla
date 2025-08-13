package com.softwyx.scrabla.core.game;

import com.google.gson.annotations.Expose;

import java.util.HashMap;
import java.util.Map;

public class GameResult{
    @Expose
    private final Map<String, Integer> finalScores;
    @Expose
    private final String               winnerId;
    @Expose
    private final String               winnerName;
    @Expose
    private final GameEndReason endReason;

    public GameResult(Map<String, Integer> finalScores, String winnerId, String winnerName, GameEndReason endReason){
        this.finalScores = new HashMap<>(finalScores);
        this.winnerId    = winnerId;
        this.winnerName  = winnerName;
        this.endReason   = endReason;
    }

    // Getters
    public Map<String, Integer> getFinalScores(){
        return new HashMap<>(finalScores);
    }

    public String getWinnerId(){
        return winnerId;
    }

    public String getWinnerName(){
        return winnerName;
    }

    public GameEndReason getEndReason(){
        return endReason;
    }
}
