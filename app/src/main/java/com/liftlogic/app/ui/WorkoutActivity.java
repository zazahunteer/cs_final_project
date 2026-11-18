package com.liftlogic.app.ui;

import android.content.DialogInterface;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.liftlogic.app.R;
import com.liftlogic.app.adapter.PlannedExerciseAdapter;
import com.liftlogic.app.adapter.SetAdapter;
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

/**
 * One workout: shows the exercises of the day and the target for each one,
 * saves sets, runs the rest timer and says when there is a new record.
 *
 */
public class WorkoutActivity extends AppCompatActivity {

    /** The place of the training day in the plan, 0 is the first day. */
    public static final String EXTRA_DAY = "day";
    private static final long REST_TIME = 90 * 1000;
    private static final long ONE_SECOND = 1000;

    private ActivityWorkoutBinding binding;
    private DatabaseReference userRef;
    private ValueEventListener userListener;
    private ExerciseCatalog catalog = new ExerciseCatalog();
    private ArrayList<PlannedExercise> plannedExercises = new ArrayList<>();
    private ArrayList<Workout> history = new ArrayList<>();
    private ArrayList<SetEntry> sets = new ArrayList<>();
    private PlannedExerciseAdapter exerciseAdapter;
    private SetAdapter setAdapter;
    private RecordTracker recordTracker;
    /** The exercise that the user does now. It is null until the plan is loaded. */
    private Exercise selected;
    private CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWorkoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        exerciseAdapter = new PlannedExerciseAdapter(this, plannedExercises);
        binding.lvExercises.setAdapter(exerciseAdapter);
        setAdapter = new SetAdapter(this, sets);
        binding.lvSets.setAdapter(setAdapter);

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);
        readUser();
        setClicks();
    }

    /** Reads the day of the plan and the old workouts together, the target needs both. */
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
        recordTracker = new RecordTracker(history, new RecordListener() {
            @Override
            public void onNewRecord(SetEntry set) {
                showRecord(set);
            }
        });
    }

    private void showDay(DayPlan dayPlan) {
        binding.tvTitle.setText(dayPlan.getTitle());
        plannedExercises.clear();
        plannedExercises.addAll(dayPlan.getExercises());
        exerciseAdapter.notifyDataSetChanged();
        if (!plannedExercises.isEmpty()) {
            selectExercise(plannedExercises.get(0));
        }
    }

    private void setClicks() {
        binding.lvExercises.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                selectExercise(plannedExercises.get(position));
            }
        });
        binding.btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveSet();
            }
        });
        binding.btnFinish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finishWorkout();
            }
        });
    }

    private void selectExercise(PlannedExercise planned) {
        selected = catalog.findById(planned.getExerciseId());
        if (selected == null) {
            return;
        }
        SetEntry target = new ProgressionEngine().suggest(selected, planned, history);
        binding.tvSelected.setText(selected.getName());
        binding.tvTarget.setText(getString(R.string.target, target.toString()));
        binding.etWeight.setText(String.valueOf(target.getWeight()));
        binding.etReps.setText(String.valueOf(target.getReps()));
        // A bodyweight exercise always has weight 0, so the field is off.
        binding.etWeight.setEnabled(selected.isWeighted());
        if (selected.isWeighted() && target.getWeight() == 0) {
            binding.tvTarget.setText(getString(R.string.target_first_time, target.getReps()));
            binding.etWeight.setText("");
        }
    }

    private void saveSet() {
        if (selected == null) {
            return;
        }
        String weightText = binding.etWeight.getText().toString().trim();
        String repsText = binding.etReps.getText().toString().trim();
        SetEntry set = selected.makeSet(weightText, repsText);
        if (set == null) {
            Toast.makeText(this, R.string.wrong_set, Toast.LENGTH_LONG).show();
            return;
        }
        sets.add(set);
        setAdapter.notifyDataSetChanged();
        binding.lvSets.setSelection(sets.size() - 1);
        recordTracker.addSet(set);
        startTimer();
    }

    private void showRecord(SetEntry set) {
        String name = catalog.findName(set.getExerciseId());
        String text = getString(R.string.new_record, name, set.toString());
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    private void startTimer() {
        stopTimer();
        timer = new CountDownTimer(REST_TIME, ONE_SECOND) {
            @Override
            public void onTick(long timeLeft) {
                binding.tvTimer.setText(getString(R.string.rest_left, timeLeft / ONE_SECOND));
            }

            @Override
            public void onFinish() {
                binding.tvTimer.setText(R.string.rest_over);
            }
        };
        timer.start();
    }

    private void stopTimer() {
        if (timer != null) {
            timer.cancel();
        }
    }

    private void finishWorkout() {
        if (sets.isEmpty()) {
            Toast.makeText(this, R.string.no_sets, Toast.LENGTH_SHORT).show();
            return;
        }
        String title = binding.tvTitle.getText().toString();
        Workout workout = new Workout(null, title, System.currentTimeMillis(), sets);
        userRef.child("workouts").push().setValue(workout);
        Toast.makeText(this, R.string.workout_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public void onBackPressed() {
        if (sets.isEmpty()) {
            super.onBackPressed();
        } else {
            askBeforeLeaving();
        }
    }

    private void askBeforeLeaving() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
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
        stopTimer();
    }
}
