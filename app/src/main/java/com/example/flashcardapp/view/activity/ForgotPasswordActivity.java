package com.example.flashcardapp.view.activity;



import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.flashcardapp.controller.AuthController;
import com.example.flashcardapp.databinding.ActivityForgotPasswordBinding;
import com.example.flashcardapp.util.SharedPrefManager;

public class ForgotPasswordActivity extends AppCompatActivity {

    private ActivityForgotPasswordBinding binding;
    private AuthController authController;
    private SharedPrefManager pref;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authController = new AuthController(this);
        pref = new SharedPrefManager(this);

        binding.btnReset.setOnClickListener(v -> doReset());
        binding.tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void doReset() {
        String email = binding.edtEmail.getText().toString().trim();
        String newPw = binding.edtNewPassword.getText().toString().trim();
        String confirm = binding.edtConfirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) { binding.edtEmail.setError("Nhập email"); return; }
        if (TextUtils.isEmpty(newPw)) { binding.edtNewPassword.setError("Nhập mật khẩu mới"); return; }
        if (newPw.length() < 4) { binding.edtNewPassword.setError("Ít nhất 4 ký tự"); return; }
        if (!newPw.equals(confirm)) { binding.edtConfirmPassword.setError("Mật khẩu không khớp"); return; }

        boolean ok = authController.updatePassword(email, newPw);
        if (!ok) {
            Toast.makeText(this, "Email không tồn tại", Toast.LENGTH_SHORT).show();
            return;
        }

        // nếu trước đó có nhớ đăng nhập thì xóa, tránh đăng nhập với mật khẩu cũ
        pref.clear();

        Toast.makeText(this, "Đổi mật khẩu thành công! Vui lòng đăng nhập lại.", Toast.LENGTH_LONG).show();
        finish(); // quay về LoginActivity
    }
}
