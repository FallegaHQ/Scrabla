package com.softwyx.scrabla.core.game;

import androidx.annotation.NonNull;

import com.google.gson.annotations.Expose;

import java.util.ArrayList;
import java.util.List;

public class Board{
    private static final int                 BOARD_SIZE = 15;
    @Expose
    private final        BoardSquare[][]     squares;
    @Expose
    private final        List<TilePlacement> temporaryPlacements;

    public Board(){
        squares             = new BoardSquare[BOARD_SIZE][BOARD_SIZE];
        temporaryPlacements = new ArrayList<>();
        initializeBoard();
    }

    public static int getBoardSize(){
        return BOARD_SIZE;
    }

    private void initializeBoard(){
        // Initialize with normal squares
        for(int row = 0; row < BOARD_SIZE; row++){
            for(int col = 0; col < BOARD_SIZE; col++){
                squares[row][col] = new BoardSquare(SpecialSquare.NORMAL);
            }
        }
        // Set special squares (simplified pattern)
        squares[7][7] = new BoardSquare(SpecialSquare.CENTER); // Center star
        // Triple Word squares
        int[][] tripleWord = {
            {
                0,
                0
            },
            {
                0,
                7
            },
            {
                0,
                14
            },
            {
                7,
                0
            },
            {
                7,
                14
            },
            {
                14,
                0
            },
            {
                14,
                7
            },
            {
                14,
                14
            }
        };
        for(int[] pos : tripleWord){
            squares[pos[0]][pos[1]] = new BoardSquare(SpecialSquare.TRIPLE_WORD);
        }
        // Double Word squares (simplified placement)
        int[][] doubleWord = {
            {
                1,
                1
            },
            {
                2,
                2
            },
            {
                3,
                3
            },
            {
                4,
                4
            },
            {
                1,
                13
            },
            {
                2,
                12
            },
            {
                3,
                11
            },
            {
                4,
                10
            },
            {
                13,
                1
            },
            {
                12,
                2
            },
            {
                11,
                3
            },
            {
                10,
                4
            },
            {
                13,
                13
            },
            {
                12,
                12
            },
            {
                11,
                11
            },
            {
                10,
                10
            }
        };
        for(int[] pos : doubleWord){
            squares[pos[0]][pos[1]] = new BoardSquare(SpecialSquare.DOUBLE_WORD);
        }
        // Triple Letter squares
        int[][] tripleLetter = {
            {
                1,
                5
            },
            {
                1,
                9
            },
            {
                5,
                1
            },
            {
                5,
                5
            },
            {
                5,
                9
            },
            {
                5,
                13
            },
            {
                9,
                1
            },
            {
                9,
                5
            },
            {
                9,
                9
            },
            {
                9,
                13
            },
            {
                13,
                5
            },
            {
                13,
                9
            }
        };
        for(int[] pos : tripleLetter){
            squares[pos[0]][pos[1]] = new BoardSquare(SpecialSquare.TRIPLE_LETTER);
        }
        // Double Letter squares (simplified placement)
        int[][] doubleLetter = {
            {
                0,
                3
            },
            {
                0,
                11
            },
            {
                2,
                6
            },
            {
                2,
                8
            },
            {
                3,
                0
            },
            {
                3,
                7
            },
            {
                3,
                14
            },
            {
                6,
                2
            },
            {
                6,
                6
            },
            {
                6,
                8
            },
            {
                6,
                12
            },
            {
                7,
                3
            },
            {
                7,
                11
            },
            {
                8,
                2
            },
            {
                8,
                6
            },
            {
                8,
                8
            },
            {
                8,
                12
            },
            {
                11,
                0
            },
            {
                11,
                7
            },
            {
                11,
                14
            },
            {
                12,
                6
            },
            {
                12,
                8
            },
            {
                14,
                3
            },
            {
                14,
                11
            }
        };
        for(int[] pos : doubleLetter){
            squares[pos[0]][pos[1]] = new BoardSquare(SpecialSquare.DOUBLE_LETTER);
        }
    }

    public boolean isValidPosition(@NonNull Position pos){
        return pos.getRow() >= 0 && pos.getRow() < BOARD_SIZE && pos.getCol() >= 0 && pos.getCol() < BOARD_SIZE;
    }

    public BoardSquare getSquare(Position pos){
        if(!isValidPosition(pos)){
            return null;
        }
        return squares[pos.getRow()][pos.getCol()];
    }

    public void placeTemporaryTile(TilePlacement placement){
        temporaryPlacements.add(placement);
    }

    public void removeTemporaryTile(Position position){
        temporaryPlacements.removeIf(p -> p.getPosition()
                                           .equals(position));
    }

    public void commitTemporaryPlacements(){
        for(TilePlacement placement : temporaryPlacements){
            BoardSquare square = getSquare(placement.getPosition());
            if(square != null){
                square.placeTile(placement.getTile());
            }
        }
        temporaryPlacements.clear();
    }

    public void clearTemporaryPlacements(){
        temporaryPlacements.clear();
    }

    public List<TilePlacement> getTemporaryPlacements(){
        return new ArrayList<>(temporaryPlacements);
    }

    public boolean isOccupied(Position pos){
        BoardSquare square = getSquare(pos);
        if(square == null){
            return false;
        }
        // Check permanent placements
        if(square.isOccupied()){
            return true;
        }
        // Check temporary placements
        return temporaryPlacements.stream()
                                  .anyMatch(p -> p.getPosition()
                                                  .equals(pos));
    }

    public Tile getTileAt(Position pos){
        BoardSquare square = getSquare(pos);
        if(square != null && square.isOccupied()){
            return square.getTile();
        }
        // Check temporary placements
        return temporaryPlacements.stream()
                                  .filter(p -> p.getPosition()
                                                .equals(pos))
                                  .map(TilePlacement::getTile)
                                  .findFirst()
                                  .orElse(null);
    }

    public boolean isEmpty(){
        for(int row = 0; row < BOARD_SIZE; row++){
            for(int col = 0; col < BOARD_SIZE; col++){
                if(squares[row][col].isOccupied()){
                    return false;
                }
            }
        }
        return temporaryPlacements.isEmpty();
    }
}
