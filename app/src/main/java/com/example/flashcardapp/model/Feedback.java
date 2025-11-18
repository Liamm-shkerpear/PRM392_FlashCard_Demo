package com.example.flashcardapp.model;

import java.io.Serializable;

public class Feedback implements Serializable {
    private int id;
    private int userId;
    private int deckId;
    private int rating;
    private String comment;
    private String createdAt;

    // Quan hệ
    private User user;
    private Deck deck;

    public Feedback() {}

    public Feedback(int id, int userId, int deckId, int rating, String comment, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.deckId = deckId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getDeckId() { return deckId; }
    public void setDeckId(int deckId) { this.deckId = deckId; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Deck getDeck() { return deck; }
    public void setDeck(Deck deck) { this.deck = deck; }

    @Override
    public String toString() {
        return "⭐ " + rating + "/5 - " + comment;
    }
}