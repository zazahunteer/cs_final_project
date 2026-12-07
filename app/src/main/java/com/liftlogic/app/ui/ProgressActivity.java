package com.liftlogic.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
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
import com.liftlogic.app.databinding.ActivityProgressBinding;
import com.liftlogic.app.logic.ExerciseCatalog;
import com.liftlogic.app.model.Exercise;
import com.liftlogic.app.model.Workout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * The user taps an exercise and sees a chart of the best result in every workout.
 *
 */
public class ProgressActivity extends AppCompatActivity {

    private ActivityProgressBinding binding;
    private DatabaseReference workoutsRef;
    private ValueEventListener workoutsListener;
    private ArrayList<Workout> workouts = new ArrayList<>();
    private ArrayList<Exercise> exercises;
    private Exercise selected;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProgressBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        exercises = new ExerciseCatalog().getAll();
        // The ready adapter of Android is enough here: it shows toString(), the name.
        binding.lvExercises.setAdapter(new ArrayAdapter<Exercise>(
                this, android.R.layout.simple_list_item_1, exercises));
        binding.lvExercises.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                selected = exercises.get(position);
                showChart();
            }
        });

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        workoutsRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("workouts");
        selected = exercises.get(0);
        readWorkouts();
    }

    private void readWorkouts() {
        workoutsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                workouts.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    workouts.add(child.getValue(Workout.class));
                }
                showChart();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProgressActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        workoutsRef.addValueEventListener(workoutsListener);
    }

    private void showChart() {
        ArrayList<Double> results = new ArrayList<>();
        ArrayList<String> dates = new ArrayList<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yy", Locale.US);
        String id = selected.getId();
        for (Workout workout : workouts) {
            // Workouts without this exercise are not in the chart.
            if (!workout.findSets(id).isEmpty()) {
                results.add(findResult(workout));
                dates.add(dateFormat.format(new Date(workout.getDate())));
            }
        }
        int title = R.string.best_reps;
        if (selected.isWeighted()) {
            title = R.string.best_weight;
        }
        binding.tvSelected.setText(getString(title, selected.getName()));
        binding.chart.setData(results, dates);
    }

    /** A bodyweight exercise has no weight, so its result is the reps. */
    private double findResult(Workout workout) {
        if (selected.isWeighted()) {
            return workout.findBestWeight(selected.getId());
        }
        return workout.findBestReps(selected.getId());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        workoutsRef.removeEventListener(workoutsListener);
    }
}
