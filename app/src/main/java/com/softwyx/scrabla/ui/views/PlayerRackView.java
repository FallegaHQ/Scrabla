package com.softwyx.scrabla.ui.views;

import android.content.Context;
import android.util.AttributeSet;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.softwyx.scrabla.core.game.Tile;

import java.util.ArrayList;
import java.util.List;

public class PlayerRackView extends RecyclerView{
    private RackAdapter             adapter;
    private RackInteractionListener listener;

    public PlayerRackView(Context context){
        super(context);
        init();
    }

    public PlayerRackView(Context context, AttributeSet attrs){
        super(context, attrs);
        init();
    }

    private void init(){
        setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        adapter = new RackAdapter();
        setAdapter(adapter);
    }

    public void setTiles(List<Tile> tiles){
        adapter.setTiles(tiles);
    }

    public void setListener(RackInteractionListener listener){
        this.listener = listener;
        adapter.setListener(listener);
    }

    public interface RackInteractionListener{
        void onTileSelected(Tile tile, int position);

        void onTileDragStarted(Tile tile);
    }

    private class RackAdapter extends RecyclerView.Adapter<RackAdapter.TileViewHolder>{
        private List<Tile>              tiles = new ArrayList<>();
        private RackInteractionListener listener;

        public void setTiles(List<Tile> tiles){
            this.tiles = new ArrayList<>(tiles);
            notifyDataSetChanged();
        }

        public void setListener(RackInteractionListener listener){
            this.listener = listener;
        }

        @Override
        public TileViewHolder onCreateViewHolder(ViewGroup parent, int viewType){
            TileView tileView = new TileView(parent.getContext());
            return new TileViewHolder(tileView);
        }

        @Override
        public void onBindViewHolder(TileViewHolder holder, int position){
            Tile tile = tiles.get(position);
            holder.bind(tile, position);
        }

        @Override
        public int getItemCount(){
            return tiles.size();
        }

        class TileViewHolder extends RecyclerView.ViewHolder{
            private final TileView tileView;

            public TileViewHolder(TileView itemView){
                super(itemView);
                this.tileView = itemView;
            }

            public void bind(Tile tile, int position){
                tileView.setTile(tile);
                tileView.setOnClickListener(v -> {
                    if(listener != null){
                        listener.onTileSelected(tile, position);
                    }
                });
                tileView.setOnLongClickListener(v -> {
                    if(listener != null){
                        listener.onTileDragStarted(tile);
                    }
                    return true;
                });
            }
        }
    }
}
