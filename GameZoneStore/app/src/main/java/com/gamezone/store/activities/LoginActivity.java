package com.gamezone.store.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.gamezone.store.R;
import com.gamezone.store.services.FirebaseService;
import com.gamezone.store.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Pantalla de inicio de sesion.
 * Autentica al usuario con Firebase Authentication.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout  tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private Button            btnLogin;
    private ProgressBar       progressBar;
    private TextView          tvForgotPassword, tvRegister;

    private FirebaseService firebaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        firebaseService = FirebaseService.getInstance();

        initViews();
        setupClickListeners();
        styleRegisterLink();
    }

    private void initViews() {
        tilEmail        = findViewById(R.id.tilEmail);
        tilPassword     = findViewById(R.id.tilPassword);
        etEmail         = findViewById(R.id.etEmail);
        etPassword      = findViewById(R.id.etPassword);
        btnLogin        = findViewById(R.id.btnLogin);
        progressBar     = findViewById(R.id.progressBar);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegister      = findViewById(R.id.tvRegister);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());

        tvForgotPassword.setOnClickListener(v ->
            startActivity(new Intent(this, ForgotPasswordActivity.class)));

        tvRegister.setOnClickListener(v ->
            startActivity(new Intent(this, RegisterActivity.class)));
    }

    /** Colorea la parte "Regístrate" del link de registro */
    private void styleRegisterLink() {
        String text = getString(R.string.no_account);
        SpannableString spannable = new SpannableString(text);
        int start = text.indexOf("Regístrate");
        if (start >= 0) {
            spannable.setSpan(
                new ForegroundColorSpan(ContextCompat.getColor(this, R.color.neon_purple)),
                start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        tvRegister.setText(spannable);
    }

    private void attemptLogin() {
        // Limpiar errores previos
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email    = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        // Validaciones
        if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.error_invalid_email));
            return;
        }
        if (password.length() < 6) {
            tilPassword.setError(getString(R.string.error_short_password));
            return;
        }

        setLoading(true);

        firebaseService.login(email, password, new FirebaseService.VoidCallback() {
            @Override
            public void onSuccess() {
                setLoading(false);
                // Verificar rol y redirigir
                firebaseService.getCurrentUserData(new FirebaseService.Callback<com.gamezone.store.models.User>() {
                    @Override
                    public void onSuccess(com.gamezone.store.models.User user) {
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onError(String message) {
                        // Ir al main de todas formas
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                });
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                showError(message);
            }
        });
    }

    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setAlpha(loading ? 0.6f : 1f);
    }

    private void showError(String message) {
        String userMessage;
        if (message != null && message.contains("password")) {
            userMessage = "Contraseña incorrecta";
        } else if (message != null && message.contains("no user")) {
            userMessage = "No existe una cuenta con este correo";
        } else {
            userMessage = getString(R.string.error_generic);
        }
        Toast.makeText(this, userMessage, Toast.LENGTH_LONG).show();
    }
}
