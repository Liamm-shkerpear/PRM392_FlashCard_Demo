package com.example.flashcardapp.view.activity.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import com.example.flashcardapp.R;
import com.example.flashcardapp.controller.DeckController;
import com.example.flashcardapp.model.Flashcard;
import java.util.List;
import com.example.flashcardapp.controller.FavoriteController;

public class FlashcardManagerAdapter extends BaseAdapter {
    private Context context;
    private List<Flashcard> list;
    private DeckController controller;
    private FavoriteController favoriteController;
    private OnActionClickListener listener;
    private boolean isOwner;

    public interface OnActionClickListener {
        void onEditClick(Flashcard card);
        void onDeleteClick(Flashcard card);
        void onDataChanged(); // Cần gọi khi xóa thành công hoặc dữ liệu quan trọng thay đổi
    }

    public FlashcardManagerAdapter(Context context, List<Flashcard> list, DeckController controller, OnActionClickListener listener,boolean isOwner) {
        this.context = context;
        this.list = list;
        this.controller = controller;
        this.listener = listener;
        this.favoriteController = new FavoriteController(context);
        this.isOwner = isOwner;
    }

    public void setList(List<Flashcard> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }
    public void setIsOwner(boolean isOwner) {
        this.isOwner = isOwner;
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
            convertView = LayoutInflater.from(context).inflate(R.layout.item_manager_card, parent, false);

        Flashcard card = list.get(i);
        TextView txtFront = convertView.findViewById(R.id.txtManagerFront);
        TextView txtBack = convertView.findViewById(R.id.txtManagerBack);
        TextView txtIndex = convertView.findViewById(R.id.txtCardIndex);
        // Khai báo nút Favorite (MỚI)
        ImageButton btnFavorite = convertView.findViewById(R.id.btnFavoriteCard);
        ImageButton btnEdit = convertView.findViewById(R.id.btnEditCard);
        ImageButton btnDelete = convertView.findViewById(R.id.btnDeleteCard);
        int visibility = isOwner ? View.VISIBLE : View.GONE;
        txtFront.setText(card.getFrontText());
        txtBack.setText(card.getBackText());
        // HIỂN THỊ SỐ THỨ TỰ (Chính là vị trí i + 1)
        txtIndex.setText(String.valueOf(i + 1));
        // 1. Cập nhật trạng thái icon ban đầu cho Favorite
        updateFavoriteIcon(btnFavorite, card.isFavorite());
        boolean isCurrentFavorite = favoriteController.isFlashcardFavorite(card.getId());
        updateFavoriteIcon(btnFavorite, isCurrentFavorite);
        // 2. Xử lý click Yêu thích (MỚI)
        btnFavorite.setOnClickListener(v -> {
            // Lấy trạng thái hiện tại (private cho người dùng này)
            boolean isCurrentlyFavorite = favoriteController.isFlashcardFavorite(card.getId());
            boolean newFavoriteStatus = !isCurrentlyFavorite;

            // Gọi Controller mới (đã tích hợp userId)
            favoriteController.toggleFavorite(card.getId(), newFavoriteStatus);

            // Không cần kiểm tra rowsAffected vì logic toggleFavorite mới không trả về int.


            updateFavoriteIcon(btnFavorite, newFavoriteStatus);


            if (listener != null) {
                listener.onDataChanged();
            }

            Toast.makeText(context, newFavoriteStatus ? "Đã thêm vào yêu thích" : "Đã gỡ khỏi yêu thích", Toast.LENGTH_SHORT).show();

        });

        // UC07: Sửa thẻ
        btnEdit.setOnClickListener(v -> listener.onEditClick(card));

        // UC07: Xóa thẻ
        btnDelete.setOnClickListener(v -> {
            listener.onDeleteClick(card);
        });
        if (isOwner) {

            btnEdit.setVisibility(View.VISIBLE);
            btnDelete.setVisibility(View.VISIBLE);

            // Gán sự kiện cho Edit
            btnEdit.setOnClickListener(v -> listener.onEditClick(card));

            // Gán sự kiện cho Delete
            btnDelete.setOnClickListener(v -> {
                listener.onDeleteClick(card);
            });
        } else {

            btnEdit.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);


            btnEdit.setOnClickListener(null);
            btnDelete.setOnClickListener(null);
        }
        return convertView;
    }


    private void updateFavoriteIcon(ImageButton button, boolean isFavorite) {
        if (isFavorite) {
            // Icon đã được tô màu (Đã yêu thích)
            button.setImageResource(R.drawable.ic_star_filled);
        } else {
            // Icon rỗng (Chưa yêu thích)
            button.setImageResource(R.drawable.ic_star_border);
        }
    }
}
