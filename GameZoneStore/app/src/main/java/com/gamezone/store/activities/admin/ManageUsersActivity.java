package com.gamezone.store.activities.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gamezone.store.R;
import com.gamezone.store.adapters.UserAdminAdapter;
import com.gamezone.store.models.User;
import com.gamezone.store.services.FirebaseService;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de gestión de usuarios (admin).
 */
public class ManageUsersActivity extends AppCompatActivity {

    private RecyclerView rvUsers;
    private ProgressBar progressBar;
    private UserAdminAdapter adapter;
    private FirebaseService firebaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        firebaseService = FirebaseService.getInstance();
        initViews();
        setupRecyclerView();
        setupClickListeners();
        loadUsers();
    }

    private void initViews() {
        rvUsers     = findViewById(R.id.rvUsers);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupRecyclerView() {
        adapter = new UserAdminAdapter(this, new ArrayList<>());
        rvUsers.setLayoutManager(new LinearLayoutManager(this));
        rvUsers.setAdapter(adapter);
    }

    private void setupClickListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void loadUsers() {
        progressBar.setVisibility(View.VISIBLE);

        firebaseService.getAllUsers(new FirebaseService.Callback<List<User>>() {
            @Override
            public void onSuccess(List<User> users) {
                progressBar.setVisibility(View.GONE);
                adapter.updateUsers(users);
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ManageUsersActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
