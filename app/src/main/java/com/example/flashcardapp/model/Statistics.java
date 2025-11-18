package com.example.flashcardapp.model;

import java.io.Serializable;

public class Statistics implements Serializable {
    private int userId;
    private int totalDecks;
    private int totalCards;
    private int learnedCards;
    private int favoriteCards;
    private double quizAverage;

    // Quan hệ
    private User user;

    public Statistics() {}

    public Statistics(int userId, int totalDecks, int totalCards, int learnedCards, int favoriteCards, double quizAverage) {
        this.userId = userId;
        this.totalDecks = totalDecks;
        this.totalCards = totalCards;
        this.learnedCards = learnedCards;
        this.favoriteCards = favoriteCards;
        this.quizAverage = quizAverage;
    }

    // Getters & Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getTotalDecks() { return totalDecks; }
    public void setTotalDecks(int totalDecks) { this.totalDecks = totalDecks; }

    public int getTotalCards() { return totalCards; }
    public void setTotalCards(int totalCards) { this.totalCards = totalCards; }

    public int getLearnedCards() { return learnedCards; }
    public void setLearnedCards(int learnedCards) { this.learnedCards = learnedCards; }

    public int getFavoriteCards() { return favoriteCards; }
    public void setFavoriteCards(int favoriteCards) { this.favoriteCards = favoriteCards; }

    public double getQuizAverage() { return quizAverage; }
    public void setQuizAverage(double quizAverage) { this.quizAverage = quizAverage; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
