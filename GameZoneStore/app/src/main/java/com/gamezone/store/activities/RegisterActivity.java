package com.gamezone.store.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.gamezone.store.R;
import com.gamezone.store.models.User;
import com.gamezone.store.services.FirebaseService;
import com.gamezone.store.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Pantalla de registro de nuevo usuario.
 * Crea la cuenta en Firebase Auth y guarda datos en Firestore.
 */
public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout   tilFullName, tilEmail, tilPhone, tilPassword, tilConfirmPassword;
    private TextInputEditText etFullName, etEmail, etPhone, etPassword, etConfirmPassword;
    private Button            btnRegister;
    private ProgressBar       progressBar;
    private TextView          tvLogin;

    private FirebaseService firebaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        firebaseService = FirebaseService.getInstance();
        initViews();
        setupClickListeners();
    }

    private void initViews() {
        tilFullName        = findViewById(R.id.tilFullName);
        tilEmail           = findViewById(R.id.tilEmail);
        tilPhone           = findViewById(R.id.tilPhone);
        tilPassword        = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        etFullName         = findViewById(R.id.etFullName);
        etEmail            = findViewById(R.id.etEmail);
        etPhone            = findViewById(R.id.etPhone);
        etPassword         = findViewById(R.id.etPassword);
        etConfirmPassword  = findViewById(R.id.etConfirmPassword);
        btnRegister        = findViewById(R.id.btnRegister);
        progressBar        = findViewById(R.id.progressBar);
        tvLogin            = findViewById(R.id.tvLogin);
    }

    private void setupClickListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnRegister.setOnClickListener(v -> attemptRegister());
        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void attemptRegister() {
        // Limpiar errores
        tilFullName.setError(null);
        tilEmail.setError(null);
        tilPhone.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);

        String fullName  = getText(etFullName);
        String email     = getText(etEmail);
        String phone     = getText(etPhone);
        String password  = getText(etPassword);
        String confirm   = getText(etConfirmPassword);

        // Validaciones
        if (fullName.isEmpty()) {
            tilFullName.setError(getString(R.string.error_empty_field));
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.error_invalid_email));
            return;
        }
        if (!ValidationUtils.isValidPhone(phone)) {
            tilPhone.setError(getString(R.string.error_invalid_phone));
            return;
        }
        if (password.length() < 6) {
            tilPassword.setError(getString(R.string.error_short_password));
            return;
        }
        if (!password.equals(confirm)) {
            tilConfirmPassword.setError(getString(R.string.error_passwords_dont_match));
            return;
        }

        setLoading(true);

        User newUser = new User(null, fullName, email, phone);

        firebaseService.register(email, password, newUser, new FirebaseService.VoidCallback() {
            @Override
            public void onSuccess() {
                setLoading(false);
                Toast.makeText(RegisterActivity.this,
                    "Cuenta creada. Revisa tu correo para verificar tu cuenta.",
                    Toast.LENGTH_LONG).show();
                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                String userMessage;
                if (message != null && message.contains("email address is already in use")) {
                    userMessage = "Este correo ya está registrado";
                } else {
                    userMessage = getString(R.string.error_generic);
                }
                Toast.makeText(RegisterActivity.this, userMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void setLoading(boolean loading) {
        btnRegister.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setAlpha(loading ? 0.6f : 1f);
    }
}
