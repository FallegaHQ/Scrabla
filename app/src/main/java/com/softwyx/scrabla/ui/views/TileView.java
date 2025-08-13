package com.softwyx.scrabla.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.softwyx.scrabla.core.game.Tile;

public class TileView extends View{
    private Tile    tile;
    private Paint   tilePaint;
    private Paint   textPaint;
    private Paint   borderPaint;
    private boolean isSelected = false;

    public TileView(Context context){
        super(context);
        init();
    }

    public TileView(Context context, AttributeSet attrs){
        super(context, attrs);
        init();
    }

    private void init(){
        tilePaint = new Paint();
        tilePaint.setColor(Color.rgb(255, 248, 220)); // Cream color
        tilePaint.setStyle(Paint.Style.FILL);
        tilePaint.setAntiAlias(true);
        textPaint = new Paint();
        textPaint.setColor(Color.BLACK);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setAntiAlias(true);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        borderPaint = new Paint();
        borderPaint.setColor(Color.rgb(139, 69, 19)); // Brown
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(4f);
        borderPaint.setAntiAlias(true);
        setLayoutParams(new ViewGroup.LayoutParams(150, 150)); // Fixed size
    }

    public void setTile(Tile tile){
        this.tile = tile;
        invalidate();
    }

    public void setSelected(boolean selected){
        this.isSelected = selected;
        borderPaint.setColor(selected ? Color.RED : Color.rgb(139, 69, 19));
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas){
        super.onDraw(canvas);
        if(tile == null){
            return;
        }
        int width  = getWidth();
        int height = getHeight();
        int size   = Math.min(width, height);
        float left   = (width - size) / 2f;
        float top    = (height - size) / 2f;
        float right  = left + size;
        float bottom = top + size;
        // Draw tile background
        canvas.drawRoundRect(left, top, right, bottom, size * 0.1f, size * 0.1f, tilePaint);
        // Draw border
        canvas.drawRoundRect(left, top, right, bottom, size * 0.1f, size * 0.1f, borderPaint);
        // Draw letter
        char   letter    = tile.isBlank() ? tile.getChosenLetter() : tile.getLetter();
        String letterStr = String.valueOf(Character.toUpperCase(letter));
        textPaint.setTextSize(size * 0.4f);
        float centerX = (left + right) / 2;
        float centerY = (top + bottom) / 2 - (textPaint.ascent() + textPaint.descent()) / 2;
        canvas.drawText(letterStr, centerX, centerY, textPaint);
        // Draw points
        if(!tile.isBlank()){
            Paint pointsPaint = new Paint(textPaint);
            pointsPaint.setTextSize(size * 0.2f);
            String pointsStr = String.valueOf(tile.getPoints());
            float pointsX = right - size * 0.15f;
            float pointsY = bottom - size * 0.1f;
            canvas.drawText(pointsStr, pointsX, pointsY, pointsPaint);
        }
    }
}
