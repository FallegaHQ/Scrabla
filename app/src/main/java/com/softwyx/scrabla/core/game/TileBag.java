package com.softwyx.scrabla.core.game;

import androidx.annotation.NonNull;

import com.google.gson.annotations.Expose;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TileBag{
    private static final Map<Character, Integer> STANDARD_DISTRIBUTION = createStandardDistribution();
    private static final Map<Character, Integer> STANDARD_POINTS       = createStandardPoints();
    @Expose
    private final        List<Tile>              tiles;

    public TileBag(){
        this.tiles = new ArrayList<>();
        initializeStandardBag();
    }

    @NonNull
    private static Map<Character, Integer> createStandardDistribution(){
        Map<Character, Integer> dist = new HashMap<>();
        dist.put('A', 9);
        dist.put('B', 2);
        dist.put('C', 2);
        dist.put('D', 4);
        dist.put('E', 12);
        dist.put('F', 2);
        dist.put('G', 3);
        dist.put('H', 2);
        dist.put('I', 9);
        dist.put('J', 1);
        dist.put('K', 1);
        dist.put('L', 4);
        dist.put('M', 2);
        dist.put('N', 6);
        dist.put('O', 8);
        dist.put('P', 2);
        dist.put('Q', 1);
        dist.put('R', 6);
        dist.put('S', 4);
        dist.put('T', 6);
        dist.put('U', 4);
        dist.put('V', 2);
        dist.put('W', 2);
        dist.put('X', 1);
        dist.put('Y', 2);
        dist.put('Z', 1);
        dist.put(' ', 2); // Blank tiles
        return dist;
    }

    @NonNull
    private static Map<Character, Integer> createStandardPoints(){
        Map<Character, Integer> points = new HashMap<>();
        points.put('A', 1);
        points.put('B', 3);
        points.put('C', 3);
        points.put('D', 2);
        points.put('E', 1);
        points.put('F', 4);
        points.put('G', 2);
        points.put('H', 4);
        points.put('I', 1);
        points.put('J', 8);
        points.put('K', 5);
        points.put('L', 1);
        points.put('M', 3);
        points.put('N', 1);
        points.put('O', 1);
        points.put('P', 3);
        points.put('Q', 10);
        points.put('R', 1);
        points.put('S', 1);
        points.put('T', 1);
        points.put('U', 1);
        points.put('V', 4);
        points.put('W', 4);
        points.put('X', 8);
        points.put('Y', 4);
        points.put('Z', 10);
        points.put(' ', 0); // Blank tiles
        return points;
    }

    private void initializeStandardBag(){
        for(Map.Entry<Character, Integer> entry : STANDARD_DISTRIBUTION.entrySet()){
            char letter = entry.getKey();
            int  count  = entry.getValue();
            int  points = STANDARD_POINTS.get(letter);
            for(int i = 0; i < count; i++){
                tiles.add(new Tile(letter, points));
            }
        }
        Collections.shuffle(tiles);
    }

    public List<Tile> drawTiles(int count){
        List<Tile> drawnTiles = new ArrayList<>();
        for(int i = 0; i < Math.min(count, tiles.size()); i++){
            drawnTiles.add(tiles.remove(tiles.size() - 1));
        }
        return drawnTiles;
    }

    public void returnTiles(List<Tile> tilesToReturn){
        tiles.addAll(tilesToReturn);
        Collections.shuffle(tiles);
    }

    public int size(){
        return tiles.size();
    }

    public boolean isEmpty(){
        return tiles.isEmpty();
    }
}
