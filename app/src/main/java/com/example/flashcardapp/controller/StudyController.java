package com.example.flashcardapp.controller;// File: com.example.flashcardapp.controller.StudyController.java

import android.content.Context;
import com.example.flashcardapp.database.FlashcardDao;
import com.example.flashcardapp.database.LearningStatusDao; // Bổ sung
import com.example.flashcardapp.model.Flashcard;
import com.example.flashcardapp.util.SharedPrefManager; // Bổ sung

import java.util.List;

public class StudyController {
    private FlashcardDao flashcardDao;
    private LearningStatusDao learningStatusDao; // Khai báo DAO mới
    private int currentUserId;

    public StudyController(Context context) {
        this.flashcardDao = new FlashcardDao(context);
        this.learningStatusDao = new LearningStatusDao(context); // Khởi tạo DAO mới

        // Lấy userId từ SharedPreferences
        SharedPrefManager pref = new SharedPrefManager(context);
        this.currentUserId = pref.getUserId();
    }

    // Lấy toàn bộ thẻ để học VÀ CẬP NHẬT TRẠNG THÁI HỌC TẬP CÁ NHÂN
    public List<Flashcard> getFlashcardsToStudy(int deckId) {
        List<Flashcard> cards = flashcardDao.getAllFlashcards(deckId);

        // Vòng lặp qua danh sách và thiết lập trạng thái learned riêng cho người dùng hiện tại
        for (Flashcard card : cards) {
            boolean learned = learningStatusDao.isFlashcardLearned(currentUserId, card.getId());
            card.setLearnedByUser(learned);
        }

        return cards;
    }

    // UC08: Đánh dấu "đã nhớ" hoặc "chưa nhớ" (SỬ DỤNG DAO MỚI)
    public void markAsLearned(int flashcardId, boolean learned) {
        learningStatusDao.updateLearnedStatus(currentUserId, flashcardId, learned);

        // TODO: Cập nhật StudyProgress (thống kê tổng quát) nếu cần
    }
}