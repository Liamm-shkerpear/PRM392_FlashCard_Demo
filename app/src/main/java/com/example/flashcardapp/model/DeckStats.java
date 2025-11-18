package com.example.flashcardapp.model;

public class DeckStats {
    private int cardCount;
    private int learnedCount;
    private double averageRating;
    private int favoriteCount; // NEW: Số thẻ yêu thích

    // Cập nhật Constructor
    public DeckStats(int cardCount, int learnedCount, double averageRating, int favoriteCount) {
        this.cardCount = cardCount;
        this.learnedCount = learnedCount;
        this.averageRating = averageRating;
        this.favoriteCount = favoriteCount; // Khởi tạo NEW
    }

    // Getters
    public int getCardCount() {
        return cardCount;
    }

    public int getLearnedCount() {
        return learnedCount;
    }

    // NEW Getter
    public int getFavoriteCount() {
        return favoriteCount;
    }

    public double getAverageRating() {
        // Làm tròn 1 chữ số thập phân
        return Math.round(averageRating * 10.0) / 10.0;
    }

    // Tính toán % hoàn thành
    public int getProgressPercentage() {
        if (cardCount == 0) return 0;
        return (int) ((learnedCount / (double) cardCount) * 100);
    }
}