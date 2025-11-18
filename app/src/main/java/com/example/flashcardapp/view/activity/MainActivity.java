package com.example.flashcardapp.view.activity;


import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
// Bỏ import BottomNavigationView
import com.example.flashcardapp.R;

// Import Fragment Home/DeckList
import com.example.flashcardapp.view.fragment.DeckListFragment;
// Bỏ import các Fragment khác ở đây vì chúng sẽ được mở qua Menu

public class MainActivity extends AppCompatActivity {

    // Khai báo Fragment mặc định
    private final Fragment deckListFragment = new DeckListFragment();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. GÁN LAYOUT CHO ACTIVITY
        setContentView(R.layout.activity_main); // activity_main.xml giờ chỉ cần FrameLayout

        // 2. TẢI FRAGMENT MẶC ĐỊNH (DeckListFragment)
        if (savedInstanceState == null) {
            replaceFragment(deckListFragment);
        }

        // BỎ KHỎI ĐÂY: bottomNavigationView = findViewById(R.id.bottom_navigation);
        // BỎ KHỎI ĐÂY: bottomNavigationView.setOnItemSelectedListener(...)
    }

    /**
     * Hàm hỗ trợ thay thế Fragment trong FrameLayout (fragment_container)
     * Hàm này vẫn hữu ích để chuyển sang DeckListFragment.
     */
    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragment_container, fragment);
        fragmentTransaction.commit();
    }
}

