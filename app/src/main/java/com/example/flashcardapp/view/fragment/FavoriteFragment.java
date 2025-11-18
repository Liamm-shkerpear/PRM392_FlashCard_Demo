package com.example.flashcardapp.view.fragment;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment; // Đổi từ AppCompatActivity sang Fragment

import com.example.flashcardapp.R;
import com.example.flashcardapp.controller.FavoriteController;
import com.example.flashcardapp.model.Flashcard;
import com.example.flashcardapp.view.activity.adapter.FavoriteListAdapter;

import java.util.List;

public class FavoriteFragment extends Fragment { // Đổi extends
    private FavoriteController controller;
    private ListView listFavorites;
    private int currentDeckId = 1;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Dùng layout của Activity cũ làm layout Fragment
        View view = inflater.inflate(R.layout.activity_favorite, container, false);

        // Chuyển code từ onCreate() sang onCreateView()
        controller = new FavoriteController(requireContext()); // Dùng requireContext()
        listFavorites = view.findViewById(R.id.listFavorites); // Dùng view.findViewById

        loadFavoriteCards();

        return view;
    }

    private void loadFavoriteCards() {
        // Dùng getActivity() để truy cập Context nếu cần
        List<Flashcard> cards = controller.getFavoriteCards(currentDeckId);
        if (cards.isEmpty()) {
            Toast.makeText(requireContext(), "Chưa có thẻ yêu thích nào", Toast.LENGTH_SHORT).show();
        } else {
            FavoriteListAdapter adapter = new FavoriteListAdapter(requireContext(), cards, controller);
            listFavorites.setAdapter(adapter);
        }
    }
}