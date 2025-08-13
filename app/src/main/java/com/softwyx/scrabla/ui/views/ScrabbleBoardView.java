package com.softwyx.scrabla.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.softwyx.scrabla.core.game.Board;
import com.softwyx.scrabla.core.game.BoardSquare;
import com.softwyx.scrabla.core.game.Position;
import com.softwyx.scrabla.core.game.SpecialSquare;
import com.softwyx.scrabla.core.game.Tile;

import org.jetbrains.annotations.Contract;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ScrabbleBoardView extends View{
    private static final String TAG               = "ScrabbleBoardView";
    private static final int    BOARD_SIZE        = 15;
    private static final float  GRID_STROKE_WIDTH = 2f;

    private Paint gridPaint;
    private Paint tilePaint;
    private Paint textPaint;
    private Paint specialSquarePaint;
    private Paint shadowPaint;

    private float                    squareSize;
    private Board                    board;
    private Map<Position, Tile>      temporaryTiles;
    private BoardInteractionListener listener;

    // Drag and drop state
    private boolean isDragging = false;
    private Tile    draggedTile;
    private float   dragX, dragY;
    private Position dragStartPosition;
    private Position dropTargetPosition;

    public ScrabbleBoardView(Context context){
        super(context);
        init();
    }

    public ScrabbleBoardView(Context context, AttributeSet attrs){
        super(context, attrs);
        init();
    }

    private void init(){
        temporaryTiles = new HashMap<>();
        // Initialize paints
        gridPaint = new Paint();
        gridPaint.setColor(Color.BLACK);
        gridPaint.setStrokeWidth(GRID_STROKE_WIDTH);
        gridPaint.setStyle(Paint.Style.STROKE);
        tilePaint = new Paint();
        tilePaint.setColor(Color.rgb(255, 248, 220)); // Cream color
        tilePaint.setStyle(Paint.Style.FILL);
        tilePaint.setAntiAlias(true);
        textPaint = new Paint();
        textPaint.setColor(Color.BLACK);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setAntiAlias(true);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        specialSquarePaint = new Paint();
        specialSquarePaint.setStyle(Paint.Style.FILL);
        specialSquarePaint.setAntiAlias(true);
        shadowPaint = new Paint();
        shadowPaint.setColor(Color.argb(128, 0, 0, 0));
        shadowPaint.setAntiAlias(true);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh){
        super.onSizeChanged(w, h, oldw, oldh);
        int size = Math.min(w, h);
        squareSize = size / (float) BOARD_SIZE;
        textPaint.setTextSize(squareSize * 0.3f);
    }

    @Override
    protected void onDraw(Canvas canvas){
        super.onDraw(canvas);
        if(squareSize <= 0){
            return;
        }
        drawBoard(canvas);
        drawTiles(canvas);
        // Draw dragged tile if dragging
        if(isDragging && draggedTile != null){
            drawDraggedTile(canvas);
        }
    }

    private void drawBoard(Canvas canvas){
        for(int row = 0; row < BOARD_SIZE; row++){
            for(int col = 0; col < BOARD_SIZE; col++){
                float left   = col * squareSize;
                float top    = row * squareSize;
                float right  = left + squareSize;
                float bottom = top + squareSize;
                // Draw special square background
                if(board != null){
                    BoardSquare square = board.getSquare(new Position(row, col));
                    if(square != null){
                        drawSpecialSquare(canvas, square.getSpecialSquare(), left, top, right, bottom);
                    }
                }
                // Draw grid
                canvas.drawRect(left, top, right, bottom, gridPaint);
                // Highlight drop target
                if(dropTargetPosition != null && dropTargetPosition.getRow() == row &&
                   dropTargetPosition.getCol() == col){
                    Paint highlightPaint = new Paint();
                    highlightPaint.setColor(Color.argb(128, 0, 255, 0));
                    highlightPaint.setStyle(Paint.Style.FILL);
                    canvas.drawRect(left, top, right, bottom, highlightPaint);
                }
            }
        }
    }

    private void drawSpecialSquare(
        Canvas canvas,
        @NonNull SpecialSquare special,
        float left,
        float top,
        float right,
        float bottom
    ){
        switch(special){
            case TRIPLE_WORD:
                specialSquarePaint.setColor(Color.rgb(255, 0, 0)); // Red
                break;
            case DOUBLE_WORD:
                specialSquarePaint.setColor(Color.rgb(255, 192, 203)); // Pink
                break;
            case TRIPLE_LETTER:
                specialSquarePaint.setColor(Color.rgb(0, 0, 255)); // Blue
                break;
            case DOUBLE_LETTER:
                specialSquarePaint.setColor(Color.rgb(173, 216, 230)); // Light blue
                break;
            case CENTER:
                specialSquarePaint.setColor(Color.rgb(255, 215, 0)); // Gold
                break;
            default:
                specialSquarePaint.setColor(Color.rgb(240, 240, 240)); // Light gray
                break;
        }
        canvas.drawRect(left, top, right, bottom, specialSquarePaint);
    }

    private void drawTiles(Canvas canvas){
        if(board == null){
            return;
        }
        for(int row = 0; row < BOARD_SIZE; row++){
            for(int col = 0; col < BOARD_SIZE; col++){
                Position pos  = new Position(row, col);
                Tile     tile = board.getTileAt(pos);
                // Check temporary tiles
                if(tile == null){
                    tile = temporaryTiles.get(pos);
                }
                if(tile != null && !(isDragging && pos.equals(dragStartPosition))){
                    drawTile(canvas, tile, col * squareSize, row * squareSize, false);
                }
            }
        }
    }

    private void drawTile(@NonNull Canvas canvas, Tile tile, float x, float y, boolean shadow){
        float padding    = squareSize * 0.1f;
        float left       = x + padding;
        float top        = y + padding;
        float right      = x + squareSize - padding;
        float bottom     = y + squareSize - padding;
        Paint paintToUse = shadow ? shadowPaint : tilePaint;
        // Draw tile background
        canvas.drawRoundRect(left, top, right, bottom, squareSize * 0.1f, squareSize * 0.1f, paintToUse);
        if(!shadow){
            // Draw border
            Paint borderPaint = new Paint();
            borderPaint.setColor(Color.rgb(139, 69, 19)); // Brown
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(3f);
            canvas.drawRoundRect(left, top, right, bottom, squareSize * 0.1f, squareSize * 0.1f, borderPaint);
            // Draw letter
            char   letter    = tile.isBlank() ? tile.getChosenLetter() : tile.getLetter();
            String letterStr = String.valueOf(Character.toUpperCase(letter));
            float  centerX   = (left + right) / 2;
            float  centerY   = (top + bottom) / 2 - (textPaint.ascent() + textPaint.descent()) / 2;
            canvas.drawText(letterStr, centerX, centerY, textPaint);
            // Draw points
            if(!tile.isBlank()){
                Paint pointsPaint = new Paint(textPaint);
                pointsPaint.setTextSize(squareSize * 0.15f);
                String pointsStr = String.valueOf(tile.getPoints());
                float  pointsX   = right - squareSize * 0.15f;
                float  pointsY   = bottom - squareSize * 0.05f;
                canvas.drawText(pointsStr, pointsX, pointsY, pointsPaint);
            }
        }
    }

    private void drawDraggedTile(Canvas canvas){
        // Draw shadow first
        drawTile(canvas, draggedTile, dragX + 5, dragY + 5, true);
        // Draw actual tile
        drawTile(canvas, draggedTile, dragX, dragY, false);
    }

    @Override
    public boolean onTouchEvent(@NonNull MotionEvent event){
        switch(event.getAction()){
            case MotionEvent.ACTION_DOWN:
                return handleTouchDown(event.getX(), event.getY());
            case MotionEvent.ACTION_MOVE:
                return handleTouchMove(event.getX(), event.getY());
            case MotionEvent.ACTION_UP:
                return handleTouchUp(event.getX(), event.getY());
            default:
                return false;
        }
    }

    private boolean handleTouchDown(float x, float y){
        Position position = getPositionFromCoordinates(x, y);
        if(position == null){
            return false;
        }
        // Check if there's a tile at this position
        Tile tile = temporaryTiles.get(position);
        if(tile == null && board != null){
            tile = board.getTileAt(position);
        }
        if(tile != null){
            // Start dragging
            isDragging        = true;
            draggedTile       = tile;
            dragX             = x - squareSize / 2;
            dragY             = y - squareSize / 2;
            dragStartPosition = position;
            // Remove from temporary tiles if it was there
            temporaryTiles.remove(position);
            invalidate();
            return true;
        }
        return false;
    }

    private boolean handleTouchMove(float x, float y){
        if(isDragging){
            dragX = x - squareSize / 2;
            dragY = y - squareSize / 2;
            // Update drop target
            Position newTarget = getPositionFromCoordinates(x, y);
            if(!Objects.equals(newTarget, dropTargetPosition)){
                dropTargetPosition = newTarget;
                invalidate();
            }
            return true;
        }
        return false;
    }

    private boolean handleTouchUp(float x, float y){
        if(isDragging){
            Position dropPosition = getPositionFromCoordinates(x, y);
            if(dropPosition != null && listener != null && listener.canPlaceTile(dropPosition, draggedTile)){
                // Place tile at new position
                temporaryTiles.put(dropPosition, draggedTile);
                listener.onTilePlaced(dropPosition, draggedTile);

            }
            else{
                // Return to original position or remove if invalid
                if(dragStartPosition != null){
                    temporaryTiles.put(dragStartPosition, draggedTile);
                }
                else if(listener != null){
                    listener.onTileRemoved(/*dragStartPosition*/ null);
                }
            }
            // Reset drag state
            isDragging         = false;
            draggedTile        = null;
            dragStartPosition  = null;
            dropTargetPosition = null;
            invalidate();
            return true;
        }
        return false;
    }

    @Nullable
    @Contract(pure = true)
    private Position getPositionFromCoordinates(float x, float y){
        if(squareSize <= 0){
            return null;
        }
        int col = (int) (x / squareSize);
        int row = (int) (y / squareSize);
        if(row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE){
            return new Position(row, col);
        }
        return null;
    }

    // Public methods
    public void setBoard(Board board){
        this.board = board;
        invalidate();
    }

    public void setListener(BoardInteractionListener listener){
        this.listener = listener;
    }

    public void addTemporaryTile(Position position, Tile tile){
        temporaryTiles.put(position, tile);
        invalidate();
    }

    public void removeTemporaryTile(Position position){
        temporaryTiles.remove(position);
        invalidate();
    }

    public void clearTemporaryTiles(){
        temporaryTiles.clear();
        invalidate();
    }

    public void addTileForDrag(Tile tile){
        // This can be called from the rack to add a tile for dragging
        if(!isDragging){
            isDragging        = true;
            draggedTile       = tile;
            dragX             = getWidth() / 2f;
            dragY             = getHeight() / 2f;
            dragStartPosition = null; // No start position for tiles from rack
            invalidate();
        }
    }

    public interface BoardInteractionListener{
        void onTilePlaced(Position position, Tile tile);

        void onTileRemoved(Position position);

        void onTileSelected(Position position);

        boolean canPlaceTile(Position position, Tile tile);
    }
}
