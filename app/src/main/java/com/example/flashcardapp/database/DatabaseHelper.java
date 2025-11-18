package com.example.flashcardapp.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "flashcard_app.db";
    public static final int DATABASE_VERSION = 3;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Bảng User
        db.execSQL("CREATE TABLE User (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, email TEXT, password TEXT, loggedIn INTEGER)");

        // Bảng Deck
        db.execSQL("CREATE TABLE Deck (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER, title TEXT, description TEXT)");

        // ⭐ SỬA: Bảng Flashcard - Xóa cột favorite ⭐
        db.execSQL("CREATE TABLE Flashcard (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "deckId INTEGER, frontText TEXT, backText TEXT) " );

        // ⭐ BỔ SUNG: Bảng Favorite cho từng User ⭐
        db.execSQL("CREATE TABLE Favorite (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER, flashcardId INTEGER)");

        // Bảng Feedback
        db.execSQL("CREATE TABLE Feedback (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER, deckId INTEGER, rating INTEGER, " +
                "comment TEXT, createdAt TEXT)");
        db.execSQL("CREATE TABLE LearningStatus (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER, flashcardId INTEGER, " +
                "isLearned INTEGER DEFAULT 0, " + // 0: Chưa học, 1: Đã học
                "lastStudied TEXT)"); // Có thể thêm thời gian học gần nhất

        // Bảng StudyProgress (phục vụ thống kê)
        db.execSQL("CREATE TABLE StudyProgress (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER, deckId INTEGER, totalCards INTEGER, " +
                "learnedCards INTEGER, favoriteCards INTEGER)");

        // Thêm dữ liệu mẫu
        seedData(db);
    }

    private void seedData(SQLiteDatabase db) {

        // ===== USER =====
        db.execSQL("INSERT INTO User (name, email, password, loggedIn) VALUES " +
                "('Khoa', 'khoa@example.com', '123', 0)," +
                "('Linh', 'linh@example.com', '123', 0)," +
                "('Tuan', 'tuan@example.com', '123', 0)," +
                "('Mai', 'mai@example.com', '123', 0)," +
                "('An', 'an@example.com', '123', 1)");

        // ===== DECK =====
        db.execSQL("INSERT INTO Deck (userId, title, description) VALUES " +
                "(1, 'Từ vựng cơ bản', 'Flashcard học từ vựng cơ bản')," +
                "(1, 'Ngữ pháp tiếng Anh', 'Ôn tập cấu trúc ngữ pháp')," +
                "(2, 'IT Vocabulary', 'Thuật ngữ CNTT thường dùng')," +
                "(2, 'IELTS Writing', 'Ideas + Collocations')," +
                "(3, 'JLPT N5 Words', 'Từ vựng tiếng Nhật N5')," +
                "(4, 'Korean Basic', 'Từ vựng tiếng Hàn sơ cấp')");

        // ===== FLASHCARD =====
        db.execSQL(
                "INSERT INTO Flashcard (deckId, frontText, backText) VALUES " +
                        // Deck 1
                        "(1, 'Apple', 'Quả táo')," +
                        "(1, 'Banana', 'Quả chuối')," +
                        "(1, 'Dog', 'Con chó')," +
                        "(1, 'Cat', 'Con mèo')," +

                        // Deck 2
                        "(2, 'Be going to', 'Dự định tương lai')," +
                        "(2, 'Present Perfect', 'Hiện tại hoàn thành')," +
                        "(2, 'Passive Voice', 'Câu bị động')," +
                        "(2, 'Reported Speech', 'Câu tường thuật')," +

                        // Deck 3
                        "(3, 'Database', 'Cơ sở dữ liệu')," +
                        "(3, 'Compiler', 'Trình biên dịch')," +
                        "(3, 'Frontend', 'Giao diện người dùng')," +
                        "(3, 'Backend', 'Xử lý phía server')," +
                        "(3, 'Algorithm', 'Thuật toán')," +

                        // Deck 4
                        "(4, 'Increase', 'Tăng lên')," +
                        "(4, 'Decline', 'Suy giảm')," +
                        "(4, 'In conclusion', 'Kết lại')," +
                        "(4, 'It is believed that', 'Người ta tin rằng')," +
                        "(4, 'Significant', 'Đáng kể')," +

                        // Deck 5
                        "(5, 'ありがとう', 'Cảm ơn')," +
                        "(5, 'ねこ', 'Con mèo')," +
                        "(5, 'いぬ', 'Con chó')," +
                        "(5, 'がくせい', 'Học sinh')," +
                        "(5, 'みず', 'Nước')," +

                        // Deck 6
                        "(6, '안녕하세요', 'Xin chào')," +
                        "(6, '사랑', 'Tình yêu')," +
                        "(6, '학교', 'Trường học')," +
                        "(6, '물', 'Nước')," +
                        "(6, '친구', 'Bạn bè')"
        );

        // ===== LEARNING STATUS =====
        db.execSQL(
                "INSERT INTO LearningStatus (userId, flashcardId, isLearned) VALUES " +
                        "(1, 1, 1), (1, 2, 0), (1, 3, 1), (1, 4, 0)," +
                        "(2, 5, 1), (2, 6, 1), (2, 7, 0), (2, 8, 0)," +
                        "(3, 9, 1), (3, 10, 1), (3, 11, 0), (3, 12, 0)," +
                        "(4, 17, 1), (4, 18, 0)," +
                        "(5, 21, 1), (5, 22, 1), (5, 23, 0)"
        );

        // ===== FAVORITE =====
        db.execSQL(
                "INSERT INTO Favorite (userId, flashcardId) VALUES " +
                        "(1, 1), (1, 3)," +
                        "(2, 6), (2, 7)," +
                        "(3, 10), (3, 12)," +
                        "(4, 18)," +
                        "(5, 21), (5, 23)"
        );

        // ===== FEEDBACK =====
        db.execSQL(
                "INSERT INTO Feedback (userId, deckId, rating, comment, createdAt) VALUES " +
                        "(1, 1, 5, 'Bộ thẻ rất dễ học!', '2025-11-10')," +
                        "(1, 2, 4, 'Giải thích tốt nhưng cần ví dụ.', '2025-11-10')," +
                        "(2, 3, 5, 'Thuật ngữ CNTT rất chuẩn.', '2025-11-10')," +
                        "(3, 5, 4, 'Từ vựng N5 rất hữu ích.', '2025-11-10')," +
                        "(4, 6, 5, 'Từ vựng tiếng Hàn dễ nhớ.', '2025-11-10')"
        );

        // ===== STUDY PROGRESS =====
        db.execSQL(
                "INSERT INTO StudyProgress (userId, deckId, totalCards, learnedCards, favoriteCards) VALUES " +
                        "(1, 1, 4, 2, 1)," +
                        "(1, 2, 4, 2, 1)," +
                        "(2, 3, 5, 2, 1)," +
                        "(2, 4, 5, 1, 1)," +
                        "(3, 5, 5, 2, 1)," +
                        "(4, 6, 5, 1, 1)"
        );
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS User");
        db.execSQL("DROP TABLE IF EXISTS Deck");
        db.execSQL("DROP TABLE IF EXISTS Flashcard");
        db.execSQL("DROP TABLE IF EXISTS Favorite"); // ⭐ BỔ SUNG: Xóa bảng Favorite ⭐
        db.execSQL("DROP TABLE IF EXISTS Feedback");
        db.execSQL("DROP TABLE IF EXISTS StudyProgress");
        db.execSQL("DROP TABLE IF EXISTS LearningStatus");
        onCreate(db);
    }
}