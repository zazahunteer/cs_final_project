package com.liftlogic.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.liftlogic.app.databinding.ActivitySplashBinding;
import com.liftlogic.app.helper.AiCoach;

public class SplashActivity extends AppCompatActivity {

    private static final long SHOW_TIME = 700;

    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(ActivitySplashBinding.inflate(getLayoutInflater()).getRoot());
        AiCoach.startAppCheck();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                openNext();
            }
        }, SHOW_TIME);
    }

    private void openNext() {
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            startActivity(new Intent(this, MainActivity.class));
        } else {
            startActivity(new Intent(this, LoginActivity.class));
        }
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
