package com.softwyx.scrabla.core.game;

import com.google.gson.annotations.Expose;
import com.softwyx.scrabla.core.engine.GameStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameState{
    @Expose
    private final String                      gameId;
    @Expose
    private final Board                       board;
    @Expose
    private final List<Player>                players;
    @Expose
    private final TileBag                     tileBag;
    @Expose
    private final Map<String, PlayerGameData> playerGameData;
    @Expose
    private       GameStatus                  status;
    @Expose
    private       String                      currentPlayerId;
    @Expose
    private       int                         currentPlayerIndex;
    @Expose
    private       int                         consecutivePasses;
    @Expose
    private       boolean                     firstMoveCompleted;

    public GameState(String gameId){
        this.gameId             = gameId;
        this.status             = GameStatus.WAITING_FOR_PLAYERS;
        this.board              = new Board();
        this.players            = new ArrayList<>();
        this.tileBag            = new TileBag();
        this.consecutivePasses  = 0;
        this.firstMoveCompleted = false;
        this.currentPlayerIndex = 0;
        this.playerGameData     = new HashMap<>();
    }

    public void addPlayer(Player player){
        if(players.size() < 4){ // Maximum 4 players
            players.add(player);
            playerGameData.put(player.getId(), new PlayerGameData(player.getId()));
            // Draw initial tiles
            List<Tile> initialTiles = tileBag.drawTiles(7);
            for(Tile tile : initialTiles){
                player.addTileToRack(tile);
            }
            if(currentPlayerId == null && !players.isEmpty()){
                currentPlayerId = players.get(0)
                                         .getId();
            }
        }
    }

    public Player getPlayerById(String playerId){
        return players.stream()
                      .filter(p -> p.getId()
                                    .equals(playerId))
                      .findFirst()
                      .orElse(null);
    }

    public void nextPlayer(){
        if(players.isEmpty()){
            return;
        }
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        // Skip disconnected players
        int attempts = 0;
        while(attempts < players.size() && !players.get(currentPlayerIndex)
                                                   .isConnected()){
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            attempts++;
        }
        if(attempts < players.size()){
            currentPlayerId = players.get(currentPlayerIndex)
                                     .getId();
        }
    }

    public Player getCurrentPlayer(){
        return getPlayerById(currentPlayerId);
    }

    public void startGame(){
        if(status == GameStatus.WAITING_FOR_PLAYERS && players.size() >= 2){
            status = GameStatus.IN_PROGRESS;
        }
    }

    public boolean isGameOver(){
        // Game ends if all tiles are played or too many consecutive passes
        return tileBag.isEmpty() && players.stream()
                                           .anyMatch(p -> p.getRack()
                                                           .isEmpty()) || consecutivePasses >= players.size() * 2;
    }

    // Getters and setters
    public String getGameId(){
        return gameId;
    }

    public GameStatus getStatus(){
        return status;
    }

    public void setStatus(GameStatus status){
        this.status = status;
    }

    public Board getBoard(){
        return board;
    }

    public List<Player> getPlayers(){
        return new ArrayList<>(players);
    }

    public String getCurrentPlayerId(){
        return currentPlayerId;
    }

    public TileBag getTileBag(){
        return tileBag;
    }

    public int getConsecutivePasses(){
        return consecutivePasses;
    }

    public void setConsecutivePasses(int passes){
        this.consecutivePasses = passes;
    }

    public boolean isFirstMoveCompleted(){
        return firstMoveCompleted;
    }

    public void setFirstMoveCompleted(boolean completed){
        this.firstMoveCompleted = completed;
    }

    public Map<String, PlayerGameData> getPlayerGameData(){
        return new HashMap<>(playerGameData);
    }
}
