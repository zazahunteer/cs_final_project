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

    private ActivityWorkoutDetailsBinding binding;
    private DatabaseReference workoutRef;
    private ValueEventListener workoutListener;
    private ExerciseCatalog catalog = new ExerciseCatalog();
    private ArrayList<SetEntry> sets = new ArrayList<>();
    private SetAdapter adapter;
    /** The place of the chosen set in the list. */
    private int selectedPosition;
    /** The open sheet with the weight and the reps. */
    private SetSheet sheet;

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
        binding.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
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
                binding.toolbar.setTitle(workout.getTitle());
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

    /** Opens the sheet with the old numbers of this set. */
    private void selectSet(int position) {
        SetEntry set = sets.get(position);
        Exercise exercise = catalog.findById(set.getExerciseId());
        if (exercise == null) {
            return;
        }
        selectedPosition = position;
        sheet = new SetSheet(this, exercise, set, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveChanges();
            }
        });
        sheet.show(set.toString());
    }

    private void saveChanges() {
        SetEntry newSet = sheet.readSet();
        if (newSet == null) {
            return;
        }
        sheet.close();
        workoutRef.child("sets").child(String.valueOf(selectedPosition)).setValue(newSet);
        Toast.makeText(this, R.string.set_changed, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        workoutRef.removeEventListener(workoutListener);
    }
}
