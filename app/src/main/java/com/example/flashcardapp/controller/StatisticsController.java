package com.example.flashcardapp.controller;

import android.content.Context;
import com.example.flashcardapp.database.FlashcardDao;
import com.example.flashcardapp.model.Statistics;

public class StatisticsController {
    private FlashcardDao dao;

    public StatisticsController(Context context) {
        dao = new FlashcardDao(context);
    }

    public Statistics getStatistics(int userId) {
        return dao.calculateStatistics(userId);
    }
}