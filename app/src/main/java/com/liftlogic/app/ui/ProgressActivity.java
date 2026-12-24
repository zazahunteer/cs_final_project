package com.liftlogic.app.ui;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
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
import com.liftlogic.app.adapter.DayPlanAdapter;
import com.liftlogic.app.databinding.ActivityProgressBinding;
import com.liftlogic.app.databinding.ItemExerciseBinding;
import com.liftlogic.app.databinding.ViewProgressTopBinding;
import com.liftlogic.app.logic.ExerciseCatalog;
import com.liftlogic.app.model.Exercise;
import com.liftlogic.app.model.Workout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

/**
 * The tab Progress. The user taps an exercise and sees a chart of the best result
 * in every workout.
 *
 */
public class ProgressActivity extends AppCompatActivity {

    private ActivityProgressBinding binding;
    /** The card with the chart. It is inside the ListView, so it scrolls together with it. */
    private ViewProgressTopBinding top;
    private DatabaseReference workoutsRef;
    private ValueEventListener workoutsListener;
    private ArrayList<Workout> workouts = new ArrayList<>();
    private ArrayList<Exercise> exercises = new ExerciseCatalog().getAll();
    private Exercise selected = exercises.get(0);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProgressBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        new TabBar(this, binding.tabBar, binding.tabBar.tabProgress);
        binding.header.tvScreenTitle.setText(R.string.progress_title);
        showList();
        setSegments();

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        workoutsRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("workouts");
        readWorkouts();
    }

    private void showList() {
        top = ViewProgressTopBinding.inflate(getLayoutInflater(), binding.lvExercises, false);
        binding.lvExercises.addHeaderView(top.getRoot(), null, false);
        // Only this screen needs such rows, so the adapter is an anonymous class.
        binding.lvExercises.setAdapter(new ArrayAdapter<Exercise>(this, 0, exercises) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                return makeRow(position, parent);
            }
        });
        binding.lvExercises.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // The header is row 0 of the list, so the first exercise is row 1.
                selected = exercises.get(position - binding.lvExercises.getHeaderViewsCount());
                showChart();
                // Back to the top, where the chart is.
                binding.lvExercises.setSelection(0);
            }
        });
    }

    private View makeRow(int position, ViewGroup parent) {
        ItemExerciseBinding row = ItemExerciseBinding.inflate(getLayoutInflater(), parent, false);
        row.tvName.setText(exercises.get(position).getName());
        row.getRoot().setBackgroundResource(DayPlanAdapter.findBackground(position, exercises.size()));
        if (position > 0) {
            row.divider.setVisibility(View.VISIBLE);
        }
        return row.getRoot();
    }

    /** The chart shows the strength for all the time. The other choices are only design. */
    private void setSegments() {
        binding.segmentStrength.setSelected(true);
        binding.periodAll.setSelected(true);
        binding.segmentVolume.setOnClickListener(new DesignOnlyListener());
        binding.segmentExercises.setOnClickListener(new DesignOnlyListener());
        binding.period4w.setOnClickListener(new DesignOnlyListener());
        binding.period12w.setOnClickListener(new DesignOnlyListener());
        binding.period1y.setOnClickListener(new DesignOnlyListener());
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
        top.tvSelected.setText(selected.getName());
        showBest(results);
        top.chart.setData(results, dates);
    }

    /** A bodyweight exercise has no weight, so its result is the reps. */
    private double findResult(Workout workout) {
        if (selected.isWeighted()) {
            return workout.findBestWeight(selected.getId());
        }
        return workout.findBestReps(selected.getId());
    }

    /** Writes the biggest result above the chart. */
    private void showBest(ArrayList<Double> results) {
        if (selected.isWeighted()) {
            top.tvCaption.setText(R.string.best_weight_ever);
        } else {
            top.tvCaption.setText(R.string.best_reps_ever);
        }
        if (results.isEmpty()) {
            top.tvBest.setText(R.string.no_value);
        } else if (selected.isWeighted()) {
            top.tvBest.setText(getString(R.string.value_kg, String.valueOf(Collections.max(results))));
        } else {
            top.tvBest.setText(getString(R.string.value_reps, Collections.max(results).intValue()));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        workoutsRef.removeEventListener(workoutsListener);
    }
}
