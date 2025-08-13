package com.softwyx.scrabla.ui.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.softwyx.scrabla.R;
import com.softwyx.scrabla.core.dictionary.Dictionary;
import com.softwyx.scrabla.core.dictionary.DictionaryFactory;
import com.softwyx.scrabla.core.engine.ScrabbleGameEngine;
import com.softwyx.scrabla.core.game.Board;
import com.softwyx.scrabla.core.game.GameResult;
import com.softwyx.scrabla.core.game.GameState;
import com.softwyx.scrabla.core.game.Player;
import com.softwyx.scrabla.core.game.Position;
import com.softwyx.scrabla.core.game.Tile;
import com.softwyx.scrabla.core.game.TilePlacement;
import com.softwyx.scrabla.core.moves.ExchangeTilesMove;
import com.softwyx.scrabla.core.moves.PassMove;
import com.softwyx.scrabla.core.validation.ValidationResult;
import com.softwyx.scrabla.network.android.AndroidClientNetworkManager;
import com.softwyx.scrabla.network.android.AndroidHostNetworkManager;
import com.softwyx.scrabla.ui.interfaces.BlankTileCallback;
import com.softwyx.scrabla.ui.interfaces.GameUICallback;
import com.softwyx.scrabla.ui.views.PlayerRackView;
import com.softwyx.scrabla.ui.views.ScrabbleBoardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ScrabbleGameActivity extends Activity implements GameUICallback, ScrabbleBoardView.BoardInteractionListener, PlayerRackView.RackInteractionListener{

    private static final String TAG = "ScrabbleGameActivity";
    // Game State
    private final List<Tile> selectedTilesForExchange = new ArrayList<>();
    // UI Components
    private ScrabbleBoardView boardView;
    private PlayerRackView    rackView;
    private TextView          currentPlayerText;
    private TextView          scoreText;
    private TextView          bagCountText;
    private Button            commitMoveButton;
    private Button            clearMoveButton;
    private Button            passButton;
    private Button            exchangeTilesButton;
    private LinearLayout      playersLayout;
    // Game Components
    private ScrabbleGameEngine          gameEngine;
    private String                      playerId;
    private AndroidHostNetworkManager   hostNetworkManager;
    private AndroidClientNetworkManager clientNetworkManager;
    private       boolean    isExchangeMode           = false;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scrabble_game);
        initializeUI();
        initializeGame();
    }

    private void initializeUI(){
        boardView           = findViewById(R.id.board_view);
        rackView            = findViewById(R.id.rack_view);
        currentPlayerText   = findViewById(R.id.current_player_text);
        scoreText           = findViewById(R.id.score_text);
        bagCountText        = findViewById(R.id.bag_count_text);
        commitMoveButton    = findViewById(R.id.commit_move_button);
        clearMoveButton     = findViewById(R.id.clear_move_button);
        passButton          = findViewById(R.id.pass_button);
        exchangeTilesButton = findViewById(R.id.exchange_tiles_button);
        playersLayout       = findViewById(R.id.players_layout);
        // Set listeners
        boardView.setListener(this);
        rackView.setListener(this);
        commitMoveButton.setOnClickListener(v -> commitMove());
        clearMoveButton.setOnClickListener(v -> clearTemporaryMove());
        passButton.setOnClickListener(v -> passMove());
        exchangeTilesButton.setOnClickListener(v -> toggleExchangeMode());
    }

    private void initializeGame(){
        Intent intent = getIntent();
        boolean isHost = intent.getBooleanExtra("IS_HOST", false);
        playerId = intent.getStringExtra("PLAYER_ID");
        if(isHost){
            setupHostGame();
        }
        else{
            setupClientGame();
        }
    }

    private void setupHostGame(){
        try{
            // Create dictionary (you would load from assets)
            Dictionary dictionary = DictionaryFactory.createAssetTextFileDictionary(ScrabbleGameActivity.this,"dictionary.txt");
            // Create game engine
            gameEngine = new ScrabbleGameEngine("GAME_" + System.currentTimeMillis(), dictionary, true);
            gameEngine.setUICallback(this);
            // Setup network
            hostNetworkManager = new AndroidHostNetworkManager();
            gameEngine.setNetworkManager(hostNetworkManager);
            // Add host as first player
            Player hostPlayer = new Player(playerId, "Host");
            gameEngine.addPlayer(hostPlayer);
            // Start game
            gameEngine.startGame();
            // Show server info
            showServerInfo();

        }
        catch(Exception e){
            Log.e(TAG, "Failed to setup host game", e);
            showError("Failed to start host game: " + e.getMessage());
            finish();
        }
    }

    private void setupClientGame(){
        try{
            String hostIP   = getIntent().getStringExtra("HOST_IP");
            int    hostPort = getIntent().getIntExtra("HOST_PORT", AndroidHostNetworkManager.getDefaultPort());
            // Create dictionary
            Dictionary dictionary = DictionaryFactory.createTextFileDictionary("dictionary.txt");
            // Create game engine
            gameEngine = new ScrabbleGameEngine("CLIENT_GAME", dictionary, false);
            gameEngine.setUICallback(this);
            // Setup network
            clientNetworkManager = new AndroidClientNetworkManager(playerId);
            if(clientNetworkManager.connectToHost(hostIP, hostPort)){
                gameEngine.setNetworkManager(clientNetworkManager);
                // Add self as player (will be synchronized with host)
                Player clientPlayer = new Player(playerId, "Player");
                gameEngine.addPlayer(clientPlayer);
                showMessage("Connected to game!");
            }
            else{
                showError("Failed to connect to host");
                finish();
            }

        }
        catch(Exception e){
            Log.e(TAG, "Failed to setup client game", e);
            showError("Failed to join game: " + e.getMessage());
            finish();
        }
    }

    private void showServerInfo(){
        if(hostNetworkManager != null){
            String              serverIP = hostNetworkManager.getServerIP(this);
            int                 port     = AndroidHostNetworkManager.getDefaultPort();
            AlertDialog.Builder builder  = new AlertDialog.Builder(this);
            builder.setTitle("Game Started")
                   .setMessage("Server IP: " + serverIP + "\nPort: " + port +
                               "\nShare this information with other players to join the game.")
                   .setPositiveButton("OK", null)
                   .show();
        }
    }

    // GameUICallback implementation
    @Override
    public void onGameStateChanged(GameState gameState){
        runOnUiThread(() -> {
            updateBoard(gameState.getBoard());
            updatePlayerInfo(gameState);
            updateBagCount(gameState.getTileBag()
                                    .size());
            updateCurrentPlayer(gameState.getCurrentPlayerId());
        });
    }

    @Override
    public void onPlayerTurnChanged(String playerId){
        runOnUiThread(() -> {
            updateCurrentPlayer(playerId);
            updateButtonStates();
        });
    }

    @Override
    public void onMoveValidated(ValidationResult result){
        runOnUiThread(() -> {
            if(result.isValid()){
                showMessage("Valid move! Score: " + result.getCalculatedScore());
            }
            else{
                showError("Invalid move: " + result.getErrorMessage());
            }
        });
    }

    @Override
    public void onPlayerScoreUpdated(String playerId, int newScore){
        runOnUiThread(this::updatePlayerScores);
    }

    @Override
    public void onTileDrawn(String playerId, List<Tile> tiles){
        runOnUiThread(() -> {
            if(playerId.equals(this.playerId)){
                updatePlayerRack();
            }
        });
    }

    @Override
    public void onGameEnded(GameResult result){
        runOnUiThread(() -> showGameEndDialog(result));
    }

    @Override
    public void onPlayerConnected(Player player){
        runOnUiThread(() -> {
            showMessage(player.getName() + " joined the game");
            updatePlayersList();
        });
    }

    @Override
    public void onPlayerDisconnected(String playerId){
        runOnUiThread(() -> {
            showMessage("Player disconnected");
            updatePlayersList();
        });
    }

    @Override
    public void onBlankTileRequested(Position position, BlankTileCallback callback){
        runOnUiThread(() -> showBlankTileDialog(position, callback));
    }

    // BoardInteractionListener implementation
    @Override
    public void onTilePlaced(Position position, Tile tile){
        if(gameEngine != null){
            TilePlacement placement = new TilePlacement(tile, position, true);
            gameEngine.placeTemporaryTile(placement);
        }
    }

    @Override
    public void onTileRemoved(Position position){
        if(gameEngine != null){
            gameEngine.removeTemporaryTile(position);
        }
    }

    @Override
    public void onTileSelected(Position position){
        // Handle tile selection on board
    }

    @Override
    public boolean canPlaceTile(Position position, Tile tile){
        if(gameEngine == null){
            return false;
        }
        // Check if it's current player's turn
        GameState gameState = gameEngine.getGameState();
        if(!playerId.equals(gameState.getCurrentPlayerId())){
            return false;
        }
        TilePlacement    placement = new TilePlacement(tile, position, true);
        ValidationResult result    = gameEngine.validateTemporaryPlacement(placement);
        return result.isValid();
    }

    // RackInteractionListener implementation
    @Override
    public void onTileSelected(Tile tile, int position){
        if(isExchangeMode){
            toggleTileForExchange(tile);
        }
        else{
            // Start drag from rack
            boardView.addTileForDrag(tile);
        }
    }

    @Override
    public void onTileDragStarted(Tile tile){
        if(!isExchangeMode){
            boardView.addTileForDrag(tile);
        }
    }

    // UI Update Methods
    private void updateBoard(Board board){
        if(boardView != null){
            boardView.setBoard(board);
        }
    }

    private void updatePlayerInfo(GameState gameState){
        updatePlayerRack();
        updatePlayerScores();
    }

    private void updatePlayerRack(){
        if(gameEngine != null && rackView != null){
            Player currentPlayer = gameEngine.getGameState()
                                             .getPlayerById(playerId);
            if(currentPlayer != null){
                rackView.setTiles(currentPlayer.getRack());
            }
        }
    }

    private void updatePlayerScores(){
        if(gameEngine != null && scoreText != null){
            GameState     gameState = gameEngine.getGameState();
            StringBuilder scores    = new StringBuilder();
            for(Player player : gameState.getPlayers()){
                if(scores.length() > 0){
                    scores.append(" | ");
                }
                scores.append(player.getName())
                      .append(": ")
                      .append(player.getScore());
            }
            scoreText.setText(scores.toString());
        }
    }

    private void updateBagCount(int count){
        if(bagCountText != null){
            bagCountText.setText("Tiles remaining: " + count);
        }
    }

    private void updateCurrentPlayer(String currentPlayerId){
        if(currentPlayerText != null && gameEngine != null){
            Player currentPlayer = gameEngine.getGameState()
                                             .getPlayerById(currentPlayerId);
            if(currentPlayer != null){
                String text = "Current player: " + currentPlayer.getName();
                if(currentPlayerId.equals(playerId)){
                    text += " (Your turn)";
                }
                currentPlayerText.setText(text);
            }
        }
        updateButtonStates();
    }

    private void updateButtonStates(){
        if(gameEngine == null){
            return;
        }
        boolean isMyTurn = playerId.equals(gameEngine.getGameState()
                                                     .getCurrentPlayerId());
        boolean hasTemporaryTiles = !gameEngine.getGameState()
                                               .getBoard()
                                               .getTemporaryPlacements()
                                               .isEmpty();
        commitMoveButton.setEnabled(isMyTurn && hasTemporaryTiles);
        clearMoveButton.setEnabled(isMyTurn && hasTemporaryTiles);
        passButton.setEnabled(isMyTurn && !isExchangeMode);
        exchangeTilesButton.setEnabled(isMyTurn);
    }

    private void updatePlayersList(){
        if(playersLayout != null && gameEngine != null){
            playersLayout.removeAllViews();
            for(Player player : gameEngine.getGameState()
                                          .getPlayers()){
                TextView playerView = new TextView(this);
                String   status     = player.isConnected() ? "Online" : "Offline";
                playerView.setText(player.getName() + " - " + player.getScore() + " (" + status + ")");
                playersLayout.addView(playerView);
            }
        }
    }

    // Game Action Methods
    private void commitMove(){
        if(gameEngine != null){
            gameEngine.commitTemporaryPlacements();
        }
    }

    private void clearTemporaryMove(){
        if(gameEngine != null){
            gameEngine.clearTemporaryPlacements();
            boardView.clearTemporaryTiles();
        }
    }

    private void passMove(){
        if(gameEngine != null){
            PassMove passMove = new PassMove(playerId);
            gameEngine.executeMove(passMove);
        }
    }

    private void toggleExchangeMode(){
        isExchangeMode = !isExchangeMode;
        selectedTilesForExchange.clear();
        if(isExchangeMode){
            exchangeTilesButton.setText("Exchange Selected");
            showMessage("Select tiles to exchange, then press Exchange Selected");
        }
        else{
            exchangeTilesButton.setText("Exchange Tiles");
        }
        updateButtonStates();
    }

    private void toggleTileForExchange(Tile tile){
        if(selectedTilesForExchange.contains(tile)){
            selectedTilesForExchange.remove(tile);
        }
        else{
            selectedTilesForExchange.add(tile);
        }
        if(isExchangeMode && !selectedTilesForExchange.isEmpty()){
            // Execute exchange
            ExchangeTilesMove exchangeMove = new ExchangeTilesMove(playerId, selectedTilesForExchange);
            if(gameEngine != null){
                gameEngine.executeMove(exchangeMove);
            }
            toggleExchangeMode(); // Exit exchange mode
        }
    }

    // Dialog Methods
    private void showBlankTileDialog(Position position, BlankTileCallback callback){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose letter for blank tile");
        String[] letters = new String[26];
        for(int i = 0; i < 26; i++){
            letters[i] = String.valueOf((char) ('A' + i));
        }
        builder.setItems(
            letters, (dialog, which) -> {
                char selectedLetter = (char) ('A' + which);
                callback.onLetterSelected(selectedLetter);
            }
        );
        builder.setNegativeButton("Cancel", (dialog, which) -> callback.onCancelled());
        builder.show();
    }

    private void showGameEndDialog(@NonNull GameResult result){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Game Ended");
        StringBuilder message = new StringBuilder();
        message.append("Winner: ")
               .append(result.getWinnerName())
               .append("\n\n");
        message.append("Final Scores:\n");
        for(Map.Entry<String, Integer> entry : result.getFinalScores()
                                                     .entrySet()){
            Player player = gameEngine.getGameState()
                                      .getPlayerById(entry.getKey());
            String playerName = player != null ? player.getName() : entry.getKey();
            message.append(playerName)
                   .append(": ")
                   .append(entry.getValue())
                   .append("\n");
        }
        message.append("\nReason: ")
               .append(result.getEndReason());
        builder.setMessage(message.toString());
        builder.setPositiveButton("OK", (dialog, which) -> finish());
        builder.setCancelable(false);
        builder.show();
    }

    @Override
    public void showError(String error){
        runOnUiThread(() -> Toast.makeText(this, error, Toast.LENGTH_SHORT)
                                 .show());
    }

    @Override
    public void showMessage(String message){
        runOnUiThread(() -> Toast.makeText(this, message, Toast.LENGTH_SHORT)
                                 .show());
    }

    @Override
    protected void onDestroy(){
        super.onDestroy();
        if(gameEngine != null){
            gameEngine.stopGame();
        }
        if(hostNetworkManager != null){
            hostNetworkManager.stop();
        }
        if(clientNetworkManager != null){
            clientNetworkManager.disconnect();
        }
    }
}
