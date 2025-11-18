package com.example.flashcardapp.view.activity;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.flashcardapp.R;
import com.example.flashcardapp.controller.DeckController;
import com.example.flashcardapp.model.Deck;
import com.example.flashcardapp.model.DeckStats;
import com.example.flashcardapp.model.Feedback;
import com.example.flashcardapp.model.Flashcard;
import com.example.flashcardapp.util.SharedPrefManager;
import com.example.flashcardapp.view.activity.adapter.FlashcardManagerAdapter;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DeckDetailActivity extends AppCompatActivity implements FlashcardManagerAdapter.OnActionClickListener {

    public static final String EXTRA_DECK = "deck_object";
    private DeckController controller;
    private Deck currentDeck;
    private ListView lvFlashcards;
    private FlashcardManagerAdapter adapter;
    private TextView tvDeckTitle;
    private Button btnAddCard;
    private Button btnStudyNow;

    // NEW UI Components
    private ImageButton btnBack;
    private ImageButton btnShowFeedback;
    private LinearLayout layoutNoCards;
    private Button btnAddCardEmpty;

    // NEW Stats TextViews (Ánh xạ từ layout_deck_stats.xml)
    private TextView txtTotalCards;
    private TextView txtLearnedCards;
    private TextView txtFavoriteCards;
    private TextView txtAverageRating;

    private SharedPrefManager pref;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        pref = new SharedPrefManager(this);
        currentUserId = pref.getUserId();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deck_detail);

        controller = new DeckController(this);
        lvFlashcards = findViewById(R.id.lv_flashcards);
        tvDeckTitle = findViewById(R.id.tv_detail_deck_title);
        btnAddCard = findViewById(R.id.btn_add_flashcard);
        btnStudyNow = findViewById(R.id.btn_study_now);

        // 1. Ánh xạ các UI MỚI
        btnBack = findViewById(R.id.btn_back);
        btnShowFeedback = findViewById(R.id.btn_show_feedback_dialog);
        layoutNoCards = findViewById(R.id.layout_no_cards);
        btnAddCardEmpty = findViewById(R.id.btn_add_card_empty);

        // Ánh xạ các TextView thống kê
        txtTotalCards = findViewById(R.id.txtTotalCards);
        txtLearnedCards = findViewById(R.id.txtLearnedCards);
        txtFavoriteCards = findViewById(R.id.txtFavoriteCards);
        txtAverageRating = findViewById(R.id.txtAverageRating);

        // 2. Nhận dữ liệu Deck từ Intent
        if (getIntent().hasExtra(EXTRA_DECK)) {
            currentDeck = (Deck) getIntent().getSerializableExtra(EXTRA_DECK);
            tvDeckTitle.setText(currentDeck.getTitle());
            checkOwnershipAndSetUI();
            // Tải dữ liệu và Thống kê lần đầu
            loadFlashcards();
            loadDeckStats();
        } else {
            Toast.makeText(this, "Không tìm thấy thông tin bộ thẻ.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 3. Xử lý Nút Back MỚI
        btnBack.setOnClickListener(v -> finish());

        // 4. Xử lý Thêm Flashcard (UC06) - Gắn cho cả hai nút
        View.OnClickListener addCardListener = v -> showAddEditDialog(null);
        btnAddCard.setOnClickListener(addCardListener);
        if (btnAddCardEmpty != null) {
            btnAddCardEmpty.setOnClickListener(addCardListener);
        }

        // 5. Xử lý Học ngay (UC08)
        btnStudyNow.setOnClickListener(v -> {
            Intent intent = new Intent(DeckDetailActivity.this, StudyActivity.class);
            intent.putExtra(StudyActivity.EXTRA_DECK_ID, currentDeck.getId());
            startActivity(intent);
        });

        // 6. Xử lý Nút Đánh giá (UC10)
        btnShowFeedback.setOnClickListener(v -> showFeedbackDialog());
    }

    /**
     * Tải và cập nhật các chỉ số thống kê của Deck (Tổng thẻ, Đã học, Yêu thích, Rating).
     */
    private void loadDeckStats() {
        if (currentDeck == null) return;

        DeckStats stats = controller.getDeckStats(currentDeck.getId());

        // Cập nhật UI Thống kê
        txtTotalCards.setText(String.valueOf(stats.getCardCount()));
        txtLearnedCards.setText(String.valueOf(stats.getLearnedCount()));
        txtFavoriteCards.setText(String.valueOf(stats.getFavoriteCount()));
        // Hiển thị Rating, làm tròn 1 chữ số thập phân
        txtAverageRating.setText(String.format(Locale.getDefault(), "%.1f ⭐", stats.getAverageRating()));

        // Vô hiệu hóa nút Học ngay nếu không có thẻ
        btnStudyNow.setEnabled(stats.getCardCount() > 0);
    }

    /**
     * Tải danh sách Flashcard và xử lý hiển thị khi danh sách trống.
     */
    private void loadFlashcards() {
        if (currentDeck == null) return;
        List<Flashcard> cards = controller.getFlashcardsInDeck(currentDeck.getId());
        boolean isOwner = (currentDeck.getUserId() == currentUserId);
        // Xử lý hiển thị danh sách Flashcard
        if (cards.isEmpty()) {
            layoutNoCards.setVisibility(View.VISIBLE);
            lvFlashcards.setVisibility(View.GONE);
            // Có thể ẩn nút "Học ngay" lớn nếu không có thẻ
            btnStudyNow.setVisibility(View.GONE);
        } else {
            layoutNoCards.setVisibility(View.GONE);
            lvFlashcards.setVisibility(View.VISIBLE);
            btnStudyNow.setVisibility(View.VISIBLE);
        }

        if (adapter == null) {
            adapter = new FlashcardManagerAdapter(this, cards, controller, this, isOwner);
            lvFlashcards.setAdapter(adapter);
        } else {
            adapter.setList(cards);
            adapter.setIsOwner(isOwner);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFlashcards();
        loadDeckStats();
    }

    @Override
    public void onDataChanged() {
        // Gọi lại khi có sự kiện Thêm/Sửa/Xóa thẻ
        loadFlashcards();
        loadDeckStats();
    }

    /**
     * Hiển thị Dialog Gửi Đánh giá (UC10)
     */
    private void showFeedbackDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        // Giả định R.layout.dialog_feedback là layout bạn đã tạo
        View view = getLayoutInflater().inflate(R.layout.dialog_feedback, null);
        builder.setView(view);

        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        EditText edtComment = view.findViewById(R.id.edtFeedbackComment);

        // 1. KIỂM TRA ĐÁNH GIÁ CŨ
        Feedback existingFeedback = controller.getFeedbackByUserAndDeck(currentUserId, currentDeck.getId());

        boolean isEditing = (existingFeedback != null);

        // 2. HIỂN THỊ DỮ LIỆU CŨ (Nếu có)
        if (isEditing) {
            ratingBar.setRating(existingFeedback.getRating());
            edtComment.setText(existingFeedback.getComment());
            builder.setTitle("Sửa Đánh giá bộ flashcard");
        } else {
            builder.setTitle("Đánh giá bộ flashcard");
        }

        builder.setPositiveButton("Lưu đánh giá", (dialog, which) -> {
            float rating = ratingBar.getRating();
            String comment = edtComment.getText().toString().trim();

            if (rating == 0) {
                Toast.makeText(this, "Vui lòng chọn số sao đánh giá.", Toast.LENGTH_SHORT).show();
                // Lưu ý: Do sử dụng AlertDialog tiêu chuẩn, nó sẽ đóng ngay cả khi toast hiện.
                return;
            }

            long result;
            String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

            if (isEditing) {
                // 3. LOGIC UPDATE: Sửa thông tin Feedback cũ
                existingFeedback.setRating((int) rating);
                existingFeedback.setComment(comment);
                existingFeedback.setCreatedAt(currentTime); // Cập nhật thời gian sửa

                result = controller.updateFeedback(existingFeedback);

                if (result > 0) {
                    Toast.makeText(this, "Đã cập nhật đánh giá!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Lỗi khi cập nhật đánh giá.", Toast.LENGTH_SHORT).show();
                }
            } else {
                // 4. LOGIC INSERT: Thêm Feedback mới
                Feedback newFeedback = new Feedback(
                        0,
                        currentUserId,
                        currentDeck.getId(),
                        (int) rating,
                        comment,
                        currentTime
                );

                result = controller.insertFeedback(newFeedback);

                if (result > 0) {
                    Toast.makeText(this, "Cảm ơn bạn đã gửi đánh giá!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Lỗi khi lưu đánh giá.", Toast.LENGTH_SHORT).show();
                }
            }

            loadDeckStats(); // Cập nhật thống kê Rating sau khi lưu/sửa
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    /**
     * Dialog Thêm/Sửa Flashcard (UC06, UC07)
     * ĐÃ CẬP NHẬT: Sử dụng các nút tùy chỉnh (btnSave, btnCancel) trong XML.
     */
    private void showAddEditDialog(Flashcard cardToEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        // GIẢ ĐỊNH TÊN LAYOUT LÀ: R.layout.dialog_add_edit_flashcard
        View view = getLayoutInflater().inflate(R.layout.dialog_add_edit_card, null);
        builder.setView(view);

        EditText edtFront = view.findViewById(R.id.edtDialogFront);
        EditText edtBack = view.findViewById(R.id.edtDialogBack);
        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);

        // ⭐ ÁNH XẠ CÁC NÚT TÙY CHỈNH ⭐
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        final AlertDialog dialog = builder.create();

        boolean isEdit = (cardToEdit != null);
        tvTitle.setText(isEdit ? "Sửa Flashcard" : "Thêm Flashcard Mới");
        btnSave.setText(isEdit ? "LƯU" : "THÊM");

        if (isEdit) {
            edtFront.setText(cardToEdit.getFrontText());
            edtBack.setText(cardToEdit.getBackText());
        }

        // Xử lý sự kiện THÊM/LƯU
        btnSave.setOnClickListener(v -> {
            String front = edtFront.getText().toString().trim();
            String back = edtBack.getText().toString().trim();

            if (front.isEmpty() || back.isEmpty()) {
                Toast.makeText(this, "Không được để trống mặt trước/sau.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isEdit) {
                // UC07: Cập nhật
                cardToEdit.setFrontText(front);
                cardToEdit.setBackText(back);
                controller.updateFlashcard(cardToEdit);
                Toast.makeText(this, "Đã cập nhật thẻ.", Toast.LENGTH_SHORT).show();
            } else {
                // UC06: Thêm mới
                Flashcard newCard = new Flashcard(0, currentDeck.getId(), front, back);
                controller.addFlashcard(newCard);
                Toast.makeText(this, "Đã thêm thẻ mới.", Toast.LENGTH_SHORT).show();
            }
            onDataChanged(); // Làm mới danh sách và thống kê
            dialog.dismiss(); // Đóng dialog sau khi lưu thành công
        });

        // Xử lý sự kiện HỦY
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    // --- Implement FlashcardManagerAdapter.OnActionClickListener methods (UC07) ---

    @Override
    public void onEditClick(Flashcard card) {
        showAddEditDialog(card);
    }

    @Override
    public void onDeleteClick(Flashcard card) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa thẻ '" + card.getFrontText() + "' không?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    int result = controller.deleteFlashcard(card.getId());
                    if (result > 0) {
                        Toast.makeText(DeckDetailActivity.this, "Đã xóa thẻ.", Toast.LENGTH_SHORT).show();
                        onDataChanged();
                    } else {
                        Toast.makeText(DeckDetailActivity.this, "Lỗi xóa thẻ.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
    private void checkOwnershipAndSetUI() {
        if (currentDeck == null) return;

        // So sánh ID người dùng hiện tại với ID người tạo Deck
        boolean isOwner = (currentDeck.getUserId() == currentUserId);

        // Ẩn/Hiện nút "Thêm flashcard" chính
        int addCardVisibility = isOwner ? View.VISIBLE : View.GONE;
        btnAddCard.setVisibility(addCardVisibility);

        // Ẩn/Hiện nút "Thêm flashcard" khi danh sách trống
        if (btnAddCardEmpty != null) {
            btnAddCardEmpty.setVisibility(addCardVisibility);
        }
    }
}