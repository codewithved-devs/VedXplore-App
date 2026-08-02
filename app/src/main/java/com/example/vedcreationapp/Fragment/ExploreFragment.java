package com.example.vedcreationapp.Fragment;

import static java.security.AccessController.getContext;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vedcreationapp.ExploreAdapter;
import com.example.vedcreationapp.ExploreModel;
import com.example.vedcreationapp.R;

import java.util.ArrayList;
import java.util.List;

public class ExploreFragment extends Fragment {
    private RecyclerView recyclerView;
    private ExploreAdapter exploreAdapter;
    private List<ExploreModel> placeList;
    private EditText searchEditText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewExplore);
        searchEditText = view.findViewById(R.id.searchEditText);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        placeList = new ArrayList<>();
        placeList.add(new ExploreModel("Alibaug", "1500 /-", R.drawable.alibaug));
        placeList.add(new ExploreModel("Ajanta Caves", "2000 /-", R.drawable.ajanta));
        placeList.add(new ExploreModel("Tarkarli", "1800 /-", R.drawable.tarkarli));
        placeList.add(new ExploreModel("Matheran", "1300 /-", R.drawable.matheran));
        placeList.add(new ExploreModel("Shirdi", "1200 /-", R.drawable.shirdi));
        placeList.add(new ExploreModel("Panchgani", "1700 /-", R.drawable.panchgani));
        placeList.add(new ExploreModel("Raigad Fort", "1600 /-", R.drawable.raigad));
        placeList.add(new ExploreModel("Chikhaldara", "1900 /-", R.drawable.chikhaldara));
        placeList.add(new ExploreModel("Shegaon", "1400 /-", R.drawable.shegaon));

        exploreAdapter = new ExploreAdapter(getContext(), placeList);
        recyclerView.setAdapter(exploreAdapter);

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        return view;
    }

    private void filterList(String query) {
        List<ExploreModel> filteredList = new ArrayList<>();
        for (ExploreModel model : placeList) {
            if (model.getPlaceName().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(model);
            }
        }
        exploreAdapter.updateList(filteredList);
    }
}
