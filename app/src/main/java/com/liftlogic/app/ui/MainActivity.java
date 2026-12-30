package com.liftlogic.app.ui;

import android.content.Intent;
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
import com.liftlogic.app.adapter.DayPlanAdapter;
import com.liftlogic.app.databinding.ActivityMainBinding;
import com.liftlogic.app.databinding.ItemDayCellBinding;
import com.liftlogic.app.helper.ReminderScheduler;
import com.liftlogic.app.model.DayPlan;
import com.liftlogic.app.model.UserProfile;
import com.liftlogic.app.model.Workout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private DatabaseReference userRef;
    private ValueEventListener userListener;
    private ArrayList<DayPlan> plan = new ArrayList<>();
    private int nextDay = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        new TabBar(this, binding.tabBar, binding.tabBar.tabToday);
        binding.header.btnAccount.setVisibility(View.VISIBLE);

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);
        readUser();
        setButtons();
    }

    @Override
    protected void onStart() {
        super.onStart();
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, d MMMM", Locale.US);
        binding.header.tvScreenTitle.setText(dateFormat.format(new Date()));
        showWeek();
    }

    private void readUser() {
        userListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                showProfile(snapshot.child("profile").getValue(UserProfile.class));
                showPlan(snapshot);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                    Toast.makeText(MainActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        };
        userRef.addValueEventListener(userListener);
    }

    private void showProfile(UserProfile profile) {
        if (profile != null) {
            binding.header.tvInitial.setText(profile.makeInitial());
        }
        boolean hasDays = profile != null && !profile.getTrainingDays().isEmpty();
        if (hasDays) {
            ReminderScheduler.saveDays(this, profile.getTrainingDays());
        } else if (!isFinishing()) {
            startActivity(new Intent(this, SetupActivity.class));
        }
    }

    private void showPlan(DataSnapshot userSnapshot) {
        plan.clear();
        for (DataSnapshot child : userSnapshot.child("plan").getChildren()) {
            plan.add(child.getValue(DayPlan.class));
        }
        binding.btnStart.setEnabled(true);
        if (plan.isEmpty()) {
            binding.tvWorkoutTitle.setText(R.string.no_plan_title);
            binding.tvWorkoutInfo.setText(R.string.no_plan_text);
            binding.btnStart.setText(R.string.set_up_plan);
            return;
        }
        nextDay = findNextDay(userSnapshot.child("workouts"));
        binding.tvWorkoutTitle.setText(plan.get(nextDay).getTitle());
        binding.tvWorkoutInfo.setText(DayPlanAdapter.makeInfo(this, plan.get(nextDay)));
        binding.btnStart.setText(R.string.start_workout);
    }

    private int findNextDay(DataSnapshot workoutsSnapshot) {
        String lastTitle = "";
        for (DataSnapshot child : workoutsSnapshot.getChildren()) {
            lastTitle = child.getValue(Workout.class).getTitle();
        }
        for (int i = 0; i < plan.size(); i++) {
            if (plan.get(i).getTitle().equals(lastTitle)) {
                return (i + 1) % plan.size();
            }
        }
        return 0;
    }

    private void showWeek() {
        String[] letters = {"S", "M", "T", "W", "T", "F", "S"};
        Calendar day = Calendar.getInstance();
        int today = day.get(Calendar.DAY_OF_MONTH);
        day.setFirstDayOfWeek(Calendar.SUNDAY);
        day.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        binding.weekStrip.removeAllViews();
        for (int i = 0; i < letters.length; i++) {
            int number = day.get(Calendar.DAY_OF_MONTH);
            ItemDayCellBinding cell = ItemDayCellBinding.inflate(
                    getLayoutInflater(), binding.weekStrip, false);
            cell.tvWeekday.setText(letters[i]);
            cell.tvNumber.setText(String.valueOf(number));
            cell.tvNumber.setSelected(number == today);
            binding.weekStrip.addView(cell.getRoot());
            day.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private void setButtons() {
        binding.btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startNextWorkout();
            }
        });
        binding.btnOtherDay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, PlanActivity.class));
            }
        });
        binding.btnCalendar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, HistoryActivity.class));
            }
        });
        binding.header.btnAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, AccountActivity.class));
            }
        });
        binding.btnNutrition.setOnClickListener(new DesignOnlyListener());
        binding.btnRecovery.setOnClickListener(new DesignOnlyListener());
    }

    private void startNextWorkout() {
        if (plan.isEmpty()) {
            startActivity(new Intent(this, SetupActivity.class));
            return;
        }
        Intent intent = new Intent(this, WorkoutActivity.class);
        intent.putExtra(WorkoutActivity.EXTRA_DAY, nextDay);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        userRef.removeEventListener(userListener);
    }
}
