package com.example.flashcardapp.model;

/**
 * Model cho bảng Favorite.
 * Lưu trữ mối quan hệ 1-n giữa User và Flashcard yêu thích.
 */
public class Favorite {
    private int id;
    private int userId;
    private int flashcardId;

    public Favorite() {
        // Constructor mặc định
    }

    public Favorite(int id, int userId, int flashcardId) {
        this.id = id;
        this.userId = userId;
        this.flashcardId = flashcardId;
    }

    // Constructor dùng khi thêm mới (ID sẽ là AUTOINCREMENT)
    public Favorite(int userId, int flashcardId) {
        this.userId = userId;
        this.flashcardId = flashcardId;
    }

    // Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getFlashcardId() {
        return flashcardId;
    }

    public void setFlashcardId(int flashcardId) {
        this.flashcardId = flashcardId;
    }
}