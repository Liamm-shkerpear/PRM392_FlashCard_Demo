package com.example.flashcardapp.view.activity.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageButton; // Thêm import nếu bạn dùng ImageButton cho nút xóa
import android.widget.TextView;
import android.widget.Toast;

import com.example.flashcardapp.R;
import com.example.flashcardapp.controller.DeckController; // Import Controller
import com.example.flashcardapp.model.Deck;
import com.example.flashcardapp.model.DeckStats; // Import DeckStats
import com.example.flashcardapp.util.SharedPrefManager;
import com.example.flashcardapp.view.activity.DeckDetailActivity;
import com.example.flashcardapp.view.activity.StudyActivity;

import java.util.List;

public class DeckAdapter extends BaseAdapter {
    private Context context;
    private List<Deck> list;
    private DeckController deckController; // Khai báo Controller
    private int currentUserId;
    private OnDeckActionListener deckActionListener;
    public interface OnDeckActionListener {
        void onDeckActionCompleted(); // Gọi khi cần tải lại danh sách
    }
    public DeckAdapter(Context context, List<Deck> list) {
        this.context = context;
        this.list = list;
        this.deckController = new DeckController(context); // Khởi tạo Controller
        SharedPrefManager pref = new SharedPrefManager(context);

        // BƯỚC 2: Lấy userId
        this.currentUserId = pref.getUserId();
    }
    public DeckAdapter(Context context, List<Deck> list, OnDeckActionListener listener) {
        this(context, list); // Gọi constructor cũ
        this.deckActionListener = listener;
    }

    public void setList(List<Deck> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() { return list.size(); }

    @Override
    public Object getItem(int i) { return list.get(i); }

    @Override
    public long getItemId(int i) { return list.get(i).getId(); }

    @Override
    public View getView(int i, View convertView, ViewGroup parent) {

        if (convertView == null)
            convertView = LayoutInflater.from(context).inflate(R.layout.item_deck, parent, false);

        Deck deck = list.get(i);

        // Lấy dữ liệu thống kê THỰC TẾ
        DeckStats stats = deckController.getDeckStats(deck.getId());

        // Ánh xạ các thành phần hiển thị
        TextView txtTitle = convertView.findViewById(R.id.txtDeckTitle);
        TextView txtDescription = convertView.findViewById(R.id.txtDeckDescription);

        // Ánh xạ các TextView thống kê
        TextView txtCardCount = convertView.findViewById(R.id.txtCardCount);
        TextView txtStarCount = convertView.findViewById(R.id.txtStarCount);
        TextView txtProgress = convertView.findViewById(R.id.txtProgress);
        TextView txtUsername = convertView.findViewById(R.id.txtUsername);
        if (txtUsername != null && deck.getUser() != null) {
            txtUsername.setText(deck.getUser().getName());
        }
        // Ánh xạ các nút tương tác (SỬ DỤNG ID CHÍNH XÁC: btnDetail, btnStudyNow)

        ImageButton btnStudyNow = convertView.findViewById(R.id.btnStudyNow);
        ImageButton btnDeleteDeck = convertView.findViewById(R.id.btnDeleteDeck); // Nút xóa

        // Hiển thị dữ liệu cơ bản
        txtTitle.setText(deck.getTitle());
        txtDescription.setText(deck.getDescription());

        convertView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DeckDetailActivity.class);
            intent.putExtra(DeckDetailActivity.EXTRA_DECK, deck);
            context.startActivity(intent);
        });
        // --- HIỂN THỊ DỮ LIỆU THỐNG KÊ THỰC TẾ ---
        if (txtCardCount != null) {
            txtCardCount.setText(String.format("%d thẻ", stats.getCardCount()));
        }

        if (txtStarCount != null) {
            txtStarCount.setText(String.format("⭐ %.1f", stats.getAverageRating()));
        }

        if (txtProgress != null) {
            txtProgress.setText(String.format("%d%%", stats.getProgressPercentage()));
            // Tùy chỉnh màu sắc dựa trên tiến độ học tập nếu cần
        }

        // --- XỬ LÝ SỰ KIỆN CLICK (Đã sửa lỗi ID) ---



        // 2. Nút "Học ngay"
        if (btnStudyNow != null) {
            btnStudyNow.setOnClickListener(v -> {
                Intent intent = new Intent(context, StudyActivity.class);
                intent.putExtra(StudyActivity.EXTRA_DECK_ID, deck.getId());
                context.startActivity(intent);
            });
        }


        if (btnDeleteDeck != null) {

            int creatorId = deck.getUserId();

            if (creatorId == currentUserId) {

                btnDeleteDeck.setVisibility(View.VISIBLE);

                // ⭐ THAY THẾ LOGIC XÓA VÀ XÁC NHẬN ⭐
                btnDeleteDeck.setOnClickListener(v -> {
                    new androidx.appcompat.app.AlertDialog.Builder(context)
                            .setTitle("Xác nhận xóa bộ thẻ")
                            .setMessage("Bạn có chắc chắn muốn xóa bộ thẻ '" + deck.getTitle() + "' không? Hành động này không thể hoàn tác.")
                            .setPositiveButton("XÓA", (dialog, which) -> {
                                int result = deckController.deleteDeck(deck.getId());
                                if (result > 0) {
                                    Toast.makeText(context, "Đã xóa bộ thẻ '" + deck.getTitle() + "'.", Toast.LENGTH_SHORT).show();

                                    // ⭐ THÔNG BÁO CHO FRAGMENT TẢI LẠI DANH SÁCH ⭐
                                    if (deckActionListener != null) {
                                        deckActionListener.onDeckActionCompleted();
                                    }
                                } else {
                                    Toast.makeText(context, "Lỗi khi xóa bộ thẻ.", Toast.LENGTH_SHORT).show();
                                }
                            })
                            .setNegativeButton("HỦY", null)
                            .show();
                });

            } else {
                btnDeleteDeck.setVisibility(View.GONE);
                btnDeleteDeck.setOnClickListener(null);
            }
        }
        return convertView;
    }
}