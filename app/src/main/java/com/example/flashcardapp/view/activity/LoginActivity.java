package com.example.flashcardapp.view.activity;


import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.flashcardapp.controller.AuthController;
import com.example.flashcardapp.databinding.ActivityLoginBinding;
import com.example.flashcardapp.model.User;
import com.example.flashcardapp.util.SharedPrefManager;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthController authController;
    private SharedPrefManager pref;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authController = new AuthController(this);
        pref = new SharedPrefManager(this);


        // Nếu đã bật remember trước đó → tự tick + điền lại
        if (pref.isRemembered()) {
            binding.cbRememberMe.setChecked(true);
            binding.edtEmail.setText(pref.getEmail());
            binding.edtPassword.setText(pref.getPassword());
        }

        binding.btnLogin.setOnClickListener(v -> doLogin());
        binding.tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );
        binding.ivTogglePwd.setOnClickListener(v -> togglePassword());
        binding.tvForgotPwd.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class))
        );
    }

    private void doLogin() {
        String email = binding.edtEmail.getText().toString().trim();
        String password = binding.edtPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) { binding.edtEmail.setError("Nhập email"); return; }
        if (TextUtils.isEmpty(password)) { binding.edtPassword.setError("Nhập mật khẩu"); return; }

        User u = authController.login(email, password);
        // Sau khi login thành công:
        if (u != null) {
            pref.saveUserId(u.getId()); // luôn lưu userId

            if (binding.cbRememberMe.isChecked()) {
                pref.saveLogin(email, password);   // lưu email, password, remember=true
            } else {
                pref.setRemembered(false);         // không nhớ password
                pref.saveLogin("", "");             // hoặc chỉ xóa email/password
                // KHÔNG xóa userId
            }

            Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Email hoặc mật khẩu không đúng", Toast.LENGTH_SHORT).show();
        }
    }

    private void togglePassword() {
        View v = binding.edtPassword;
        int inputType = binding.edtPassword.getInputType();
        // 129 = TYPE_CLASS_TEXT | TYPE_TEXT_VARIATION_PASSWORD
        // 145 = TYPE_CLASS_TEXT | TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        binding.edtPassword.setInputType(inputType == 129 ? 145 : 129);
        binding.edtPassword.setSelection(binding.edtPassword.getText().length());
    }
}
