package com.example.flashcardapp.controller;

import android.content.Context;
import com.example.flashcardapp.database.FlashcardDao;
import com.example.flashcardapp.model.Feedback;
import java.util.List;

public class FeedbackController {
    private FlashcardDao dao;

    public FeedbackController(Context context) {
        dao = new FlashcardDao(context);
    }

    public long submitFeedback(Feedback feedback) {
        return dao.insertFeedback(feedback);
    }

    public List<Feedback> getFeedbackByDeck(int deckId) {
        return dao.getFeedbackByDeck(deckId);
    }
}