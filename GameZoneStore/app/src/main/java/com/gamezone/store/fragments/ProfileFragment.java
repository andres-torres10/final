package com.gamezone.store.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.gamezone.store.R;
import com.gamezone.store.activities.FavoritesActivity;
import com.gamezone.store.activities.LoginActivity;
import com.gamezone.store.activities.OrderHistoryActivity;
import com.gamezone.store.activities.ProfileActivity;
import com.gamezone.store.activities.admin.AdminDashboardActivity;
import com.gamezone.store.models.User;
import com.gamezone.store.services.FirebaseService;

/**
 * Fragment del perfil de usuario.
 * Muestra información del usuario y opciones de navegación.
 */
public class ProfileFragment extends Fragment {

    private TextView tvUserName, tvUserEmail, tvUserRole;
    private ImageView imgAvatar;
    private LinearLayout optionEditProfile, optionOrders, optionFavorites,
                         optionAdmin, optionSettings, optionLogout;

    private FirebaseService firebaseService;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        firebaseService = FirebaseService.getInstance();
        initViews(view);
        setupClickListeners();
        loadUserData();
    }

    private void initViews(View view) {
        tvUserName        = view.findViewById(R.id.tvUserName);
        tvUserEmail       = view.findViewById(R.id.tvUserEmail);
        tvUserRole        = view.findViewById(R.id.tvUserRole);
        imgAvatar         = view.findViewById(R.id.imgAvatar);
        optionEditProfile = view.findViewById(R.id.optionEditProfile);
        optionOrders      = view.findViewById(R.id.optionOrders);
        optionFavorites   = view.findViewById(R.id.optionFavorites);
        optionAdmin       = view.findViewById(R.id.optionAdmin);
        optionSettings    = view.findViewById(R.id.optionSettings);
        optionLogout      = view.findViewById(R.id.optionLogout);
    }

    private void setupClickListeners() {
        optionEditProfile.setOnClickListener(v ->
            startActivity(new Intent(requireContext(), ProfileActivity.class)));

        optionOrders.setOnClickListener(v ->
            startActivity(new Intent(requireContext(), OrderHistoryActivity.class)));

        optionFavorites.setOnClickListener(v ->
            startActivity(new Intent(requireContext(), FavoritesActivity.class)));

        optionAdmin.setOnClickListener(v ->
            startActivity(new Intent(requireContext(), AdminDashboardActivity.class)));

        optionSettings.setOnClickListener(v ->
            Toast.makeText(requireContext(), "Configuración próximamente", Toast.LENGTH_SHORT).show());

        optionLogout.setOnClickListener(v -> showLogoutDialog());

        // Configurar iconos y textos de las opciones
        setupOptionItem(optionEditProfile, R.drawable.ic_edit, "Editar perfil");
        setupOptionItem(optionOrders, R.drawable.ic_orders, "Mis pedidos");
        setupOptionItem(optionFavorites, R.drawable.ic_favorite, "Favoritos");
        setupOptionItem(optionAdmin, R.drawable.ic_settings, "Panel Admin");
        setupOptionItem(optionSettings, R.drawable.ic_settings, "Configuración");
        setupOptionItem(optionLogout, R.drawable.ic_logout, "Cerrar sesión");
    }

    private void setupOptionItem(View option, int iconRes, String title) {
        ImageView icon = option.findViewById(R.id.ivOptionIcon);
        TextView text = option.findViewById(R.id.tvOptionTitle);
        icon.setImageResource(iconRes);
        text.setText(title);
    }

    private void loadUserData() {
        firebaseService.getCurrentUserData(new FirebaseService.Callback<User>() {
            @Override
            public void onSuccess(User user) {
                currentUser = user;
                tvUserName.setText(user.getFullName());
                tvUserEmail.setText(user.getEmail());
                tvUserRole.setText(user.isAdmin() ? "Administrador" : "Usuario");

                // Mostrar opción admin solo si es admin
                optionAdmin.setVisibility(user.isAdmin() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
            .setTitle("Cerrar sesión")
            .setMessage("¿Estás seguro de que quieres cerrar sesión?")
            .setPositiveButton("Sí", (dialog, which) -> {
                firebaseService.logout();
                Intent intent = new Intent(requireContext(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserData(); // Recargar al volver
    }
}
