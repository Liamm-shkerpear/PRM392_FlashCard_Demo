package com.example.flashcardapp.view.activity;


import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.flashcardapp.controller.AuthController;
import com.example.flashcardapp.databinding.ActivityRegisterBinding;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private AuthController authController;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authController = new AuthController(this);

        binding.btnRegister.setOnClickListener(v -> doRegister());
        binding.tvGoLogin.setOnClickListener(v -> finish()); // quay lại Login
        binding.ivTogglePwd.setOnClickListener(v -> togglePassword());
    }

    private void doRegister() {
        String name = binding.edtName.getText().toString().trim();
        String email = binding.edtEmail.getText().toString().trim();
        String password = binding.edtPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name)) { binding.edtName.setError("Nhập tên"); return; }
        if (TextUtils.isEmpty(email)) { binding.edtEmail.setError("Nhập email"); return; }
        if (TextUtils.isEmpty(password)) { binding.edtPassword.setError("Nhập mật khẩu"); return; }

        boolean ok = authController.register(name, email, password);
        if (ok) {
            Toast.makeText(this, "Đăng ký thành công! Vui lòng đăng nhập.", Toast.LENGTH_SHORT).show();
            finish(); // trở về Login
        } else {
            Toast.makeText(this, "Email đã tồn tại", Toast.LENGTH_SHORT).show();
        }
    }

    private void togglePassword() {
        int inputType = binding.edtPassword.getInputType();
        binding.edtPassword.setInputType(inputType == 129 ? 145 : 129);
        binding.edtPassword.setSelection(binding.edtPassword.getText().length());
    }
}
