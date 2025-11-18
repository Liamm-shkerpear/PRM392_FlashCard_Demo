package com.example.flashcardapp.model;

public class LearningStatus {
    // Note: The primary key in the DB is likely composite (userId, flashcardId),
    // but the DB helper defined a simple 'id'. We'll keep 'id' here for compatibility,
    // though the core data is the foreign keys.
    private int id;
    private int userId;
    private int flashcardId;
    private int isLearned; // 0 or 1
    private String lastStudied;

    // Constructor for creating/updating status
    public LearningStatus(int userId, int flashcardId, int isLearned, String lastStudied) {
        this.userId = userId;
        this.flashcardId = flashcardId;
        this.isLearned = isLearned;
        this.lastStudied = lastStudied;
    }

    // Constructor for retrieving from DB
    public LearningStatus(int id, int userId, int flashcardId, int isLearned, String lastStudied) {
        this.id = id;
        this.userId = userId;
        this.flashcardId = flashcardId;
        this.isLearned = isLearned;
        this.lastStudied = lastStudied;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getFlashcardId() { return flashcardId; }
    public void setFlashcardId(int flashcardId) { this.flashcardId = flashcardId; }
    public int getIsLearned() { return isLearned; }
    public void setIsLearned(int isLearned) { this.isLearned = isLearned; }
    public String getLastStudied() { return lastStudied; }
    public void setLastStudied(String lastStudied) { this.lastStudied = lastStudied; }
}