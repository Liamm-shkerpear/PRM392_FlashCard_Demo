package com.example.flashcardapp.view.activity;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.flashcardapp.R;
import com.example.flashcardapp.controller.DeckController; // Đã tạo ở bước trước
import com.example.flashcardapp.model.Deck;
import com.example.flashcardapp.util.SharedPrefManager;

public class CreateDeckActivity extends AppCompatActivity {

    private DeckController deckController;
    private EditText edtTitle;
    private EditText edtDescription;
    private Button btnCreate;
    private SharedPrefManager pref;
    private ImageButton btnClose;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        pref = new SharedPrefManager(this);
        currentUserId = pref.getUserId();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_deck);

        deckController = new DeckController(this);

        edtTitle = findViewById(R.id.edt_deck_title);
        edtDescription = findViewById(R.id.edt_deck_description);
        btnCreate = findViewById(R.id.btn_create_deck);
        btnClose = findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> {
            finish();
        });
        btnCreate.setOnClickListener(v -> createNewDeck());
    }

    private void createNewDeck() {
        String title = edtTitle.getText().toString().trim();
        String description = edtDescription.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Tên bộ thẻ không được để trống", Toast.LENGTH_SHORT).show();
            return;
        }

        Deck newDeck = new Deck();
        newDeck.setUserId(currentUserId);
        newDeck.setTitle(title);
        newDeck.setDescription(description);

        long result = deckController.createDeck(newDeck);

        if (result > 0) {
            Toast.makeText(this, "Tạo bộ thẻ thành công!", Toast.LENGTH_SHORT).show();

            // Xóa nội dung và quay lại màn hình chính
            edtTitle.setText("");
            edtDescription.setText("");
            finish();

            // **LƯU Ý:** Trong thực tế, bạn cần làm mới danh sách Deck ở MainActivity
        } else {
            Toast.makeText(this, "Lỗi khi tạo bộ thẻ.", Toast.LENGTH_SHORT).show();
        }
    }
}