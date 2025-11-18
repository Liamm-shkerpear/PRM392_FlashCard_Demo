package com.example.flashcardapp.view.fragment;


import static androidx.core.content.ContentProviderCompat.requireContext;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import android.widget.Button;
import android.widget.ImageButton;
import android.content.Intent;
import com.example.flashcardapp.controller.AuthController;
import com.example.flashcardapp.util.SharedPrefManager;
import com.example.flashcardapp.view.activity.LoginActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.flashcardapp.R;
import com.example.flashcardapp.controller.DeckController;
import com.example.flashcardapp.model.Deck;
import com.example.flashcardapp.view.activity.CreateDeckActivity;
import com.example.flashcardapp.view.activity.DeckDetailActivity;
import com.example.flashcardapp.view.activity.adapter.DeckAdapter;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class DeckListFragment extends Fragment implements DeckAdapter.OnDeckActionListener {

    private DeckController controller;
    private ListView lvDecks;
    private DeckAdapter adapter;
    private FloatingActionButton btnCreateNewDeck;
    private EditText edtSearchDeck;
    private ImageButton btnMenu;
    private SharedPrefManager pref;
    private int currentUserId;
    private TabLayout tabLayout;

    // ✅ Lưu view gốc để tránh recreate layout mỗi lần quay lại
    private View rootView;
    @Override
    public void onDeckActionCompleted() {
        // ⭐ Đây là nơi bạn cần đảm bảo gọi loadDeckList() ⭐
        loadDeckList();
    }
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        pref = new SharedPrefManager(requireContext());
        currentUserId = pref.getUserId();

        if (currentUserId == -1) {
            // chưa login → quay về LoginActivity
            startActivity(new Intent(requireActivity(), LoginActivity.class));
            requireActivity().finish();
            return rootView;
        }
        if (rootView != null) return rootView; // ✅ tránh inflate lại
        rootView = inflater.inflate(R.layout.fragment_deck_list, container, false);

        Log.d("DeckListFragment", "Loaded currentUserId=" + currentUserId);
        controller = new DeckController(requireContext());
        lvDecks = rootView.findViewById(R.id.lv_deck_list);
        btnCreateNewDeck = rootView.findViewById(R.id.btn_create_new);
        btnMenu = rootView.findViewById(R.id.btn_app_menu);
        edtSearchDeck = rootView.findViewById(R.id.edt_search_deck);

        // Menu 3 gạch
        if (btnMenu != null) {
            btnMenu.setOnClickListener(v -> showAppMenuBottomSheet());
        }

        // Tìm kiếm
        edtSearchDeck.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchDecks(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Tạo deck mới
        btnCreateNewDeck.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), CreateDeckActivity.class);
            startActivity(intent);
        });

        // Chọn deck → mở chi tiết
        lvDecks.setOnItemClickListener((parent, view1, position, id) -> {
            Deck selectedDeck = (Deck) adapter.getItem(position);
            Intent intent = new Intent(requireActivity(), DeckDetailActivity.class);
            intent.putExtra(DeckDetailActivity.EXTRA_DECK, selectedDeck);
            startActivity(intent);
        });
        tabLayout = rootView.findViewById(R.id.tab_layout);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                // Chuyển tab, cần tải lại danh sách
                int position = tab.getPosition();
                loadDeckListByTab(position);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });


        // Thay đổi loadDeckList() thành loadDeckListByTab(0) để mặc định tải "Bộ thẻ"
        loadDeckListByTab(0);
        loadDeckList();
        return rootView;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Reload nếu quay lại từ CreateDeckActivity
        loadDeckList();
    }

    private void searchDecks(String keyword) {
        List<Deck> decks;
        if (keyword.isEmpty()) {
            decks = controller.getAllDecks();
        } else {
            decks = controller.searchDecks(keyword);
        }

        if (adapter == null) {
            adapter = new DeckAdapter(requireContext(), decks, this);
            lvDecks.setAdapter(adapter);
        } else {
            adapter.setList(decks);
        }
    }
    private void loadDeckListByTab(int position) {
        List<Deck> decks;

        if (position == 1) { // Tab "Của tôi"

            decks = controller.getDecksForUser(currentUserId);
            Log.d("DeckListFragment", "Loaded " + decks.size() + " decks for user ID: " + currentUserId);
        } else { // Tab "Bộ thẻ" (Tất cả)
            decks = controller.getAllDecks();
            Log.d("DeckListFragment", "Loaded " + decks.size() + " all decks.");
        }

        if (adapter == null) {
            adapter = new DeckAdapter(requireContext(), decks, this);
            lvDecks.setAdapter(adapter);
        } else {
            adapter.setList(decks);
        }

        if (decks.isEmpty()) {
            String message = (position == 1) ? "Bạn chưa tạo bộ thẻ nào." : "Hiện chưa có bộ thẻ nào trong thư viện.";
            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
        }
    }
    private void loadDeckList() {
        List<Deck> decks = controller.getAllDecks();

        if (adapter == null) {
            adapter = new DeckAdapter(requireContext(), decks, this);
            lvDecks.setAdapter(adapter);
        } else {
            adapter.setList(decks);
        }

        if (decks.isEmpty()) {
            Toast.makeText(requireContext(), "Chưa có bộ thẻ nào. Hãy tạo bộ thẻ mới!", Toast.LENGTH_LONG).show();
        }
    }

    // ✅ FIX QUAN TRỌNG: Giữ nguyên fragment khi mở StatisticsFragment
    private void showAppMenuBottomSheet() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext());
        @SuppressLint("ResourceType")
        View bottomSheetView = LayoutInflater.from(requireContext())
                .inflate(R.menu.bottom_sheet_menu, null);
        bottomSheetDialog.setContentView(bottomSheetView);

        View btnStats = bottomSheetView.findViewById(R.id.btn_stats);
        View btnLogout = bottomSheetView.findViewById(R.id.btn_logout);
        View btnClose = bottomSheetView.findViewById(R.id.btn_close);

        if (btnStats != null) {
            btnStats.setOnClickListener(v -> {
                bottomSheetDialog.dismiss();

                // ✅ DÙNG add() và hide() THAY CHO replace()
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .add(R.id.fragment_container, new StatisticsFragment())
                        .hide(this)
                        .addToBackStack("DeckList")
                        .commit();
            });
        }

        //LOGOUT
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                bottomSheetDialog.dismiss();

                // Thực hiện đăng xuất
                SharedPrefManager pref = new SharedPrefManager(requireContext());
                AuthController auth = new AuthController(requireContext());

                String email = pref.getEmail();
                if (!email.isEmpty()) {
                    auth.logout(email);  // cập nhật loggedIn = 0 trong DB
                }

                pref.clear(); // xóa dữ liệu lưu trong SharedPreferences

                Toast.makeText(requireContext(), "Đăng xuất thành công!", Toast.LENGTH_SHORT).show();

                // Quay lại LoginActivity
                Intent intent = new Intent(requireActivity(), LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                requireActivity().finish(); // đóng MainActivity
            });
        }


        if (btnClose != null) {
            btnClose.setOnClickListener(v -> bottomSheetDialog.dismiss());
        }

        bottomSheetDialog.show();
    }
}
