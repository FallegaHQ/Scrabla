package com.softwyx.scrabla.core.validation;

import androidx.annotation.NonNull;

import com.softwyx.scrabla.core.dictionary.Dictionary;
import com.softwyx.scrabla.core.game.Board;
import com.softwyx.scrabla.core.game.BoardSquare;
import com.softwyx.scrabla.core.game.GameState;
import com.softwyx.scrabla.core.game.Player;
import com.softwyx.scrabla.core.game.Position;
import com.softwyx.scrabla.core.game.SpecialSquare;
import com.softwyx.scrabla.core.game.Tile;
import com.softwyx.scrabla.core.game.TilePlacement;
import com.softwyx.scrabla.core.moves.ExchangeTilesMove;
import com.softwyx.scrabla.core.moves.Move;
import com.softwyx.scrabla.core.moves.PassMove;
import com.softwyx.scrabla.core.moves.PlaceWordMove;

import org.jetbrains.annotations.Contract;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class StandardMoveValidator implements MoveValidator{
    private final Dictionary dictionary;

    public StandardMoveValidator(Dictionary dictionary){
        this.dictionary = dictionary;
    }

    @Override
    public ValidationResult validateMove(@NonNull Move move, GameState gameState){
        switch(move.getType()){
            case PLACE_WORD:
                return validatePlaceWordMove((PlaceWordMove) move, gameState);
            case PASS:
                return validatePassMove((PassMove) move, gameState);
            case EXCHANGE_TILES:
                return validateExchangeTilesMove((ExchangeTilesMove) move, gameState);
            default:
                return ValidationResult.invalid("Unknown move type");
        }
    }

    @NonNull
    private ValidationResult validatePlaceWordMove(@NonNull PlaceWordMove move, GameState gameState){
        List<TilePlacement> placements = move.getPlacements();
        if(placements.isEmpty()){
            return ValidationResult.invalid("No tiles placed");
        }
        // Check if player has all required tiles
        Player player = gameState.getPlayerById(move.getPlayerId());
        if(player == null){
            return ValidationResult.invalid("Player not found");
        }
        List<Tile> playerRack = new ArrayList<>(player.getRack());
        for(TilePlacement placement : placements){
            if(!playerRack.remove(placement.getTile())){
                return ValidationResult.invalid("Player doesn't have required tile: " + placement.getTile());
            }
        }
        // Validate placement positions
        for(TilePlacement placement : placements){
            if(!gameState.getBoard()
                         .isValidPosition(placement.getPosition())){
                return ValidationResult.invalid("Invalid board position: " + placement.getPosition());
            }
            if(gameState.getBoard()
                        .isOccupied(placement.getPosition())){
                return ValidationResult.invalid("Position already occupied: " + placement.getPosition());
            }
        }
        // Check if tiles are in a straight line (row or column)
        if(!areInStraightLine(placements)){
            return ValidationResult.invalid("Tiles must be placed in a straight line");
        }
        // Check if tiles are contiguous
        if(!areContiguous(placements, gameState.getBoard())){
            return ValidationResult.invalid("Tiles must be placed contiguously");
        }
        // For first move, must use center square
        if(!gameState.isFirstMoveCompleted()){
            Position centerPos = new Position(7, 7);
            boolean usesCenterSquare = placements.stream()
                                                 .anyMatch(p -> p.getPosition()
                                                                 .equals(centerPos));
            if(!usesCenterSquare){
                return ValidationResult.invalid("First move must use the center square");
            }
        }
        else{
            // Must connect to existing tiles
            if(!connectsToExistingTiles(placements, gameState.getBoard())){
                return ValidationResult.invalid("New tiles must connect to existing tiles on the board");
            }
        }
        // Validate all formed words
        ValidationResult result = validateFormedWords(placements, gameState.getBoard());
        if(!result.isValid()){
            return result;
        }
        // Calculate score
        int score = calculateScore(placements, gameState.getBoard());
        result.setCalculatedScore(score);
        return result;
    }

    @NonNull
    @Contract("_, _ -> new")
    private ValidationResult validatePassMove(PassMove move, GameState gameState){
        // Pass is always valid
        return ValidationResult.valid();
    }

    private ValidationResult validateExchangeTilesMove(@NonNull ExchangeTilesMove move, GameState gameState){
        List<Tile> tilesToExchange = move.getTilesToExchange();
        if(tilesToExchange.isEmpty()){
            return ValidationResult.invalid("No tiles selected for exchange");
        }
        // Check if there are enough tiles in the bag
        if(gameState.getTileBag()
                    .size() < tilesToExchange.size()){
            return ValidationResult.invalid("Not enough tiles in bag for exchange");
        }
        // Check if player has the tiles
        Player player = gameState.getPlayerById(move.getPlayerId());
        if(player == null){
            return ValidationResult.invalid("Player not found");
        }
        List<Tile> playerRack = new ArrayList<>(player.getRack());
        for(Tile tile : tilesToExchange){
            if(!playerRack.contains(tile)){
                return ValidationResult.invalid("Player doesn't have tile for exchange: " + tile);
            }
        }
        return ValidationResult.valid();
    }

    @Override
    public ValidationResult validateTemporaryPlacement(@NonNull TilePlacement placement, @NonNull GameState gameState){
        if(!gameState.getBoard()
                     .isValidPosition(placement.getPosition())){
            return ValidationResult.invalid("Invalid board position");
        }
        if(gameState.getBoard()
                    .isOccupied(placement.getPosition())){
            return ValidationResult.invalid("Position already occupied");
        }
        // Check if player has the tile
        Player currentPlayer = gameState.getCurrentPlayer();
        if(currentPlayer != null && !currentPlayer.getRack()
                                                  .contains(placement.getTile())){
            return ValidationResult.invalid("Player doesn't have this tile");
        }
        return ValidationResult.valid();
    }

    private boolean areInStraightLine(@NonNull List<TilePlacement> placements){
        if(placements.size() <= 1){
            return true;
        }
        // Check if all in same row or all in same column
        Position first = placements.get(0)
                                   .getPosition();
        boolean sameRow = placements.stream()
                                    .allMatch(p -> p.getPosition()
                                                    .getRow() == first.getRow());
        boolean sameCol = placements.stream()
                                    .allMatch(p -> p.getPosition()
                                                    .getCol() == first.getCol());
        return sameRow || sameCol;
    }

    private boolean areContiguous(@NonNull List<TilePlacement> placements, Board board){
        if(placements.size() <= 1){
            return true;
        }
        // Sort placements by position
        List<Position> positions = placements.stream()
                                             .map(TilePlacement::getPosition)
                                             .sorted((p1, p2) -> {
                                                 if(p1.getRow() != p2.getRow()){
                                                     return Integer.compare(p1.getRow(), p2.getRow());
                                                 }
                                                 return Integer.compare(p1.getCol(), p2.getCol());
                                             })
                                             .collect(Collectors.toList());
        // Check for gaps, considering existing tiles on board
        Position first = positions.get(0);
        boolean isHorizontal = positions.stream()
                                        .allMatch(p -> p.getRow() == first.getRow());
        if(isHorizontal){
            for(int i = 1; i < positions.size(); i++){
                Position prev = positions.get(i - 1);
                Position curr = positions.get(i);
                // Check if there are any gaps not filled by existing tiles
                for(int col = prev.getCol() + 1; col < curr.getCol(); col++){
                    if(!board.isOccupied(new Position(prev.getRow(), col))){
                        return false;
                    }
                }
            }
        }
        else{
            // Vertical placement
            for(int i = 1; i < positions.size(); i++){
                Position prev = positions.get(i - 1);
                Position curr = positions.get(i);
                for(int row = prev.getRow() + 1; row < curr.getRow(); row++){
                    if(!board.isOccupied(new Position(row, prev.getCol()))){
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private boolean connectsToExistingTiles(@NonNull List<TilePlacement> placements, Board board){
        for(TilePlacement placement : placements){
            Position pos = placement.getPosition();
            int      row = pos.getRow();
            int      col = pos.getCol();
            // Check adjacent positions
            Position[] adjacent = {
                new Position(row - 1, col),
                new Position(row + 1, col),
                new Position(row, col - 1),
                new Position(row, col + 1)
            };
            for(Position adjPos : adjacent){
                if(board.isValidPosition(adjPos) && board.isOccupied(adjPos)){
                    return true;
                }
            }
        }
        return false;
    }

    private ValidationResult validateFormedWords(List<TilePlacement> placements, Board board){
        // Create a temporary copy of the board with new placements
        Set<String>      formedWords = findFormedWords(placements, board);
        ValidationResult result      = ValidationResult.valid();
        for(String word : formedWords){
            if(!dictionary.isValidWord(word)){
                return ValidationResult.invalid("Invalid word: " + word);
            }
            result.addFormedWord(word);
        }
        return result;
    }

    @NonNull
    private Set<String> findFormedWords(@NonNull List<TilePlacement> placements, Board board){
        Set<String> words = new HashSet<>();
        // For each placement, find words formed horizontally and vertically
        for(TilePlacement placement : placements){
            Position pos = placement.getPosition();
            // Find horizontal word
            String horizontalWord = findWordAt(pos, true, placements, board);
            if(horizontalWord.length() > 1){
                words.add(horizontalWord.toLowerCase());
            }
            // Find vertical word
            String verticalWord = findWordAt(pos, false, placements, board);
            if(verticalWord.length() > 1){
                words.add(verticalWord.toLowerCase());
            }
        }
        return words;
    }

    @NonNull
    private String findWordAt(@NonNull Position startPos, boolean horizontal, List<TilePlacement> placements, Board board){
        StringBuilder word = new StringBuilder();
        int           row  = startPos.getRow();
        int           col  = startPos.getCol();
        // Find start of word
        while(horizontal ? col > 0 : row > 0){
            Position checkPos = new Position(horizontal ? row : row - 1, horizontal ? col - 1 : col);
            if(!hasLetterAt(checkPos, placements, board)){
                break;
            }
            if(horizontal){
                col--;
            }
            else{
                row--;
            }
        }
        // Build word from start
        Position currentPos = new Position(row, col);
        while(currentPos.getRow() < Board.getBoardSize() && currentPos.getCol() < Board.getBoardSize()){
            char letter = getLetterAt(currentPos, placements, board);
            if(letter == 0){
                break;
            }
            word.append(letter);
            currentPos = new Position(horizontal ? row : row + 1, horizontal ? col + 1 : col);
            row        = currentPos.getRow();
            col        = currentPos.getCol();
        }
        return word.toString();
    }

    private boolean hasLetterAt(Position pos, List<TilePlacement> placements, Board board){
        return getLetterAt(pos, placements, board) != 0;
    }

    private char getLetterAt(Position pos, @NonNull List<TilePlacement> placements, Board board){
        // Check new placements first
        for(TilePlacement placement : placements){
            if(placement.getPosition()
                        .equals(pos)){
                return placement.getTile()
                                .getDisplayLetter();
            }
        }
        // Check existing board
        Tile existingTile = board.getTileAt(pos);
        if(existingTile != null){
            return existingTile.getDisplayLetter();
        }
        return 0; // No letter
    }

    private int calculateScore(List<TilePlacement> placements, Board board){
        int         totalScore  = 0;
        Set<String> formedWords = findFormedWords(placements, board);
        for(String word : formedWords){
            int wordScore = calculateWordScore(word, placements, board);
            totalScore += wordScore;
        }
        // Bonus for using all 7 tiles
        if(placements.size() == 7){
            totalScore += 50;
        }
        return totalScore;
    }

    private int calculateWordScore(String word, List<TilePlacement> placements, Board board){
        int letterScore    = 0;
        int wordMultiplier = 1;
        // Find the positions that form this word
        Set<Position> wordPositions = findWordPositions(word, placements, board);
        for(Position pos : wordPositions){
            Tile tile = getTileAtPosition(pos, placements, board);
            if(tile != null){
                int tilePoints = tile.getPoints();
                // Apply letter multipliers only for newly placed tiles
                boolean isNewPlacement = placements.stream()
                                                   .anyMatch(p -> p.getPosition()
                                                                   .equals(pos));
                if(isNewPlacement){
                    BoardSquare square = board.getSquare(pos);
                    if(square != null){
                        SpecialSquare special = square.getSpecialSquare();
                        tilePoints *= special.getLetterMultiplier();
                        wordMultiplier *= special.getWordMultiplier();
                    }
                }
                letterScore += tilePoints;
            }
        }
        return letterScore * wordMultiplier;
    }

    @NonNull
    private Set<Position> findWordPositions(String word, @NonNull List<TilePlacement> placements, Board board){
        // Simplified implementation - in a real game, this would need to be more sophisticated
        Set<Position> positions = new HashSet<>();
        for(TilePlacement placement : placements){
            // Find words that include this placement
            Position pos            = placement.getPosition();
            String   horizontalWord = findWordAt(pos, true, placements, board);
            String   verticalWord   = findWordAt(pos, false, placements, board);
            if(word.equals(horizontalWord.toLowerCase()) || word.equals(verticalWord.toLowerCase())){
                positions.add(pos);
            }
        }
        return positions;
    }

    private Tile getTileAtPosition(Position pos, @NonNull List<TilePlacement> placements, Board board){
        // Check new placements first
        for(TilePlacement placement : placements){
            if(placement.getPosition()
                        .equals(pos)){
                return placement.getTile();
            }
        }
        // Check existing board
        return board.getTileAt(pos);
    }
}
