package com.example.flashcardapp.view.fragment;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton; // Import mới
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;

import com.example.flashcardapp.R;
import com.example.flashcardapp.controller.DeckController;
import com.example.flashcardapp.model.Deck;
import com.example.flashcardapp.util.SharedPrefManager;

public class CreateDeckDialogFragment extends DialogFragment {

    public interface DeckCreationListener {
        void onDeckCreated();
    }

    private DeckController deckController;
    private EditText edtTitle;
    private EditText edtDescription;
    private Button btnCreate;
    // Thêm ImageButton
    private ImageButton btnClose;

    private SharedPrefManager pref;
    private int currentUserId;

    public static CreateDeckDialogFragment newInstance() {
        return new CreateDeckDialogFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NO_TITLE, 0);
        setCancelable(true);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Sử dụng layout đã chỉnh sửa
        View view = inflater.inflate(R.layout.activity_create_deck, container, false);
        pref = new SharedPrefManager(requireContext());
        currentUserId = pref.getUserId();
        deckController = new DeckController(requireContext());

        // Ánh xạ UI
        edtTitle = view.findViewById(R.id.edt_deck_title);
        edtDescription = view.findViewById(R.id.edt_deck_description);
        btnCreate = view.findViewById(R.id.btn_create_deck);
        // ⭐ Ánh xạ nút đóng
        btnClose = view.findViewById(R.id.btnClose);

        btnCreate.setOnClickListener(v -> createNewDeck());
        // ⭐ Xử lý sự kiện đóng
        btnClose.setOnClickListener(v -> {
            dismiss(); // GỌI LỆNH ĐÓNG CHÍNH XÁC
        });

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        // ⭐ Thiết lập kích thước dialog chiếm hết màn hình
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setLayout(width, height);

            // Đảm bảo Dialog có background màu trắng
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.white);
        }
    }

    private void createNewDeck() {
        String title = edtTitle.getText().toString().trim();
        String description = edtDescription.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(requireContext(), "Tên bộ thẻ không được để trống", Toast.LENGTH_SHORT).show();
            return;
        }

        Deck newDeck = new Deck();
        newDeck.setUserId(currentUserId);
        newDeck.setTitle(title);
        newDeck.setDescription(description);

        long result = deckController.createDeck(newDeck);

        if (result > 0) {
            Toast.makeText(requireContext(), "Tạo bộ thẻ thành công!", Toast.LENGTH_SHORT).show();

            // Lấy Target Fragment và gọi Callback
            Fragment targetFragment = getTargetFragment();
            if (targetFragment instanceof DeckCreationListener) {
                ((DeckCreationListener) targetFragment).onDeckCreated();
            }

            dismiss(); // Đóng dialog
        } else {
            Toast.makeText(requireContext(), "Lỗi khi tạo bộ thẻ.", Toast.LENGTH_SHORT).show();
        }
    }
}