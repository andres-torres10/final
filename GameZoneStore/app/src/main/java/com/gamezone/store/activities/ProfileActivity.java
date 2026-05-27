package com.gamezone.store.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.gamezone.store.R;
import com.gamezone.store.models.User;
import com.gamezone.store.services.FirebaseService;
import com.gamezone.store.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Pantalla de edición de perfil de usuario.
 */
public class ProfileActivity extends AppCompatActivity {

    private TextInputLayout tilFullName, tilEmail, tilPhone;
    private TextInputEditText etFullName, etEmail, etPhone;
    private Button btnSave;
    private ProgressBar progressBar;

    private FirebaseService firebaseService;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        firebaseService = FirebaseService.getInstance();
        initViews();
        setupClickListeners();
        loadUserData();
    }

    private void initViews() {
        tilFullName = findViewById(R.id.tilFullName);
        tilEmail    = findViewById(R.id.tilEmail);
        tilPhone    = findViewById(R.id.tilPhone);
        etFullName  = findViewById(R.id.etFullName);
        etEmail     = findViewById(R.id.etEmail);
        etPhone     = findViewById(R.id.etPhone);
        btnSave     = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupClickListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveProfile());
        findViewById(R.id.btnChangePhoto).setOnClickListener(v ->
            Toast.makeText(this, "Cambiar foto próximamente", Toast.LENGTH_SHORT).show());
    }

    private void loadUserData() {
        firebaseService.getCurrentUserData(new FirebaseService.Callback<User>() {
            @Override
            public void onSuccess(User user) {
                currentUser = user;
                etFullName.setText(user.getFullName());
                etEmail.setText(user.getEmail());
                etPhone.setText(user.getPhone());
            }

            @Override
            public void onError(String message) {
                Toast.makeText(ProfileActivity.this, message, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void saveProfile() {
        tilFullName.setError(null);
        tilPhone.setError(null);

        String fullName = getText(etFullName);
        String phone = getText(etPhone);

        if (fullName.isEmpty()) {
            tilFullName.setError(getString(R.string.error_empty_field));
            return;
        }

        if (!ValidationUtils.isValidPhone(phone)) {
            tilPhone.setError(getString(R.string.error_invalid_phone));
            return;
        }

        setLoading(true);

        currentUser.setFullName(fullName);
        currentUser.setPhone(phone);

        firebaseService.updateUserProfile(currentUser, new FirebaseService.VoidCallback() {
            @Override
            public void onSuccess() {
                setLoading(false);
                Toast.makeText(ProfileActivity.this,
                    "Perfil actualizado", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(ProfileActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void setLoading(boolean loading) {
        btnSave.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}
