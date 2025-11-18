package com.example.flashcardapp.controller;

import android.content.Context;
import com.example.flashcardapp.database.FlashcardDao;
import com.example.flashcardapp.model.Flashcard;
import com.example.flashcardapp.util.SharedPrefManager;

import java.util.List;

public class FavoriteController {
    private FlashcardDao dao;
    private int currentUserId; // ⭐ GIẢ ĐỊNH: Lấy từ Session/Login

    public FavoriteController(Context context) {
        dao = new FlashcardDao(context);
        SharedPrefManager pref = new SharedPrefManager(context);
        this.currentUserId = pref.getUserId();
    }

    // ⭐ ĐÃ SỬA: Truyền userId vào DAO ⭐
    public void toggleFavorite(int flashcardId, boolean isFavorite) {
        dao.toggleFavorite(currentUserId, flashcardId, isFavorite);
    }

    // ⭐ ĐÃ SỬA: Truyền userId vào DAO ⭐
    public List<Flashcard> getFavoriteCards(int deckId) {
        return dao.getFavoriteCards(currentUserId, deckId);
    }

    // ⭐ BỔ SUNG: Kiểm tra trạng thái yêu thích (cho UI/Adapter) ⭐
    public boolean isFlashcardFavorite(int flashcardId) {
        return dao.isFlashcardFavorite(currentUserId, flashcardId);
    }
}