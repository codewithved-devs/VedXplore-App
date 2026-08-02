package com.example.vedcreationapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SliderAdapter extends RecyclerView.Adapter<SliderAdapter.ViewHolder> {

    private Context context;
    private List<Integer> imageList;
    private List<String> titleList; // ✅ Optional: Title per image

    public SliderAdapter(Context context, List<Integer> imageList, List<String> titleList) {
        this.context = context;
        this.imageList = imageList;
        this.titleList = titleList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_slider, parent, false);

        // ✅ Force height and width to match parent for ViewPager2
        ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        view.setLayoutParams(layoutParams);

        return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.sliderImage.setImageResource(imageList.get(position));

        if (titleList != null && position < titleList.size()) {
            holder.sliderTitle.setText(titleList.get(position));
        }

        // ✅ Slide Click Listener (optional)
        holder.sliderImage.setOnClickListener(v -> {
            String title = (titleList != null && position < titleList.size()) ? titleList.get(position) : "Slide";
            Toast.makeText(context, "Clicked: " + title, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return imageList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView sliderImage;
        TextView sliderTitle;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            sliderImage = itemView.findViewById(R.id.sliderImage);
            sliderTitle = itemView.findViewById(R.id.sliderTitle); // Make sure this exists in item_slider.xml
        }
    }
}
