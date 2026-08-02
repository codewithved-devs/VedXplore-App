package com.example.vedcreationapp.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;
import androidx.viewpager2.widget.ViewPager2;

import com.example.vedcreationapp.R;
import com.example.vedcreationapp.SliderAdapter;
import com.example.vedcreationapp.TravelPlaceAdapter;
import com.example.vedcreationapp.TravelPlaces;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private static final int VOICE_RECOGNITION_REQUEST_CODE = 101;
    private ViewPager2 imageSlider;
    private RecyclerView recyclerView;
    private TravelPlaceAdapter travelAdapter;
    private List<TravelPlaces> travelList;

    private TextToSpeech tts;
    private ImageView micIcon;
    private SearchView searchView;
    private TextView sliderTitle, spokenTextView;

    private LinearLayout dotsLayout;
    private ImageView[] dots;

    private final String[] sliderTitles = {
            "Discover Breathtaking Destinations", "Plan Your Perfect Trip", "Find Stays & Experience", "Track & Share Your Journey", "Travel Smart, Save More"
    };

    private final Handler sliderHandler = new Handler();
    private Runnable sliderRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Initialize views
        imageSlider = view.findViewById(R.id.imageSlider);
        recyclerView = view.findViewById(R.id.recyclerTravelPlaces);
        micIcon = view.findViewById(R.id.micIcon);
        searchView = view.findViewById(R.id.searchView);
        sliderTitle = view.findViewById(R.id.sliderTitle);
        spokenTextView = view.findViewById(R.id.spokenTextView);
        dotsLayout = view.findViewById(R.id.dotsIndicator);

        // Setup image slider
        List<Integer> sliderImages = new ArrayList<>();
        sliderImages.add(R.drawable.slider1);
        sliderImages.add(R.drawable.slider2);
        sliderImages.add(R.drawable.slider3);
        sliderImages.add(R.drawable.slider4);
        sliderImages.add(R.drawable.slider5);

        List<String> sliderTitlesList = Arrays.asList(sliderTitles);

        SliderAdapter sliderAdapter = new SliderAdapter(requireContext(), sliderImages, sliderTitlesList);
        imageSlider.setAdapter(sliderAdapter);
        imageSlider.setOffscreenPageLimit(3);
        imageSlider.setClipToPadding(false);
        imageSlider.setClipChildren(false);

        sliderTitle.setText(sliderTitlesList.get(0));

        CompositePageTransformer transformer = new CompositePageTransformer();
        transformer.addTransformer(new MarginPageTransformer(40));
        transformer.addTransformer((page, position) -> {
            float scale = 0.85f + (1 - Math.abs(position)) * 0.15f;
            page.setScaleY(scale);
            page.setAlpha(0.7f + (1 - Math.abs(position)) * 0.3f);
        });
        imageSlider.setPageTransformer(transformer);

        setupDots(sliderTitles.length, 0);

        sliderRunnable = () -> {
            int nextItem = imageSlider.getCurrentItem() + 1;
            if (nextItem >= sliderTitles.length) nextItem = 0;
            imageSlider.setCurrentItem(nextItem, true);
            sliderHandler.postDelayed(sliderRunnable, 3000);
        };
        sliderHandler.postDelayed(sliderRunnable, 3000);

        imageSlider.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (position < sliderTitles.length) {
                    sliderTitle.setText(sliderTitles[position]);
                }
                setupDots(sliderTitles.length, position);
                sliderHandler.removeCallbacks(sliderRunnable);
                sliderHandler.postDelayed(sliderRunnable, 3000);
            }
        });

        // Setup travel list
        travelList = new ArrayList<>();
        travelList.add(new TravelPlaces("Goa", R.drawable.goa, "Goa, India", "Beautiful beaches and nightlife.", "₹5999", 4.2f, 5));
        travelList.add(new TravelPlaces("Ladakh", R.drawable.ladakh, "Ladakh, India", "Mountains and adventure sports.", "₹8999", 4.7f, 7));
        travelList.add(new TravelPlaces("Kashmir", R.drawable.kashmir, "Kashmir, India", "Heaven on Earth.", "₹10999", 4.8f, 6));
        travelList.add(new TravelPlaces("Manali", R.drawable.manali, "Manali, India", "Snowy hills and cool weather.", "₹7999", 4.5f, 4));
        travelList.add(new TravelPlaces("Mahabaleshwar", R.drawable.mahabaleshwar, "Mahabaleshwar, Maharashtra", "Strawberry farms and misty mountains.", "₹4999", 4.4f, 3));
        travelList.add(new TravelPlaces("Lonavala", R.drawable.lonavala, "Lonavala, Maharashtra", "Green hills and monsoon beauty.", "₹3999", 4.3f, 2));
        travelList.add(new TravelPlaces("Alibaug", R.drawable.alibaug, "Alibaug, Maharashtra", "Coastal town with beaches and forts.", "₹4599", 4.1f, 2));
        travelList.add(new TravelPlaces("Ajanta Caves", R.drawable.ajanta, "Aurangabad, Maharashtra", "Ancient Buddhist rock-cut caves.", "₹6999", 4.6f, 1));
        travelList.add(new TravelPlaces("Ellora Caves", R.drawable.ellora, "Aurangabad, Maharashtra", "UNESCO site with Kailasa Temple.", "₹7299", 4.7f, 1));
        travelList.add(new TravelPlaces("Tarkarli", R.drawable.tarkarli, "Tarkarli, Maharashtra", "White sand beaches and water sports.", "₹6499", 4.5f, 3));
        travelList.add(new TravelPlaces("Matheran", R.drawable.matheran, "Matheran, Maharashtra", "Asia's only vehicle-free hill station.", "₹5599", 4.2f, 2));
        travelList.add(new TravelPlaces("Shirdi", R.drawable.shirdi, "Shirdi, Maharashtra", "Spiritual town of Sai Baba temple.", "₹3899", 4.0f, 1));
        travelList.add(new TravelPlaces("Panchgani", R.drawable.panchgani, "Panchgani, Maharashtra", "Scenic valleys and colonial charm.", "₹4899", 4.3f, 2));
        travelList.add(new TravelPlaces("Raigad Fort", R.drawable.raigad, "Raigad, Maharashtra", "Historic fort of Chhatrapati Shivaji.", "₹4599", 4.6f, 1));
        travelList.add(new TravelPlaces("Mahurgad (Renuka Mata Temple)", R.drawable.mahurgad, "Mahur, Maharashtra", "Spiritual birthplace of Goddess Renuka.", "₹3999", 4.2f, 2));
        travelList.add(new TravelPlaces("Vani Gad Nashik (Saptashrungi Devi Temple)", R.drawable.vani_gad, "Vani, Maharashtra", "One of the 51 Shakti Peethas.", "₹4299", 4.3f, 2));
        travelList.add(new TravelPlaces("Shegaon", R.drawable.shegaon, "Shegaon, Maharashtra", "Land of Shri Gajanan Maharaj.", "₹3799", 4.6f, 1));
        travelList.add(new TravelPlaces("Chikhaldara", R.drawable.chikhaldara, "Chikhaldara, Maharashtra", "Only hill station in Vidarbha region.", "₹5599", 4.5f, 3));

        travelAdapter = new TravelPlaceAdapter(requireContext(), travelList);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        recyclerView.setAdapter(travelAdapter);

        // Setup TTS
        tts = new TextToSpeech(requireContext(), status -> {
            if (status == TextToSpeech.SUCCESS) {
                Locale hindi = new Locale("hi", "IN");
                tts.setLanguage(hindi);
                for (Voice voice : tts.getVoices()) {
                    if (voice.getLocale().equals(hindi) && voice.getName().toLowerCase().contains("male")) {
                        tts.setVoice(voice);
                        break;
                    }
                }
                tts.speak("Welcome to the VedXplore!!", TextToSpeech.QUEUE_FLUSH, null, null);
            } else {
                Log.e("TTS", "Initialization failed");
            }
        });

        // Mic icon click → voice input
        micIcon.setOnClickListener(v -> {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak place name...");
            startActivityForResult(intent, VOICE_RECOGNITION_REQUEST_CODE);
        });

        // Manual search filter (optional)
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                reorderListWithMatch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });

        return view;
    }

    private void setupDots(int count, int current) {
        dots = new ImageView[count];
        dotsLayout.removeAllViews();
        for (int i = 0; i < count; i++) {
            dots[i] = new ImageView(requireContext());
            dots[i].setImageResource(i == current ? R.drawable.active_dot : R.drawable.inactive_dot);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 0, 8, 0);
            dotsLayout.addView(dots[i], params);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        sliderHandler.removeCallbacks(sliderRunnable);
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOICE_RECOGNITION_REQUEST_CODE && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty()) {
                String spokenText = result.get(0);
                spokenTextView.setText("आपने कहा: " + spokenText);
                searchView.setQuery(spokenText, false);
                reorderListWithMatch(spokenText);
            }
        }
    }

    private void reorderListWithMatch(String keyword) {
        keyword = keyword.toLowerCase();
        TravelPlaces matchedPlace = null;
        for (TravelPlaces place : travelList) {
            if (place.getName().toLowerCase().contains(keyword)) {
                matchedPlace = place;
                break;
            }
        }
        if (matchedPlace != null) {
            travelList.remove(matchedPlace);
            travelList.add(0, matchedPlace);
            travelAdapter.notifyDataSetChanged();
        }
    }
}
