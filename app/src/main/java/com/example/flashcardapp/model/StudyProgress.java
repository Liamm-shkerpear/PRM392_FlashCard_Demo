package com.example.flashcardapp.model;

import java.io.Serializable;

public class StudyProgress implements Serializable {
    private int id;
    private int userId;
    private int deckId;
    private int totalCards;
    private int learnedCards;
    private int favoriteCards;

    // Quan hệ
    private User user;
    private Deck deck;

    public StudyProgress() {}

    public StudyProgress(int id, int userId, int deckId, int totalCards, int learnedCards, int favoriteCards) {
        this.id = id;
        this.userId = userId;
        this.deckId = deckId;
        this.totalCards = totalCards;
        this.learnedCards = learnedCards;
        this.favoriteCards = favoriteCards;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getDeckId() { return deckId; }
    public void setDeckId(int deckId) { this.deckId = deckId; }

    public int getTotalCards() { return totalCards; }
    public void setTotalCards(int totalCards) { this.totalCards = totalCards; }

    public int getLearnedCards() { return learnedCards; }
    public void setLearnedCards(int learnedCards) { this.learnedCards = learnedCards; }

    public int getFavoriteCards() { return favoriteCards; }
    public void setFavoriteCards(int favoriteCards) { this.favoriteCards = favoriteCards; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Deck getDeck() { return deck; }
    public void setDeck(Deck deck) { this.deck = deck; }
}
