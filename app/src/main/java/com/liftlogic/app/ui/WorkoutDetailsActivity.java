package com.liftlogic.app.ui;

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
import com.liftlogic.app.adapter.SetAdapter;
import com.liftlogic.app.databinding.ActivityWorkoutDetailsBinding;
import com.liftlogic.app.logic.ExerciseCatalog;
import com.liftlogic.app.model.Exercise;
import com.liftlogic.app.model.SetEntry;
import com.liftlogic.app.model.Workout;

import java.util.ArrayList;

/**
 * Shows the sets of one finished workout. A tap on a set lets the user correct it.
 *
 */
public class WorkoutDetailsActivity extends AppCompatActivity {

    /** The key of the workout in Firebase. */
    public static final String EXTRA_KEY = "key";
    private static final int NOTHING = -1;

    private ActivityWorkoutDetailsBinding binding;
    private DatabaseReference workoutRef;
    private ValueEventListener workoutListener;
    private ExerciseCatalog catalog = new ExerciseCatalog();
    private ArrayList<SetEntry> sets = new ArrayList<>();
    private SetAdapter adapter;
    /** The place of the chosen set in the list. */
    private int selectedPosition = NOTHING;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWorkoutDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        adapter = new SetAdapter(this, sets);
        binding.lvSets.setAdapter(adapter);

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String key = getIntent().getStringExtra(EXTRA_KEY);
        workoutRef = FirebaseDatabase.getInstance().getReference("users").child(uid)
                .child("workouts").child(key);
        readWorkout();

        binding.lvSets.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                selectSet(position);
            }
        });
        binding.btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveChanges();
            }
        });
    }

    private void readWorkout() {
        workoutListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Workout workout = snapshot.getValue(Workout.class);
                // The workout is null if it was deleted on another phone.
                if (workout == null) {
                    finish();
                    return;
                }
                binding.tvTitle.setText(workout.getTitle());
                sets.clear();
                sets.addAll(workout.getSets());
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(WorkoutDetailsActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        workoutRef.addValueEventListener(workoutListener);
    }

    private void selectSet(int position) {
        SetEntry set = sets.get(position);
        Exercise exercise = catalog.findById(set.getExerciseId());
        if (exercise == null) {
            return;
        }
        selectedPosition = position;
        binding.tvSelected.setText(exercise.getName());
        binding.etWeight.setText(String.valueOf(set.getWeight()));
        binding.etWeight.setEnabled(exercise.isWeighted());
        binding.etReps.setText(String.valueOf(set.getReps()));
    }

    private void saveChanges() {
        if (selectedPosition == NOTHING) {
            Toast.makeText(this, R.string.choose_set, Toast.LENGTH_SHORT).show();
            return;
        }
        Exercise exercise = catalog.findById(sets.get(selectedPosition).getExerciseId());
        String weightText = binding.etWeight.getText().toString().trim();
        String repsText = binding.etReps.getText().toString().trim();
        SetEntry newSet = exercise.makeSet(weightText, repsText);
        if (newSet == null) {
            Toast.makeText(this, R.string.wrong_set, Toast.LENGTH_LONG).show();
            return;
        }
        workoutRef.child("sets").child(String.valueOf(selectedPosition)).setValue(newSet);
        Toast.makeText(this, R.string.set_changed, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        workoutRef.removeEventListener(workoutListener);
    }
}
