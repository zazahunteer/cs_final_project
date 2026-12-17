package com.liftlogic.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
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
import com.liftlogic.app.adapter.DayPlanAdapter;
import com.liftlogic.app.databinding.ActivityMainBinding;
import com.liftlogic.app.helper.ReminderScheduler;
import com.liftlogic.app.model.DayPlan;
import com.liftlogic.app.model.UserProfile;

import java.util.ArrayList;

/**
 * The main screen: the plan of the user and buttons to all the other screens.
 *
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private DatabaseReference userRef;
    private ValueEventListener userListener;
    private ArrayList<DayPlan> plan;
    private DayPlanAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        plan = new ArrayList<>();
        adapter = new DayPlanAdapter(this, plan);
        binding.lvPlan.setAdapter(adapter);
        binding.lvPlan.setEmptyView(binding.tvEmpty);

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);
        readUser();
        setPlanClick();
        setButtons();
    }

    private void readUser() {
        userListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                showProfile(snapshot.child("profile").getValue(UserProfile.class));
                showPlan(snapshot.child("plan"));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        userRef.addValueEventListener(userListener);
    }

    private void showProfile(UserProfile profile) {
        // The profile is null when nothing is saved in the database yet.
        if (profile == null || profile.getTrainingDays().isEmpty()) {
            startActivity(new Intent(this, SetupActivity.class));
            return;
        }
        binding.tvHello.setText(getString(R.string.hello, profile.getName()));
        // Android forgets alarms after a restart, so the alarm is set here again.
        ReminderScheduler.saveDays(this, profile.getTrainingDays());
    }

    private void showPlan(DataSnapshot planSnapshot) {
        plan.clear();
        for (DataSnapshot child : planSnapshot.getChildren()) {
            plan.add(child.getValue(DayPlan.class));
        }
        adapter.notifyDataSetChanged();
    }

    private void setPlanClick() {
        binding.lvPlan.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(MainActivity.this, WorkoutActivity.class);
                intent.putExtra(WorkoutActivity.EXTRA_DAY, position);
                startActivity(intent);
            }
        });
    }

    private void setButtons() {
        binding.btnHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, HistoryActivity.class));
            }
        });
        binding.btnProgress.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, ProgressActivity.class));
            }
        });
        binding.btnCoach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, CoachActivity.class));
            }
        });
        binding.btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, SetupActivity.class));
            }
        });
        binding.btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                logout();
            }
        });
    }

    private void logout() {
        // Stop listening first: after signOut the database does not let us read.
        userRef.removeEventListener(userListener);
        // An empty list of days turns the reminders off.
        ReminderScheduler.saveDays(this, new ArrayList<>());
        FirebaseAuth.getInstance().signOut();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        userRef.removeEventListener(userListener);
    }
}
