package com.example.flashcardapp.controller;

import android.content.Context;
import com.example.flashcardapp.database.FlashcardDao;
import com.example.flashcardapp.model.Deck;
import com.example.flashcardapp.model.DeckStats;
import com.example.flashcardapp.model.Feedback;
import com.example.flashcardapp.model.Flashcard;
import com.example.flashcardapp.util.SharedPrefManager;

import java.util.List;

public class DeckController {
    private FlashcardDao dao;
    private int currentUserId;
    public DeckController(Context context) {
        dao = new FlashcardDao(context);
        SharedPrefManager pref = new SharedPrefManager(context);
        this.currentUserId = pref.getUserId();
    }
    public List<Deck> getAllDecks() {
        return dao.getAllDecks(); // Gọi phương thức sẽ được tạo trong FlashcardDao
    }
    // UC04: Xem danh sách bộ flashcard
    public List<Deck> getDecksForUser(int userId) {
        return dao.getDecksByUserId(userId);
    }

    // UC05: Tạo bộ flashcard mới
    public long createDeck(Deck deck) {
        return dao.insertDeck(deck);
    }

    // UC07: Xóa Deck
    public int deleteDeck(int deckId) {
        return dao.deleteDeck(deckId);
    }

    // UC06: Thêm Flashcard vào bộ
    public long addFlashcard(Flashcard card) {
        return dao.insertFlashcard(card);
    }

    // UC07: Sửa Flashcard
    public int updateFlashcard(Flashcard card) {
        return dao.updateFlashcard(card);
    }

    // UC07: Xóa Flashcard
    public int deleteFlashcard(int flashcardId) {
        return dao.deleteFlashcard(flashcardId);
    }

    // Lấy Flashcard theo Deck ID
    public List<Flashcard> getFlashcardsInDeck(int deckId) {
        return dao.getAllFlashcards(deckId);
    }
    public List<Flashcard> searchFlashcardsInDeck(int deckId, String keyword) {
        return dao.searchFlashcardsInDeck(deckId, keyword);
    }
    public List<Deck> searchDecks(String keyword) {
        return dao.searchDecks(keyword);
    }
    public DeckStats getDeckStats(int deckId ) {
        // 1. Tính tổng số thẻ (Card Count)
        int cardCount = dao.countCardsInDeck(deckId);

        // 2. Tính số thẻ đã học (Learned Count)
        int learnedCount = dao.countLearnedCardsInDeck(deckId, currentUserId);

        // 3. Tính số thẻ yêu thích (NEW)
        int favoriteCount = dao.countFavoriteCardsInDeck(deckId, currentUserId); // Sử dụng hàm đếm mới

        // 4. Tính Rating trung bình (Average Rating)
        double averageRating = dao.getAverageRating(deckId);

        // Trả về đối tượng DeckStats đã được tính toán (Cập nhật Constructor)
        return new DeckStats(cardCount, learnedCount, averageRating, favoriteCount);
    }
    public void toggleFavorite(int flashcardId, boolean isFavorite) {
        // ⭐ FIX LỖI: Gọi phương thức toggleFavorite mới trong DAO ⭐
        // DAO.toggleFavorite là VOID, nên Controller cũng nên là VOID hoặc xử lý ngoại lệ.
        dao.toggleFavorite(currentUserId, flashcardId, isFavorite);
    }
    // Thêm hàm insertFeedback bị thiếu
    public long insertFeedback(Feedback feedback) {
        return dao.insertFeedback(feedback);
    }
    // UC10: Lấy Feedback của người dùng cho Deck này (MỚI)
    public Feedback getFeedbackByUserAndDeck(int userId, int deckId) {
        // Gọi đến DAO để truy vấn 1 bản ghi Feedback duy nhất
        return dao.getFeedback(userId, deckId);
    }

    // UC10: Cập nhật Feedback đã tồn tại (MỚI)
    public int updateFeedback(Feedback feedback) {
        // Gọi đến DAO để update bản ghi Feedback dựa trên ID
        return dao.updateFeedback(feedback);
    }


}
