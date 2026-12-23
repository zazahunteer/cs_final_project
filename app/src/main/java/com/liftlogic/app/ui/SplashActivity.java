package com.liftlogic.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.liftlogic.app.databinding.ActivitySplashBinding;

/**
 * The first screen: shows the name of the app for a moment.
 * Then it opens MainActivity if the user is logged in, or LoginActivity if not.
 *
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SHOW_TIME = 700;

    private Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(ActivitySplashBinding.inflate(getLayoutInflater()).getRoot());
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

    /** If the user leaves before the time is over, nothing must open. */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
