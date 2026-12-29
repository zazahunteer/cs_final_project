package com.liftlogic.app.ui;

import android.content.DialogInterface;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.liftlogic.app.R;
import com.liftlogic.app.adapter.PlannedExerciseAdapter;
import com.liftlogic.app.databinding.ActivityWorkoutBinding;
import com.liftlogic.app.logic.ExerciseCatalog;
import com.liftlogic.app.logic.ProgressionEngine;
import com.liftlogic.app.logic.RecordListener;
import com.liftlogic.app.logic.RecordTracker;
import com.liftlogic.app.model.DayPlan;
import com.liftlogic.app.model.Exercise;
import com.liftlogic.app.model.PlannedExercise;
import com.liftlogic.app.model.SetEntry;
import com.liftlogic.app.model.Workout;

import java.util.ArrayList;

public class WorkoutActivity extends AppCompatActivity implements RecordListener {

    public static final String EXTRA_DAY = "day";
    private static final long REST_TIME = 90 * 1000;
    private static final long ONE_SECOND = 1000;

    private ActivityWorkoutBinding binding;
    private DatabaseReference userRef;
    private ValueEventListener userListener;
    private ExerciseCatalog catalog = new ExerciseCatalog();
    private ArrayList<PlannedExercise> plannedExercises = new ArrayList<>();
    private ArrayList<Workout> history = new ArrayList<>();
    private Workout workout = new Workout();
    private PlannedExerciseAdapter exerciseAdapter;
    private RecordTracker recordTracker;
    private SetSheet sheet;
    private CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWorkoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        exerciseAdapter = new PlannedExerciseAdapter(this, plannedExercises, workout, history,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View button) {
                        openSheet((int) button.getTag());
                    }
                });
        binding.lvExercises.setAdapter(exerciseAdapter);

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);
        readUser();
        setClicks();
        createTimer();
    }

    private void readUser() {
        String day = String.valueOf(getIntent().getIntExtra(EXTRA_DAY, 0));
        userListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                readHistory(snapshot.child("workouts"));
                DayPlan dayPlan = snapshot.child("plan").child(day).getValue(DayPlan.class);
                if (dayPlan != null) {
                    showDay(dayPlan);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(WorkoutActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        userRef.addValueEventListener(userListener);
    }

    private void readHistory(DataSnapshot workoutsSnapshot) {
        history.clear();
        for (DataSnapshot child : workoutsSnapshot.getChildren()) {
            history.add(child.getValue(Workout.class));
        }
        recordTracker = new RecordTracker(history, this);
    }

    private void showDay(DayPlan dayPlan) {
        workout.setTitle(dayPlan.getTitle());
        binding.toolbar.setTitle(dayPlan.getTitle());
        plannedExercises.clear();
        plannedExercises.addAll(dayPlan.getExercises());
        exerciseAdapter.notifyDataSetChanged();
    }

    private void setClicks() {
        binding.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        binding.lvExercises.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                exerciseAdapter.setCurrent(position);
            }
        });
        binding.btnFinish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finishWorkout();
            }
        });
    }

    private void openSheet(int position) {
        exerciseAdapter.setCurrent(position);
        PlannedExercise planned = plannedExercises.get(position);
        Exercise exercise = catalog.findById(planned.getExerciseId());
        SetEntry target = new ProgressionEngine().suggest(exercise, planned, history);
        SetEntry start = target;
        for (SetEntry set : workout.findSets(exercise.getId())) {
            start = set;
        }
        sheet = new SetSheet(this, exercise, start, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveSet();
            }
        });
        sheet.show(PlannedExerciseAdapter.makeTargetText(this, exercise, target));
    }

    private void saveSet() {
        SetEntry set = sheet.readSet();
        if (set != null) {
            workout.getSets().add(set);
            exerciseAdapter.notifyDataSetChanged();
            recordTracker.addSet(set);
            startTimer();
        }
    }

    @Override
    public void onNewRecord(SetEntry set) {
        String name = catalog.findName(set.getExerciseId());
        Toast.makeText(this, getString(R.string.new_record, name, set), Toast.LENGTH_LONG).show();
    }

    private void createTimer() {
        timer = new CountDownTimer(REST_TIME, ONE_SECOND) {
            @Override
            public void onTick(long timeLeft) {
                showTimeLeft(timeLeft);
            }

            @Override
            public void onFinish() {
                showTimeLeft(0);
                binding.tvTimerTitle.setText(R.string.rest_over);
            }
        };
    }

    private void startTimer() {
        binding.timerPanel.setVisibility(View.VISIBLE);
        binding.tvTimerTitle.setText(R.string.rest);
        timer.cancel();
        timer.start();
    }

    private void showTimeLeft(long timeLeft) {
        long seconds = timeLeft / ONE_SECOND;
        binding.tvTimer.setText(getString(R.string.timer_format, seconds / 60, seconds % 60));
        binding.timerProgress.setProgress((int) (timeLeft * 100 / REST_TIME));
    }

    private void finishWorkout() {
        if (workout.getSets().isEmpty()) {
            Toast.makeText(this, R.string.no_sets, Toast.LENGTH_SHORT).show();
            return;
        }
        workout.setDate(System.currentTimeMillis());
        userRef.child("workouts").push().setValue(workout);
        Toast.makeText(this, R.string.workout_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public void onBackPressed() {
        if (workout.getSets().isEmpty()) {
            super.onBackPressed();
            return;
        }
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle(R.string.leave_title);
        builder.setMessage(R.string.leave_message);
        builder.setNegativeButton(R.string.stay, null);
        builder.setPositiveButton(R.string.leave, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finish();
            }
        });
        builder.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        userRef.removeEventListener(userListener);
        timer.cancel();
    }
}
