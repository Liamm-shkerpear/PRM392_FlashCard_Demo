package com.example.flashcardapp.model;

import java.io.Serializable;

public class Flashcard implements Serializable {
    private int id;
    private int deckId;
    private String frontText;
    private String backText;

    // Quan hệ
    private Deck deck;

    // ⭐ FIX 1: Thêm trường trạng thái học tập riêng tư ⭐
    private boolean isLearnedByUser = false;

    // ⭐ FIX 2: Thêm trường trạng thái yêu thích tạm thời (để UI Study Activity hoạt động) ⭐
    private boolean isFavorite = false;

    public Flashcard() {}

    // ⭐ FIX 3: Constructor 4 tham số (đồng bộ với FlashcardDao) ⭐
    public Flashcard(int id, int deckId, String frontText, String backText) {
        this.id = id;
        this.deckId = deckId;
        this.frontText = frontText;
        this.backText = backText;
    }

    // --- Getters & Setters CƠ BẢN (Giữ nguyên) ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getDeckId() { return deckId; }
    public void setDeckId(int deckId) { this.deckId = deckId; }

    public String getFrontText() { return frontText; }
    public void setFrontText(String frontText) { this.frontText = frontText; }

    public String getBackText() { return backText; }
    public void setBackText(String backText) { this.backText = backText; }

    // --- GETTERS & SETTERS CHO TRẠNG THÁI RIÊNG TƯ ---

    // ⭐ FIX 4: Setter/Getter cho trạng thái Đã học (Dùng bởi StudyController) ⭐
    public boolean isLearnedByUser() {
        return isLearnedByUser;
    }
    public void setLearnedByUser(boolean learnedByUser) {
        this.isLearnedByUser = learnedByUser;
    }

    // ⭐ FIX 5: Setter/Getter cho trạng thái Yêu thích (Dùng bởi StudyController/Activity) ⭐
    public boolean isFavorite() {
        return isFavorite;
    }
    public void setFavorite(boolean favorite) {
        this.isFavorite = favorite;
    }


    public Deck getDeck() { return deck; }
    public void setDeck(Deck deck) { this.deck = deck; }

    @Override
    public String toString() {
        return frontText + " - " + backText;
    }
}