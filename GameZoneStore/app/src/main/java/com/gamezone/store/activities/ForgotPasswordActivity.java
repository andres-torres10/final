package com.gamezone.store.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.gamezone.store.R;
import com.gamezone.store.services.FirebaseService;
import com.gamezone.store.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Pantalla de recuperacion de contrasena.
 * Envia un correo de restablecimiento via Firebase Auth.
 */
public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout   tilEmail;
    private TextInputEditText etEmail;
    private Button            btnSendEmail;
    private ProgressBar       progressBar;
    private LinearLayout      layoutSuccess;

    private FirebaseService firebaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        firebaseService = FirebaseService.getInstance();
        initViews();
        setupClickListeners();
    }

    private void initViews() {
        tilEmail     = findViewById(R.id.tilEmail);
        etEmail      = findViewById(R.id.etEmail);
        btnSendEmail = findViewById(R.id.btnSendEmail);
        progressBar  = findViewById(R.id.progressBar);
        layoutSuccess = findViewById(R.id.layoutSuccess);
    }

    private void setupClickListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnSendEmail.setOnClickListener(v -> sendResetEmail());
    }

    private void sendResetEmail() {
        tilEmail.setError(null);
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";

        if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.error_invalid_email));
            return;
        }

        setLoading(true);

        firebaseService.sendPasswordReset(email, new FirebaseService.VoidCallback() {
            @Override
            public void onSuccess() {
                setLoading(false);
                layoutSuccess.setVisibility(View.VISIBLE);
                btnSendEmail.setEnabled(false);
                btnSendEmail.setAlpha(0.5f);
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                String userMessage;
                if (message != null && message.contains("no user")) {
                    userMessage = "No existe una cuenta con este correo";
                } else {
                    userMessage = getString(R.string.error_generic);
                }
                Toast.makeText(ForgotPasswordActivity.this, userMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        btnSendEmail.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
