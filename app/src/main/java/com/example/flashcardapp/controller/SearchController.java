package com.example.flashcardapp.controller;

import android.content.Context;
import com.example.flashcardapp.database.FlashcardDao;
import com.example.flashcardapp.model.Flashcard;
import java.util.List;

public class SearchController {
    private FlashcardDao dao;

    public SearchController(Context context) {
        dao = new FlashcardDao(context);
    }

    public List<Flashcard> search(String keyword) {
        return dao.searchFlashcards(keyword);
    }
}
