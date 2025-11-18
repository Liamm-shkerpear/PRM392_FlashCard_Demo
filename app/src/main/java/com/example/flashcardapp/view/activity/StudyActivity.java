package com.example.flashcardapp.view.activity;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.flashcardapp.R;
import com.example.flashcardapp.controller.DeckController;
import com.example.flashcardapp.controller.StudyController;
import com.example.flashcardapp.model.Flashcard;
import java.util.List;

public class StudyActivity extends AppCompatActivity {

    public static final String EXTRA_DECK_ID = "deck_id";

    private StudyController studyController;
    private DeckController deckController;
    private List<Flashcard> cardsToStudy;
    private int currentCardIndex = 0;
    private boolean isFront = true;

    // UI Components
    private TextView tvDeckTitle, tvProgressCount, tvCardText, tvCardHint, tvCardType, tvFavoriteLabel;
    private ProgressBar progressBar;
    private CardView cardFlashcard;
    private ImageButton btnLearned, btnNotLearned;
    private ImageButton btnBack, btnToggleFavorite;
    private LinearLayout layoutFeedback;

    private int deckId;

    // ⚡️ KHAI BÁO BIẾN ANIMATION
    private AnimatorSet setRightOut;
    private AnimatorSet setRightIn;
    private boolean isAnimating = false; // Ngăn chặn nhấp đúp khi đang lật

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study);

        // Khởi tạo Controllers
        studyController = new StudyController(this);
        deckController = new DeckController(this);
        deckId = getIntent().getIntExtra(EXTRA_DECK_ID, -1);

        // Ánh xạ View
        btnBack = findViewById(R.id.btn_study_back);
        tvDeckTitle = findViewById(R.id.tv_study_deck_title);
        tvProgressCount = findViewById(R.id.tv_study_progress_count);
        progressBar = findViewById(R.id.study_progress_bar);
        cardFlashcard = findViewById(R.id.card_flashcard);
        tvCardText = findViewById(R.id.tv_card_text);
        tvCardHint = findViewById(R.id.tv_card_hint);
        tvCardType = findViewById(R.id.tv_card_type);
        btnToggleFavorite = findViewById(R.id.btn_toggle_favorite_study);
        tvFavoriteLabel = findViewById(R.id.tv_favorite_label);
        btnLearned = findViewById(R.id.btn_learned);
        btnNotLearned = findViewById(R.id.btn_not_learned);
        layoutFeedback = findViewById(R.id.layout_feedback);

        // 🎯 KHỞI TẠO ANIMATION
        setRightOut = (AnimatorSet) AnimatorInflater.loadAnimator(this, R.animator.card_flip_right_out);
        setRightIn = (AnimatorSet) AnimatorInflater.loadAnimator(this, R.animator.card_flip_right_in);

        // Cài đặt Toolbar (Chức năng Back)
        btnBack.setOnClickListener(v -> finish());

        // 1. Tải Flashcards
        loadCards();

        // 2. Xử lý sự kiện lật thẻ
        float density = getResources().getDisplayMetrics().density;
        // Đặt camera distance cho cả hai AnimatorSet (Đảm bảo độ sâu cho hiệu ứng 3D)
        setRightOut.setTarget(cardFlashcard);
        setRightIn.setTarget(cardFlashcard);
        cardFlashcard.setCameraDistance(4000 * density);

        cardFlashcard.setOnClickListener(v -> flipCard());

        // 3. Xử lý Favorite (Sử dụng DeckController để toggle Favorite)
        btnToggleFavorite.setOnClickListener(v -> toggleFavorite());

        // 4. Xử lý feedback
        btnLearned.setOnClickListener(v -> moveNextCard(true));
        btnNotLearned.setOnClickListener(v -> moveNextCard(false));
    }

    private void loadCards() {
        if (deckId == -1) {
            Toast.makeText(this, "Không tìm thấy bộ thẻ.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Tải danh sách thẻ và gán trạng thái học tập/yêu thích cá nhân
        // GỌI HÀM LẤY DANH SÁCH THẺ
        cardsToStudy = studyController.getFlashcardsToStudy(deckId);

        // TODO: Giả định bạn có hàm lấy tên Deck
        // tvDeckTitle.setText(deckController.getDeckTitle(deckId));

        if (cardsToStudy == null || cardsToStudy.isEmpty()) {
            Toast.makeText(this, "Bộ thẻ này chưa có flashcard nào.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            progressBar.setMax(cardsToStudy.size());
            displayCurrentCard();
        }
    }

    private void updateFavoriteIcon(boolean isFavorite) {
        if (isFavorite) {
            btnToggleFavorite.setImageResource(R.drawable.ic_star_filled);
            tvFavoriteLabel.setText("Bỏ yêu thích");
        } else {
            btnToggleFavorite.setImageResource(R.drawable.ic_star_border);
            tvFavoriteLabel.setText("Thêm vào yêu thích");
        }
    }

    private void toggleFavorite() {
        if (cardsToStudy == null || cardsToStudy.isEmpty() || currentCardIndex >= cardsToStudy.size()) return;

        Flashcard currentCard = cardsToStudy.get(currentCardIndex);
        boolean newFavoriteStatus = !currentCard.isFavorite();

        // Lưu ý: DeckController hoặc FlashcardDao cần có phương thức toggleFavorite
        deckController.toggleFavorite(currentCard.getId(), newFavoriteStatus);

        // Cập nhật Model cục bộ
        currentCard.setFavorite(newFavoriteStatus);
        // Cập nhật UI
        updateFavoriteIcon(newFavoriteStatus);
        Toast.makeText(this, newFavoriteStatus ? "Đã thêm vào yêu thích" : "Đã gỡ khỏi yêu thích", Toast.LENGTH_SHORT).show();
    }

    private void displayCurrentCard() {
        if (currentCardIndex < cardsToStudy.size()) {
            Flashcard currentCard = cardsToStudy.get(currentCardIndex);

            // Đặt lại trạng thái ban đầu (mặt trước) và đảm bảo không có animation cũ
            isFront = true;
            cardFlashcard.clearAnimation();
            cardFlashcard.setRotationY(0f);

            tvCardText.setText(currentCard.getFrontText());
            tvCardHint.setText("Chạm để lật thẻ");
            tvCardType.setText("Mặt trước");
            layoutFeedback.setVisibility(View.GONE);

            // Cập nhật Favorite
            updateFavoriteIcon(currentCard.isFavorite());

            // Cập nhật tiến độ
            tvProgressCount.setText(String.format("%d/%d", currentCardIndex + 1, cardsToStudy.size()));
            progressBar.setProgress(currentCardIndex + 1); // Cập nhật progress bar theo thẻ hiện tại

            // Highlight nút dựa trên trạng thái đã học của thẻ
            // ⭐ LƯU Ý: isLearnedByUser() là giả định, đảm bảo nó có trong Flashcard model ⭐
            if (currentCard.isLearnedByUser()) {
                btnLearned.setAlpha(1.0f);
                btnNotLearned.setAlpha(0.5f);
            } else {
                btnLearned.setAlpha(0.5f);
                btnNotLearned.setAlpha(1.0f);
            }

        } else {
            // Hoàn thành bộ thẻ
            // Chúng ta không gọi finish() ở đây. Nó sẽ được gọi sau khi moveNextCard() chạy lần cuối.
            // Điều này đảm bảo rằng người dùng có thể xem thẻ cuối cùng sau khi lật.
        }
    }

    // 🔄 PHƯƠNG THỨC LẬT THẺ CÓ ANIMATION
    private void flipCard() {
        // NGĂN CHẶN LẬT KHI ĐÃ HẾT THẺ HOẶC ĐANG ANIMATING
        if (cardsToStudy == null || cardsToStudy.isEmpty() || currentCardIndex >= cardsToStudy.size() || isAnimating) return;

        Flashcard currentCard = cardsToStudy.get(currentCardIndex);
        isAnimating = true;

        // Xóa tất cả các Listener cũ
        setRightOut.removeAllListeners();
        setRightIn.removeAllListeners();


        // 1. Thêm Listener cho Animation OUT
        setRightOut.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                // Thay đổi nội dung ở giữa animation
                if (isFront) {
                    tvCardText.setText(currentCard.getBackText());
                    tvCardHint.setText("Chạm để quay lại mặt trước");
                    tvCardType.setText("Mặt sau");
                    layoutFeedback.setVisibility(View.VISIBLE); // HIỆN nút Learned/Not Learned
                } else {
                    tvCardText.setText(currentCard.getFrontText());
                    tvCardHint.setText("Chạm để lật thẻ");
                    tvCardType.setText("Mặt trước");
                    layoutFeedback.setVisibility(View.GONE); // ẨN nút Learned/Not Learned
                }

                // Chạy Animation Hiện ra (In)
                setRightIn.start();

                // Đảo ngược trạng thái cờ
                isFront = !isFront;
            }
        });

        // 2. Thêm Listener cho Animation IN (để reset flag)
        setRightIn.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                isAnimating = false; // Kết thúc animation, cho phép nhấp tiếp
            }
        });

        // 3. Bắt đầu Animation OUT
        setRightOut.start();
    }

    /**
     * Cập nhật trạng thái đã học và chuyển sang thẻ tiếp theo.
     * @param learned True nếu người dùng đánh dấu đã nhớ, False nếu chưa nhớ.
     */
    private void moveNextCard(boolean learned) {
        if (cardsToStudy == null || cardsToStudy.isEmpty() || currentCardIndex >= cardsToStudy.size()) {
            // Dù sao cũng đã hoàn thành, thoát
            Toast.makeText(this, "Chúc mừng! Bạn đã hoàn thành bộ thẻ.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        Flashcard currentCard = cardsToStudy.get(currentCardIndex);

        // 1. Cập nhật trạng thái học tập (UC08) qua StudyController
        studyController.markAsLearned(currentCard.getId(), learned);

        // Cập nhật trạng thái learned cục bộ trong Model
        // ⭐ LƯU Ý: Phải có hàm này trong Flashcard Model ⭐
        currentCard.setLearnedByUser(learned);

        // 2. Chuyển sang thẻ tiếp theo
        currentCardIndex++;

        // 3. Hiển thị thẻ tiếp theo hoặc kết thúc
        if (currentCardIndex < cardsToStudy.size()) {
            displayCurrentCard();
        } else {
            // Đây là nơi cuối cùng để gọi finish() sau khi feedback cho thẻ cuối cùng được xử lý
            Toast.makeText(this, "Chúc mừng! Bạn đã hoàn thành bộ thẻ.", Toast.LENGTH_LONG).show();
            finish();
        }
    }
}