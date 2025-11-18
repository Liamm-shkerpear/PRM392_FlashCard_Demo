package com.example.flashcardapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LearningStatusDao {
    private DatabaseHelper dbHelper;
    private static final String TABLE_STATUS = "LearningStatus";
    private static final String COL_USER_ID = "userId";
    private static final String COL_FLASHCARD_ID = "flashcardId";
    private static final String COL_IS_LEARNED = "isLearned";
    private static final String COL_LAST_STUDIED = "lastStudied";

    public LearningStatusDao(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    private String getCurrentDateTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return dateFormat.format(new Date());
    }

    /**
     * Cập nhật hoặc chèn trạng thái học tập của thẻ cho người dùng.
     */
    public void updateLearnedStatus(int userId, int flashcardId, boolean learned) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_LEARNED, learned ? 1 : 0);
        values.put(COL_LAST_STUDIED, getCurrentDateTime());

        // Kiểm tra xem trạng thái đã tồn tại chưa
        int rowsAffected = db.update(TABLE_STATUS, values,
                COL_USER_ID + " = ? AND " + COL_FLASHCARD_ID + " = ?",
                new String[]{String.valueOf(userId), String.valueOf(flashcardId)});

        // Nếu chưa tồn tại, thực hiện INSERT
        if (rowsAffected == 0) {
            values.put(COL_USER_ID, userId);
            values.put(COL_FLASHCARD_ID, flashcardId);
            db.insert(TABLE_STATUS, null, values);
        }
        db.close();
    }

    /**
     * Kiểm tra trạng thái "Đã học" của một thẻ cho người dùng cụ thể.
     */
    public boolean isFlashcardLearned(int userId, int flashcardId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        boolean isLearned = false;

        String query = "SELECT " + COL_IS_LEARNED + " FROM " + TABLE_STATUS +
                " WHERE " + COL_USER_ID + " = ? AND " + COL_FLASHCARD_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId), String.valueOf(flashcardId)};

        try {
            cursor = db.rawQuery(query, selectionArgs);
            if (cursor.moveToFirst()) {
                // Nếu có bản ghi, kiểm tra giá trị isLearned
                isLearned = cursor.getInt(0) == 1;
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return isLearned;
    }
}