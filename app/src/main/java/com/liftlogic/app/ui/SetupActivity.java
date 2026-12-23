package com.liftlogic.app.ui;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.liftlogic.app.R;
import com.liftlogic.app.databinding.ActivitySetupBinding;
import com.liftlogic.app.helper.ReminderScheduler;
import com.liftlogic.app.logic.PlanGenerator;
import com.liftlogic.app.model.UserProfile;

import java.util.ArrayList;

/**
 * The user chooses a name, a goal, training days and the time of the reminder.
 * Save writes the profile and a new plan to Firebase, and the time to the phone.
 *
 */
public class SetupActivity extends AppCompatActivity {

    private ActivitySetupBinding binding;
    private DatabaseReference userRef;
    private ValueEventListener profileListener;
    /** The place in the array plus 1 is the number of the day: 1 is Sunday. */
    private Chip[] dayChips;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySetupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        dayChips = new Chip[]{binding.chipSunday, binding.chipMonday, binding.chipTuesday,
                binding.chipWednesday, binding.chipThursday, binding.chipFriday, binding.chipSaturday};

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);
        readProfile();

        prefs = getSharedPreferences(ReminderScheduler.PREFS_NAME, MODE_PRIVATE);
        int hour = prefs.getInt(ReminderScheduler.KEY_HOUR, ReminderScheduler.DEFAULT_HOUR);
        binding.etHour.setText(String.valueOf(hour));
        binding.etMinute.setText(String.valueOf(prefs.getInt(ReminderScheduler.KEY_MINUTE, 0)));
        askNotificationPermission();
        setClicks();
    }

    private void setClicks() {
        binding.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        binding.btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkFields();
            }
        });
    }

    /** Since Android 13 the user must allow notifications while the app is running. */
    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        String permission = Manifest.permission.POST_NOTIFICATIONS;
        if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{permission}, 1);
        }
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
                Toast.makeText(SetupActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        userRef.child("profile").addValueEventListener(profileListener);
    }

    private void showProfile(UserProfile profile) {
        binding.etName.setText(profile.getName());
        // A new user has no days yet. The goal is not chosen yet either.
        if (profile.getTrainingDays().isEmpty()) {
            return;
        }
        if (UserProfile.GOAL_STRENGTH.equals(profile.getGoal())) {
            binding.chipStrength.setChecked(true);
        } else if (UserProfile.GOAL_MUSCLE.equals(profile.getGoal())) {
            binding.chipMuscle.setChecked(true);
        } else {
            binding.chipFitness.setChecked(true);
        }
        for (int i = 0; i < dayChips.length; i++) {
            dayChips[i].setChecked(profile.getTrainingDays().contains(i + 1));
        }
    }

    private void checkFields() {
        String name = binding.etName.getText().toString().trim();
        ArrayList<Integer> days = getChosenDays();
        if (name.isEmpty()) {
            binding.tilName.setError(getString(R.string.field_empty));
            return;
        }
        binding.tilName.setError(null);
        if (days.isEmpty()) {
            Toast.makeText(this, R.string.choose_a_day, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!saveTime()) {
            Toast.makeText(this, R.string.wrong_time, Toast.LENGTH_SHORT).show();
            return;
        }
        save(new UserProfile(name, getChosenGoal(), days));
    }

    /** Saves the reminder time on the phone. Returns false if the time is wrong. */
    private boolean saveTime() {
        String hourText = binding.etHour.getText().toString().trim();
        String minuteText = binding.etMinute.getText().toString().trim();
        if (hourText.isEmpty() || minuteText.isEmpty()) {
            return false;
        }
        int hour = Integer.parseInt(hourText);
        int minute = Integer.parseInt(minuteText);
        if (hour > 23 || minute > 59) {
            return false;
        }
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(ReminderScheduler.KEY_HOUR, hour);
        editor.putInt(ReminderScheduler.KEY_MINUTE, minute);
        editor.apply();
        return true;
    }

    private String getChosenGoal() {
        if (binding.chipStrength.isChecked()) {
            return UserProfile.GOAL_STRENGTH;
        }
        if (binding.chipMuscle.isChecked()) {
            return UserProfile.GOAL_MUSCLE;
        }
        return UserProfile.GOAL_FITNESS;
    }

    private ArrayList<Integer> getChosenDays() {
        ArrayList<Integer> days = new ArrayList<>();
        for (int i = 0; i < dayChips.length; i++) {
            if (dayChips[i].isChecked()) {
                days.add(i + 1);
            }
        }
        return days;
    }

    private void save(UserProfile profile) {
        PlanGenerator generator = new PlanGenerator();
        // The profile goes first: MainActivity opens this screen when it sees no days.
        userRef.child("profile").setValue(profile);
        userRef.child("plan").setValue(generator.generate(profile));
        ReminderScheduler.saveDays(this, profile.getTrainingDays());
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        userRef.child("profile").removeEventListener(profileListener);
    }
}
