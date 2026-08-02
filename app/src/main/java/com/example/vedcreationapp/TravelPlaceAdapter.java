package com.example.vedcreationapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TravelPlaceAdapter extends RecyclerView.Adapter<TravelPlaceAdapter.ViewHolder> {

    private Context context;
    private List<TravelPlaces> places;

    public TravelPlaceAdapter(Context context, List<TravelPlaces> places) {
        this.context = context;
        this.places = places;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_travel_place, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TravelPlaces place = places.get(position);

        holder.name.setText(place.getName());
        holder.destination.setText(place.getDestination());
        holder.price.setText("₹" + place.getPrice());
        holder.image.setImageResource(place.getImageRes());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, TravelDetailsActivity.class);
            intent.putExtra("image", place.getImageRes());
            intent.putExtra("name", place.getName());
            intent.putExtra("destination", place.getDestination());
            intent.putExtra("desc", place.getDescription());
            intent.putExtra("price", place.getPrice());
            intent.putExtra("rating", place.getRating());
            intent.putExtra("days", place.getDays());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return places.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, destination, price;
        ImageView image;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.placeName);
            destination = itemView.findViewById(R.id.placeLocation);
            price = itemView.findViewById(R.id.placePrice);
            image = itemView.findViewById(R.id.placeImage);
        }
    }
}
