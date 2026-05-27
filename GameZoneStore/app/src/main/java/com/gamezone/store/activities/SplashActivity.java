package com.gamezone.store.activities;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.gamezone.store.R;
import com.gamezone.store.services.FirebaseService;

/**
 * Pantalla de splash con animacion de entrada.
 * Verifica si hay sesion activa y redirige al destino correcto.
 */
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION_MS = 2500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView imgLogo   = findViewById(R.id.imgLogo);
        TextView  tvAppName = findViewById(R.id.tvAppName);
        TextView  tvTagline = findViewById(R.id.tvTagline);

        // Animacion de entrada: fade + scale
        imgLogo.setAlpha(0f);
        imgLogo.setScaleX(0.5f);
        imgLogo.setScaleY(0.5f);
        tvAppName.setAlpha(0f);
        tvTagline.setAlpha(0f);

        ObjectAnimator logoAlpha  = ObjectAnimator.ofFloat(imgLogo, View.ALPHA, 0f, 1f);
        ObjectAnimator logoScaleX = ObjectAnimator.ofFloat(imgLogo, View.SCALE_X, 0.5f, 1f);
        ObjectAnimator logoScaleY = ObjectAnimator.ofFloat(imgLogo, View.SCALE_Y, 0.5f, 1f);
        ObjectAnimator nameAlpha  = ObjectAnimator.ofFloat(tvAppName, View.ALPHA, 0f, 1f);
        ObjectAnimator tagAlpha   = ObjectAnimator.ofFloat(tvTagline, View.ALPHA, 0f, 1f);

        AnimatorSet logoSet = new AnimatorSet();
        logoSet.playTogether(logoAlpha, logoScaleX, logoScaleY);
        logoSet.setDuration(700);

        AnimatorSet textSet = new AnimatorSet();
        textSet.playSequentially(nameAlpha, tagAlpha);
        textSet.setDuration(400);
        textSet.setStartDelay(600);

        AnimatorSet fullSet = new AnimatorSet();
        fullSet.playTogether(logoSet, textSet);
        fullSet.start();

        // Navegar despues del splash
        new Handler(Looper.getMainLooper()).postDelayed(this::navigateToNext, SPLASH_DURATION_MS);
    }

    private void navigateToNext() {
        Intent intent;
        if (FirebaseService.getInstance().isLoggedIn()) {
            // Hay sesion activa, ir al main
            intent = new Intent(this, MainActivity.class);
        } else {
            // Sin sesion, ir al login
            intent = new Intent(this, LoginActivity.class);
        }
        startActivity(intent);
        finish();
        // Transicion suave
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
