package com.example.flashcardapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.flashcardapp.model.Deck;
import com.example.flashcardapp.model.Feedback;
import com.example.flashcardapp.model.Flashcard;
import com.example.flashcardapp.model.Statistics;
import com.example.flashcardapp.model.User;

import java.util.ArrayList;
import java.util.List;

public class FlashcardDao {
    private DatabaseHelper helper;

    public FlashcardDao(Context context) {
        this.helper = new DatabaseHelper(context);
    }

    // ---------------------------
    // 📊 PHƯƠNG THỨC THỐNG KÊ (Đã sửa để dùng LearningStatus)
    // ---------------------------

    // 1. Tính tổng số thẻ trong Deck
    public int countCardsInDeck(int deckId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        int count = 0;
        Cursor cursor = null;
        try {
            String query = "SELECT COUNT(id) FROM Flashcard WHERE deckId = ?";
            cursor = db.rawQuery(query, new String[]{String.valueOf(deckId)});
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return count;
    }

    /**
     * ⭐ FIX: SỬA LỖI - Đổi chữ ký và dùng bảng LearningStatus để đếm thẻ Đã học.
     */
    public int countLearnedCardsInDeck(int deckId, int userId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        int count = 0;
        Cursor cursor = null;
        try {
            String query = "SELECT COUNT(F.id) FROM Flashcard F " +
                    "INNER JOIN LearningStatus LS ON F.id = LS.flashcardId " +
                    "WHERE F.deckId = ? AND LS.userId = ? AND LS.isLearned = 1";
            cursor = db.rawQuery(query, new String[]{String.valueOf(deckId), String.valueOf(userId)});
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return count;
    }

    public int countFavoriteCardsInDeck(int deckId, int userId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        int count = 0;
        Cursor cursor = null;

        String query = "SELECT COUNT(F.id) FROM Flashcard F " +
                "INNER JOIN Favorite FAV ON F.id = FAV.flashcardId " +
                "WHERE F.deckId = ? AND FAV.userId = ?";

        try {
            cursor = db.rawQuery(query, new String[]{String.valueOf(deckId), String.valueOf(userId)});

            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception e) {
            // Log the exception
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return count;
    }

    // ⭐ FIX: XÓA PHƯƠNG THỨC updateFavoriteStatus CŨ - Logic đã chuyển sang toggleFavorite ⭐
    // ...

    // 3. Tính Rating trung bình
    public double getAverageRating(int deckId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        double avg = 0.0;
        Cursor cursor = null;
        try {
            String query = "SELECT AVG(rating) FROM Feedback WHERE deckId = ?";
            cursor = db.rawQuery(query, new String[]{String.valueOf(deckId)});
            if (cursor.moveToFirst()) {
                avg = cursor.getDouble(0);
            }
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return avg;
    }

    // ---------------------------
    // 📚 UC04: XEM & UC05: TẠO DECK
    // ---------------------------
    public long insertDeck(Deck deck) {
        SQLiteDatabase db = helper.getWritableDatabase();
        long result = -1;
        try {
            ContentValues values = new ContentValues();
            values.put("userId", deck.getUserId());
            values.put("title", deck.getTitle());
            values.put("description", deck.getDescription());
            result = db.insert("Deck", null, values);
        } finally {
            if (db != null) db.close();
        }
        return result;
    }

    public List<Deck> getDecksByUserId(int userId) {
        List<Deck> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT * FROM Deck WHERE userId=?", new String[]{String.valueOf(userId)});
            while (c.moveToNext()) {
                Deck d = new Deck(
                        c.getInt(0),
                        c.getInt(1),
                        c.getString(2),
                        c.getString(3)
                );
                list.add(d);
            }
        } finally {
            if (c != null) c.close();
            if (db != null) db.close();
        }
        return list;
    }

    // ---------------------------
    // ✏️ UC07: SỬA/XÓA FLASHCARD VÀ DECK
    // ---------------------------
    public int updateFlashcard(Flashcard card) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int result = 0;
        try {
            ContentValues values = new ContentValues();
            values.put("frontText", card.getFrontText());
            values.put("backText", card.getBackText());
            // FIX: Đảm bảo không còn put("learned") hay put("favorite")
            result = db.update("Flashcard", values, "id=?", new String[]{String.valueOf(card.getId())});
        } finally {
            if (db != null) db.close();
        }
        return result;
    }

    public int deleteFlashcard(int flashcardId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int result = 0;
        try {
            // FIX: Xóa các bản ghi liên quan trong Favorite và LearningStatus
            db.delete("Favorite", "flashcardId=?", new String[]{String.valueOf(flashcardId)});
            db.delete("LearningStatus", "flashcardId=?", new String[]{String.valueOf(flashcardId)});
            result = db.delete("Flashcard", "id=?", new String[]{String.valueOf(flashcardId)});
        } finally {
            if (db != null) db.close();
        }
        return result;
    }

    public int deleteDeck(int deckId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int result = 0;

        // ⭐ BẮT ĐẦU TRANSACTION để đảm bảo mọi thao tác đều thành công hoặc thất bại ⭐
        db.beginTransaction();
        try {
            // 1. LẤY TẤT CẢ ID của Flashcard thuộc Deck này
            Cursor c = db.rawQuery("SELECT id FROM Flashcard WHERE deckId=?", new String[]{String.valueOf(deckId)});
            List<String> flashcardIds = new ArrayList<>();
            while (c.moveToNext()) {
                flashcardIds.add(String.valueOf(c.getInt(0)));
            }
            c.close();

            String flashcardIdList = "(" + String.join(",", flashcardIds) + ")"; // Tạo chuỗi (id1, id2, id3)

            // 2. Xóa các bản ghi liên quan trong LearningStatus và Favorite
            if (!flashcardIds.isEmpty()) {
                db.delete("LearningStatus", "flashcardId IN " + flashcardIdList, null);
                db.delete("Favorite", "flashcardId IN " + flashcardIdList, null);
            }

            // 3. Xóa các bảng phụ thuộc trực tiếp
            db.delete("Flashcard", "deckId=?", new String[]{String.valueOf(deckId)});
            db.delete("Feedback", "deckId=?", new String[]{String.valueOf(deckId)});
            db.delete("StudyProgress", "deckId=?", new String[]{String.valueOf(deckId)});

            // 4. Xóa Deck chính
            result = db.delete("Deck", "id=?", new String[]{String.valueOf(deckId)});

            db.setTransactionSuccessful(); // Đánh dấu transaction thành công

        } catch (Exception e) {
            // Xử lý lỗi nếu cần
            e.printStackTrace();
        } finally {
            db.endTransaction(); // ⭐ KẾT THÚC TRANSACTION (Commit hoặc Rollback) ⭐
            if (db != null) db.close(); // Đóng DB sau khi kết thúc transaction
        }
        return result;
    }

    // ⭐ FIX: XÓA PHƯƠNG THỨC updateFlashcardLearnedStatus CŨ - Logic đã chuyển sang LearningStatusDao ⭐

    // ---------------------------
    // 🔍 UC11: TÌM KIẾM DECK
    // ---------------------------
    public List<Deck> searchDecks(String keyword) {
        List<Deck> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT * FROM Deck WHERE title LIKE ? OR description LIKE ?",
                    new String[]{"%" + keyword + "%", "%" + keyword + "%"});
            while (c.moveToNext()) {
                Deck d = new Deck(
                        c.getInt(0),
                        c.getInt(1),
                        c.getString(2),
                        c.getString(3)
                );
                list.add(d);
            }
        } finally {
            if (c != null) c.close();
            if (db != null) db.close();
        }
        return list;
    }

    // ---------------------------
    // 📌 CRUD CƠ BẢN
    // ---------------------------
    public long insertFlashcard(Flashcard card) {
        SQLiteDatabase db = helper.getWritableDatabase();
        long result = -1;
        try {
            ContentValues values = new ContentValues();
            values.put("deckId", card.getDeckId());
            values.put("frontText", card.getFrontText());
            values.put("backText", card.getBackText());
            // FIX: Đảm bảo không còn put("learned") hay put("favorite")
            result = db.insert("Flashcard", null, values);
        } finally {
            if (db != null) db.close();
        }
        return result;
    }

    public List<Flashcard> getAllFlashcards(int deckId) {
        List<Flashcard> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT id, deckId, frontText, backText FROM Flashcard WHERE deckId=?", new String[]{String.valueOf(deckId)});
            while (c.moveToNext()) {
                Flashcard f = new Flashcard(
                        c.getInt(0), // id
                        c.getInt(1), // deckId
                        c.getString(2), // frontText
                        c.getString(3)  // backText
                        // FIX: Constructor 4 tham số
                );
                list.add(f);
            }
        } finally {
            if (c != null) c.close();
            if (db != null) db.close();
        }
        return list;
    }

    // ---------------------------
    // ❤️ UC09: YÊU THÍCH FLASHCARD
    // ---------------------------
    public void toggleFavorite(int userId, int flashcardId, boolean isFavorite) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            if (isFavorite) {
                ContentValues values = new ContentValues();
                values.put("userId", userId);
                values.put("flashcardId", flashcardId);
                db.insertWithOnConflict("Favorite", null, values, SQLiteDatabase.CONFLICT_IGNORE);
            } else {
                db.delete("Favorite", "userId=? AND flashcardId=?",
                        new String[]{String.valueOf(userId), String.valueOf(flashcardId)});
            }
        } finally {
            if (db != null) db.close();
        }
    }

    public List<Flashcard> getFavoriteCards(int userId, int deckId) {
        List<Flashcard> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            String query = "SELECT T1.id, T1.deckId, T1.frontText, T1.backText FROM Flashcard T1 " +
                    "INNER JOIN Favorite T2 ON T1.id = T2.flashcardId " +
                    "WHERE T1.deckId=? AND T2.userId=?";

            c = db.rawQuery(query, new String[]{String.valueOf(deckId), String.valueOf(userId)});

            while (c.moveToNext()) {
                Flashcard f = new Flashcard(
                        c.getInt(0), // id
                        c.getInt(1), // deckId
                        c.getString(2), // frontText
                        c.getString(3) // backText
                        // FIX: Constructor 4 tham số
                );
                f.setFavorite(true); // Gán trạng thái yêu thích tạm thời cho Model
                list.add(f);
            }
        } finally {
            if (c != null) c.close();
            if (db != null) db.close();
        }
        return list;
    }

    // ⭐ FIX: XÓA CÁC PHƯƠNG THỨC MODEL ĐƯỢC CHÈN VÀO ĐÂY ⭐
    // public boolean isLearnedByUser() { ... }
    // public void setLearnedByUser(boolean learnedByUser) { ... }

    public boolean isFlashcardFavorite(int userId, int flashcardId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = null;
        boolean isFavorite = false;
        try {
            cursor = db.rawQuery("SELECT 1 FROM Favorite WHERE userId=? AND flashcardId=?",
                    new String[]{String.valueOf(userId), String.valueOf(flashcardId)});
            if (cursor.moveToFirst()) {
                isFavorite = true;
            }
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return isFavorite;
    }

    // ---------------------------
    // 💬 UC10: GỬI FEEDBACK
    // ---------------------------
    public long insertFeedback(Feedback feedback) {
        SQLiteDatabase db = helper.getWritableDatabase();
        long result = -1;
        try {
            ContentValues values = new ContentValues();
            values.put("userId", feedback.getUserId());
            values.put("deckId", feedback.getDeckId());
            values.put("rating", feedback.getRating());
            values.put("comment", feedback.getComment());
            values.put("createdAt", feedback.getCreatedAt());
            result = db.insert("Feedback", null, values);
        } finally {
            if (db != null) db.close();
        }
        return result;
    }

    public List<Feedback> getFeedbackByDeck(int deckId) {
        List<Feedback> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT * FROM Feedback WHERE deckId=?", new String[]{String.valueOf(deckId)});
            while (c.moveToNext()) {
                Feedback fb = new Feedback(
                        c.getInt(0),
                        c.getInt(1),
                        c.getInt(2),
                        c.getInt(3),
                        c.getString(4),
                        c.getString(5)
                );
                list.add(fb);
            }
        } finally {
            if (c != null) c.close();
            if (db != null) db.close();
        }
        return list;
    }

    public Feedback getFeedback(int userId, int deckId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Feedback feedback = null;
        Cursor cursor = null;

        String[] columns = {"id", "userId", "deckId", "rating", "comment", "createdAt"};
        String selection = "userId = ? AND deckId = ?";
        String[] selectionArgs = {String.valueOf(userId), String.valueOf(deckId)};

        try {
            cursor = db.query(
                    "Feedback",
                    columns,
                    selection,
                    selectionArgs,
                    null, null, null, "1"
            );

            if (cursor.moveToFirst()) {
                feedback = new Feedback(
                        cursor.getInt(0),
                        cursor.getInt(1),
                        cursor.getInt(2),
                        cursor.getInt(3),
                        cursor.getString(4),
                        cursor.getString(5)
                );
            }
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return feedback;
    }

    /**
     * Cập nhật thông tin (rating/comment/createdAt) của một Feedback đã tồn tại.
     */
    public int updateFeedback(Feedback feedback) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int result = 0;
        try {
            ContentValues values = new ContentValues();

            values.put("rating", feedback.getRating());
            values.put("comment", feedback.getComment());
            values.put("createdAt", feedback.getCreatedAt());

            result = db.update(
                    "Feedback",
                    values,
                    "id = ?",
                    new String[]{String.valueOf(feedback.getId())}
            );
        } finally {
            if (db != null) db.close();
        }
        return result;
    }

    // ---------------------------
    // 🔍 UC11: TÌM KIẾM FLASHCARD TRONG DECK CỤ THỂ
    // ---------------------------
    public List<Flashcard> searchFlashcardsInDeck(int deckId, String keyword) {
        List<Flashcard> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;

        String query = "SELECT id, deckId, frontText, backText FROM Flashcard WHERE deckId=? AND (frontText LIKE ? OR backText LIKE ?)";

        try {
            c = db.rawQuery(query,
                    new String[]{
                            String.valueOf(deckId),
                            "%" + keyword + "%",
                            "%" + keyword + "%"
                    });

            while (c.moveToNext()) {
                Flashcard f = new Flashcard(
                        c.getInt(0),
                        c.getInt(1),
                        c.getString(2),
                        c.getString(3)
                        // FIX: Constructor 4 tham số
                );
                list.add(f);
            }
        } finally {
            if (c != null) c.close();
            if (db != null) db.close();
        }
        return list;
    }
    public List<Deck> getAllDecks() {
        List<Deck> deckList = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor cursor = null;

        // ⭐ PHƯƠNG THỨC MỚI: Dùng JOIN để lấy TÊN người dùng (u.name AS userName) ⭐
        String selectQuery = "SELECT d.id AS deckId, d.userId, d.title, d.description, u.name AS userName " +
                "FROM Deck d " +
                "INNER JOIN User u ON d.userId = u.id";

        try {
            cursor = db.rawQuery(selectQuery, null);

            if (cursor.moveToFirst()) {
                // Lấy chỉ mục các cột
                int idIndex = cursor.getColumnIndex("deckId");
                int userIdIndex = cursor.getColumnIndex("userId");
                int titleIndex = cursor.getColumnIndex("title");
                int descriptionIndex = cursor.getColumnIndex("description");
                // Lấy chỉ mục của cột tên người dùng mới
                int userNameIndex = cursor.getColumnIndex("userName");

                do {
                    int id = cursor.getInt(idIndex);
                    int userId = cursor.getInt(userIdIndex);
                    String title = cursor.getString(titleIndex);
                    String description = cursor.getString(descriptionIndex);
                    String userName = cursor.getString(userNameIndex); // Lấy tên người dùng

                    Deck deck = new Deck(id, userId, title, description);


                    User creator = new User();
                    creator.setId(userId);
                    creator.setName(userName);

                    deck.setUser(creator); // Gán đối tượng User vào Deck Model

                    deckList.add(deck);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close(); // Đóng DB
        }
        return deckList;
    }
    public List<Flashcard> searchFlashcards(String keyword) {
        List<Flashcard> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT id, deckId, frontText, backText FROM Flashcard WHERE frontText LIKE ? OR backText LIKE ?",
                    new String[]{"%" + keyword + "%", "%" + keyword + "%"});
            while (c.moveToNext()) {
                Flashcard f = new Flashcard(
                        c.getInt(0),
                        c.getInt(1),
                        c.getString(2),
                        c.getString(3)
                        // FIX: Constructor 4 tham số
                );
                list.add(f);
            }
        } finally {
            if (c != null) c.close();
            if (db != null) db.close();
        }
        return list;
    }

    // ---------------------------
    // 📊 UC12: THỐNG KÊ HỌC TẬP
    // ---------------------------
    public Statistics calculateStatistics(int userId) {
        Statistics stats = new Statistics();
        stats.setUserId(userId);
        SQLiteDatabase db = helper.getReadableDatabase();

        // Tổng số deck
        Cursor c1 = db.rawQuery("SELECT COUNT(*) FROM Deck WHERE userId=?", new String[]{String.valueOf(userId)});
        if (c1.moveToFirst()) stats.setTotalDecks(c1.getInt(0));
        c1.close();

        // Tổng flashcards
        Cursor c2 = db.rawQuery("SELECT COUNT(*) FROM Flashcard INNER JOIN Deck ON Flashcard.deckId = Deck.id WHERE Deck.userId=?",
                new String[]{String.valueOf(userId)});
        if (c2.moveToFirst()) stats.setTotalCards(c2.getInt(0));
        c2.close();

        // Số flashcard đã học ⭐ FIX: Dùng bảng LearningStatus ⭐
        Cursor c3 = db.rawQuery("SELECT COUNT(LS.flashcardId) FROM LearningStatus LS " +
                        "INNER JOIN Flashcard F ON LS.flashcardId = F.id " +
                        "INNER JOIN Deck D ON F.deckId = D.id " +
                        "WHERE D.userId=? AND LS.isLearned=1",
                new String[]{String.valueOf(userId)});
        if (c3.moveToFirst()) stats.setLearnedCards(c3.getInt(0));
        c3.close();

        // Số flashcard yêu thích
        Cursor c4 = db.rawQuery("SELECT COUNT(*) FROM Favorite WHERE userId=?",
                new String[]{String.valueOf(userId)});
        if (c4.moveToFirst()) stats.setFavoriteCards(c4.getInt(0));
        c4.close();

        // Trung bình rating
        Cursor c5 = db.rawQuery("SELECT AVG(rating) FROM Feedback WHERE userId=?", new String[]{String.valueOf(userId)});
        if (c5.moveToFirst()) stats.setQuizAverage(c5.getDouble(0));
        c5.close();

        if (db != null) db.close();
        return stats;
    }
}