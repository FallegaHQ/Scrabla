package com.softwyx.scrabla.core.engine;

import androidx.annotation.NonNull;

import com.softwyx.scrabla.core.dictionary.Dictionary;
import com.softwyx.scrabla.core.dictionary.DictionaryLoadException;
import com.softwyx.scrabla.core.game.GameEndReason;
import com.softwyx.scrabla.core.game.GameResult;
import com.softwyx.scrabla.core.game.GameState;
import com.softwyx.scrabla.core.game.Player;
import com.softwyx.scrabla.core.game.PlayerGameData;
import com.softwyx.scrabla.core.game.Position;
import com.softwyx.scrabla.core.game.Tile;
import com.softwyx.scrabla.core.game.TilePlacement;
import com.softwyx.scrabla.core.moves.ExchangeTilesMove;
import com.softwyx.scrabla.core.moves.Move;
import com.softwyx.scrabla.core.moves.PassMove;
import com.softwyx.scrabla.core.moves.PlaceWordMove;
import com.softwyx.scrabla.core.validation.MoveValidator;
import com.softwyx.scrabla.core.validation.StandardMoveValidator;
import com.softwyx.scrabla.core.validation.ValidationResult;
import com.softwyx.scrabla.network.NetworkListener;
import com.softwyx.scrabla.network.managers.HostNetworkManager;
import com.softwyx.scrabla.network.managers.NetworkManager;
import com.softwyx.scrabla.network.messages.BlankTileSelectionMessage;
import com.softwyx.scrabla.network.messages.GameStateUpdateMessage;
import com.softwyx.scrabla.network.messages.HeartbeatResponseMessage;
import com.softwyx.scrabla.network.messages.MoveMessage;
import com.softwyx.scrabla.network.messages.NetworkMessage;
import com.softwyx.scrabla.ui.interfaces.BlankTileCallback;
import com.softwyx.scrabla.ui.interfaces.GameUICallback;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScrabbleGameEngine implements NetworkListener{
    private final Map<String, Player> disconnectedPlayers;
    private final boolean       isHost;
    private final GameState     gameState;
    private final MoveValidator moveValidator;
    private       NetworkManager networkManager;
    private       GameUICallback uiCallback;
    private final Dictionary     dictionary;

    public ScrabbleGameEngine(String gameId, Dictionary dictionary, boolean isHost){
        this.gameState           = new GameState(gameId);
        this.dictionary          = dictionary;
        this.moveValidator       = new StandardMoveValidator(dictionary);
        this.disconnectedPlayers = new HashMap<>();
        this.isHost              = isHost;
        if(isHost){
            this.networkManager = new HostNetworkManager(10, 30); // 10s heartbeat, 30s timeout
        }
        if(networkManager != null){
            networkManager.addListener(this);
        }
    }

    public void setNetworkManager(NetworkManager networkManager){
        if(this.networkManager != null){
            this.networkManager.removeListener(this);
        }
        this.networkManager = networkManager;
        if(networkManager != null){
            networkManager.addListener(this);
        }
    }

    public void setUICallback(GameUICallback callback){
        this.uiCallback = callback;
    }

    public void startGame(){
        try{
            dictionary.loadDictionary();
            gameState.startGame();
            if(networkManager != null){
                networkManager.start();
            }
            notifyGameStateChanged();

        }
        catch(DictionaryLoadException e){
            if(uiCallback != null){
                uiCallback.onGameStateChanged(gameState);
            }
            throw new RuntimeException("Failed to start game: " + e.getMessage(), e);
        }
    }

    public void stopGame(){
        if(networkManager != null){
            networkManager.stop();
        }
    }

    public ValidationResult validateMove(Move move){
        return moveValidator.validateMove(move, gameState);
    }

    public ValidationResult validateTemporaryPlacement(TilePlacement placement){
        return moveValidator.validateTemporaryPlacement(placement, gameState);
    }

    public boolean executeMove(Move move){
        ValidationResult validation = validateMove(move);
        if(!validation.isValid()){
            if(uiCallback != null){
                uiCallback.onMoveValidated(validation);
            }
            return false;
        }
        switch(move.getType()){
            case PLACE_WORD:
                return executePlaceWordMove((PlaceWordMove) move, validation);
            case PASS:
                return executePassMove((PassMove) move);
            case EXCHANGE_TILES:
                return executeExchangeTilesMove((ExchangeTilesMove) move);
            default:
                return false;
        }
    }

    private boolean executePlaceWordMove(@NonNull PlaceWordMove move, ValidationResult validation){
        Player player = gameState.getPlayerById(move.getPlayerId());
        if(player == null){
            return false;
        }
        // Remove tiles from player's rack
        for(TilePlacement placement : move.getPlacements()){
            player.removeTileFromRack(placement.getTile());
        }
        // Place tiles on board
        for(TilePlacement placement : move.getPlacements()){
            gameState.getBoard()
                     .placeTemporaryTile(placement);
        }
        gameState.getBoard()
                 .commitTemporaryPlacements();
        // Add score
        player.addScore(validation.getCalculatedScore());
        // Draw new tiles
        List<Tile> newTiles = gameState.getTileBag()
                                       .drawTiles(move.getPlacements()
                                                      .size());
        for(Tile tile : newTiles){
            player.addTileToRack(tile);
        }
        // Mark first move as completed
        if(!gameState.isFirstMoveCompleted()){
            gameState.setFirstMoveCompleted(true);
        }
        // Reset consecutive passes
        gameState.setConsecutivePasses(0);
        // Next player
        gameState.nextPlayer();
        // Update player activity
        PlayerGameData playerData = gameState.getPlayerGameData()
                                             .get(move.getPlayerId());
        if(playerData != null){
            playerData.updateActivity();
        }
        notifyGameStateChanged();
        notifyPlayerScoreUpdated(player.getId(), player.getScore());
        notifyPlayerTurnChanged(gameState.getCurrentPlayerId());
        // Check if game is over
        if(gameState.isGameOver()){
            endGame(GameEndReason.ALL_TILES_PLAYED);
        }
        return true;
    }

    private boolean executePassMove(@NonNull PassMove move){
        gameState.setConsecutivePasses(gameState.getConsecutivePasses() + 1);
        gameState.nextPlayer();
        // Update player activity
        PlayerGameData playerData = gameState.getPlayerGameData()
                                             .get(move.getPlayerId());
        if(playerData != null){
            playerData.updateActivity();
        }
        notifyGameStateChanged();
        notifyPlayerTurnChanged(gameState.getCurrentPlayerId());
        // Check if game is over due to consecutive passes
        if(gameState.isGameOver()){
            endGame(GameEndReason.CONSECUTIVE_PASSES);
        }
        return true;
    }

    private boolean executeExchangeTilesMove(@NonNull ExchangeTilesMove move){
        Player player = gameState.getPlayerById(move.getPlayerId());
        if(player == null){
            return false;
        }
        List<Tile> tilesToExchange = move.getTilesToExchange();
        // Remove tiles from player's rack
        for(Tile tile : tilesToExchange){
            player.removeTileFromRack(tile);
        }
        // Return tiles to bag
        gameState.getTileBag()
                 .returnTiles(tilesToExchange);
        // Draw new tiles
        List<Tile> newTiles = gameState.getTileBag()
                                       .drawTiles(tilesToExchange.size());
        for(Tile tile : newTiles){
            player.addTileToRack(tile);
        }
        // Next player
        gameState.nextPlayer();
        // Update player activity
        PlayerGameData playerData = gameState.getPlayerGameData()
                                             .get(move.getPlayerId());
        if(playerData != null){
            playerData.updateActivity();
        }
        notifyGameStateChanged();
        notifyPlayerTurnChanged(gameState.getCurrentPlayerId());
        return true;
    }

    public void placeTemporaryTile(TilePlacement placement){
        ValidationResult result = validateTemporaryPlacement(placement);
        if(result.isValid()){
            gameState.getBoard()
                     .placeTemporaryTile(placement);
            // Handle blank tiles
            if(placement.getTile()
                        .isBlank()){
                if(uiCallback != null){
                    uiCallback.onBlankTileRequested(
                        placement.getPosition(), new BlankTileCallback(){
                            @Override
                            public void onLetterSelected(char letter){
                                placement.getTile()
                                         .setChosenLetter(letter);
                                notifyGameStateChanged();
                            }

                            @Override
                            public void onCancelled(){
                                gameState.getBoard()
                                         .removeTemporaryTile(placement.getPosition());
                                notifyGameStateChanged();
                            }
                        }
                    );
                }
            }
            notifyGameStateChanged();
        }
        if(uiCallback != null){
            uiCallback.onMoveValidated(result);
        }
    }

    public void removeTemporaryTile(Position position){
        gameState.getBoard()
                 .removeTemporaryTile(position);
        notifyGameStateChanged();
    }

    public void clearTemporaryPlacements(){
        gameState.getBoard()
                 .clearTemporaryPlacements();
        notifyGameStateChanged();
    }

    public void commitTemporaryPlacements(){
        List<TilePlacement> placements = gameState.getBoard()
                                                  .getTemporaryPlacements();
        if(!placements.isEmpty()){
            // Create and execute a place word move
            String        formedWord = ""; // This would be calculated based on placements
            PlaceWordMove move       = new PlaceWordMove(gameState.getCurrentPlayerId(), placements, formedWord);
            executeMove(move);
        }
    }

    public void addPlayer(Player player){
        gameState.addPlayer(player);
        notifyGameStateChanged();
        if(uiCallback != null){
            uiCallback.onPlayerConnected(player);
        }
        // Broadcast player joined if hosting
        if(isHost && networkManager != null){
            // Send game state update to all players
            GameStateUpdateMessage message = new GameStateUpdateMessage("HOST", gameState);
            networkManager.broadcastMessage(message);
        }
    }

    public void reconnectPlayer(String playerId){
        Player disconnectedPlayer = disconnectedPlayers.remove(playerId);
        if(disconnectedPlayer != null){
            disconnectedPlayer.setConnected(true);
            disconnectedPlayer.updateHeartbeat();
            // Update player in game state
            Player existingPlayer = gameState.getPlayerById(playerId);
            if(existingPlayer != null){
                existingPlayer.setConnected(true);
                existingPlayer.updateHeartbeat();
            }
            // Mark as reconnected
            PlayerGameData playerData = gameState.getPlayerGameData()
                                                 .get(playerId);
            if(playerData != null){
                playerData.setHasReconnected(true);
            }
            if(uiCallback != null){
                uiCallback.onPlayerConnected(disconnectedPlayer);
            }
            notifyGameStateChanged();
        }
    }

    private void endGame(GameEndReason reason){
        gameState.setStatus(GameStatus.ENDED);
        // Calculate final scores
        Map<String, Integer> finalScores  = new HashMap<>();
        String               winnerId     = null;
        String               winnerName   = null;
        int                  highestScore = Integer.MIN_VALUE;
        for(Player player : gameState.getPlayers()){
            int finalScore = player.getScore();
            // Subtract points for remaining tiles
            for(Tile tile : player.getRack()){
                finalScore -= tile.getPoints();
            }
            finalScores.put(player.getId(), finalScore);
            if(finalScore > highestScore){
                highestScore = finalScore;
                winnerId     = player.getId();
                winnerName   = player.getName();
            }
        }
        GameResult result = new GameResult(finalScores, winnerId, winnerName, reason);
        if(uiCallback != null){
            uiCallback.onGameEnded(result);
        }
        // Broadcast game end if hosting
        if(isHost && networkManager != null){
            GameStateUpdateMessage message = new GameStateUpdateMessage("HOST", gameState);
            networkManager.broadcastMessage(message);
        }
    }

    // Network listener implementation
    @Override
    public void onMessageReceived(@NonNull NetworkMessage message){
        switch(message.getType()){
            case MOVE:
                handleMoveMessage((MoveMessage) message);
                break;
            case BLANK_TILE_SELECTION:
                handleBlankTileSelection((BlankTileSelectionMessage) message);
                break;
            case HEARTBEAT_RESPONSE:
                handleHeartbeatResponse((HeartbeatResponseMessage) message);
                break;
            default:
                break;
        }
    }

    @Override
    public void onPlayerConnected(String playerId){
        // Handle player connection
        if(isHost){
            // Check if this is a reconnection
            if(disconnectedPlayers.containsKey(playerId)){
                reconnectPlayer(playerId);
            }
        }
    }

    @Override
    public void onPlayerDisconnected(String playerId){
        Player player = gameState.getPlayerById(playerId);
        if(player != null){
            player.setConnected(false);
            disconnectedPlayers.put(playerId, player);
            if(uiCallback != null){
                uiCallback.onPlayerDisconnected(playerId);
            }
            // If it's the current player's turn, pass automatically after timeout
            if(playerId.equals(gameState.getCurrentPlayerId())){
                if(isHost){
                    // Auto-pass for disconnected player
                    PassMove autoPass = new PassMove(playerId);
                    executeMove(autoPass);
                }
            }
        }
    }

    @Override
    public void onNetworkError(String error){
        if(uiCallback != null){
            uiCallback.showError(error);
        }
    }

    private void handleMoveMessage(MoveMessage message){
        if(isHost){
            // Validate and execute the move
            boolean success = executeMove(message.getMove());
            if(success){
                // Broadcast updated game state to all players
                GameStateUpdateMessage update = new GameStateUpdateMessage("HOST", gameState);
                networkManager.broadcastMessage(update);
            }
        }
    }

    private void handleBlankTileSelection(BlankTileSelectionMessage message){
        // Find the blank tile at the specified position and set its chosen letter
        List<TilePlacement> temporaryPlacements = gameState.getBoard()
                                                           .getTemporaryPlacements();
        for(TilePlacement placement : temporaryPlacements){
            if(placement.getPosition()
                        .equals(message.getPosition()) && placement.getTile()
                                                                   .isBlank()){
                placement.getTile()
                         .setChosenLetter(message.getSelectedLetter());
                notifyGameStateChanged();
                break;
            }
        }
    }

    private void handleHeartbeatResponse(@NonNull HeartbeatResponseMessage message){
        Player player = gameState.getPlayerById(message.getFromPlayerId());
        if(player != null){
            player.updateHeartbeat();
        }
    }

    // Notification methods
    private void notifyGameStateChanged(){
        if(uiCallback != null){
            uiCallback.onGameStateChanged(gameState);
        }
    }

    private void notifyPlayerTurnChanged(String playerId){
        if(uiCallback != null){
            uiCallback.onPlayerTurnChanged(playerId);
        }
    }

    private void notifyPlayerScoreUpdated(String playerId, int newScore){
        if(uiCallback != null){
            uiCallback.onPlayerScoreUpdated(playerId, newScore);
        }
    }

    // Getters for external access
    public GameState getGameState(){
        return gameState;
    }

    public Dictionary getDictionary(){
        return dictionary;
    }

    public boolean isHost(){
        return isHost;
    }
}
