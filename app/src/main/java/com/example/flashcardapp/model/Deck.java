package com.example.flashcardapp.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Deck implements Serializable {
    private int id;
    private int userId;
    private String title;
    private String description;

    // Quan hệ
    private User user;
    private List<Flashcard> flashcards = new ArrayList<>();
    private List<Feedback> feedbacks = new ArrayList<>();

    public Deck() {}

    public Deck(int id, int userId, String title, String description) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.description = description;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public List<Flashcard> getFlashcards() { return flashcards; }
    public List<Feedback> getFeedbacks() { return feedbacks; }

    public void addFlashcard(Flashcard flashcard) { flashcards.add(flashcard); }
    public void addFeedback(Feedback feedback) { feedbacks.add(feedback); }

    @Override
    public String toString() {
        return title + " - " + description;
    }
}
