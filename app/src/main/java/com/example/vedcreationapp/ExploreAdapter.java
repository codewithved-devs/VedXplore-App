package com.example.vedcreationapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ExploreAdapter extends RecyclerView.Adapter<ExploreAdapter.ViewHolder> {
    private Context context;
    private List<ExploreModel> placeList;

    public ExploreAdapter(Context context, List<ExploreModel> placeList) {
        this.context = context;
        this.placeList = placeList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.explore_list_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ExploreModel model = placeList.get(position);
        holder.placeName.setText(model.getPlaceName());
        holder.placePrice.setText(model.getPrice());
        holder.placeImage.setImageResource(model.getImageRes());

        holder.viewDetailsBtn.setOnClickListener(v -> {
            Intent intent = new Intent(context, ExploreDetailsActivity.class);
            intent.putExtra("placeName", model.getPlaceName());
            intent.putExtra("price", model.getPrice());
            intent.putExtra("imageRes", model.getImageRes());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return placeList.size();
    }

    public void updateList(List<ExploreModel> filteredList) {
        placeList = filteredList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView placeImage;
        TextView placeName, placePrice;
        Button viewDetailsBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            placeImage = itemView.findViewById(R.id.placeImage);
            placeName = itemView.findViewById(R.id.placeName);
            placePrice = itemView.findViewById(R.id.placePrice);
            viewDetailsBtn = itemView.findViewById(R.id.viewDetailsBtn);
        }
    }
}
