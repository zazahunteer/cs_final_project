package com.liftlogic.app.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.liftlogic.app.R;
import com.liftlogic.app.databinding.ActivityAccountBinding;
import com.liftlogic.app.helper.ReminderScheduler;
import com.liftlogic.app.model.UserProfile;

import java.util.ArrayList;

/**
 * Shows the profile and the time of the reminder. From here the user opens
 * the settings and the history, and signs out.
 *
 */
public class AccountActivity extends AppCompatActivity {

    private ActivityAccountBinding binding;
    private DatabaseReference profileRef;
    private ValueEventListener profileListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAccountBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        FirebaseAuth auth = FirebaseAuth.getInstance();
        binding.tvEmail.setText(auth.getCurrentUser().getEmail());
        String uid = auth.getCurrentUser().getUid();
        profileRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("profile");
        readProfile();
        setButtons();
        setSetupButtons();
    }

    /** Runs also after SetupActivity, so a new reminder time is shown at once. */
    @Override
    protected void onStart() {
        super.onStart();
        SharedPreferences prefs = getSharedPreferences(ReminderScheduler.PREFS_NAME, MODE_PRIVATE);
        int hour = prefs.getInt(ReminderScheduler.KEY_HOUR, ReminderScheduler.DEFAULT_HOUR);
        int minute = prefs.getInt(ReminderScheduler.KEY_MINUTE, 0);
        binding.tvReminder.setText(getString(R.string.time_format, hour, minute));
    }

    private void readProfile() {
        profileListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                UserProfile profile = snapshot.getValue(UserProfile.class);
                if (profile != null) {
                    showProfile(profile);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AccountActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        profileRef.addValueEventListener(profileListener);
    }

    private void showProfile(UserProfile profile) {
        binding.tvInitial.setText(profile.getName().substring(0, 1).toUpperCase());
        binding.tvName.setText(profile.getName());
        binding.tvGoal.setText(profile.getGoal());
        binding.tvDays.setText(String.valueOf(profile.getTrainingDays().size()));
    }

    private void setButtons() {
        binding.btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        binding.btnHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(AccountActivity.this, HistoryActivity.class));
            }
        });
        binding.btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                logout();
            }
        });
        binding.btnRecords.setOnClickListener(new DesignOnlyListener());
    }

    /** The goal, the days and the reminder are all changed in SetupActivity: one listener for four buttons. */
    private void setSetupButtons() {
        View.OnClickListener openSetup = new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(AccountActivity.this, SetupActivity.class));
            }
        };
        binding.btnEdit.setOnClickListener(openSetup);
        binding.btnGoal.setOnClickListener(openSetup);
        binding.btnDays.setOnClickListener(openSetup);
        binding.btnReminder.setOnClickListener(openSetup);
    }

    private void logout() {
        // Stop listening first: after signOut the database does not let us read.
        profileRef.removeEventListener(profileListener);
        // An empty list of days turns the reminders off.
        ReminderScheduler.saveDays(this, new ArrayList<>());
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        // Closes all the open screens, so Back does not return to the account.
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        profileRef.removeEventListener(profileListener);
    }
}
