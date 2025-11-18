package com.example.flashcardapp.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class User implements Serializable {
    private int id;
    private String name;
    private String email;
    private String password;
    private boolean loggedIn;

    // Quan hệ
    private List<Deck> decks = new ArrayList<>();
    private List<Feedback> feedbacks = new ArrayList<>();
    private List<StudyProgress> progresses = new ArrayList<>();

    public User() {}

    public User(int id, String name, String email, String password, boolean loggedIn) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.loggedIn = loggedIn;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isLoggedIn() { return loggedIn; }
    public void setLoggedIn(boolean loggedIn) { this.loggedIn = loggedIn; }

    public List<Deck> getDecks() { return decks; }
    public List<Feedback> getFeedbacks() { return feedbacks; }
    public List<StudyProgress> getProgresses() { return progresses; }

    public void addDeck(Deck deck) { decks.add(deck); }
    public void addFeedback(Feedback feedback) { feedbacks.add(feedback); }
    public void addProgress(StudyProgress progress) { progresses.add(progress); }

    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}