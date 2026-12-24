package com.liftlogic.app.ui;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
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
import com.liftlogic.app.adapter.WorkoutAdapter;
import com.liftlogic.app.databinding.ActivityHistoryBinding;
import com.liftlogic.app.model.Workout;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    private ActivityHistoryBinding binding;
    private DatabaseReference workoutsRef;
    private ValueEventListener workoutsListener;
    private ArrayList<Workout> workouts;
    private WorkoutAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        workouts = new ArrayList<>();
        adapter = new WorkoutAdapter(this, workouts);
        binding.lvWorkouts.setAdapter(adapter);
        binding.lvWorkouts.setEmptyView(binding.emptyView);

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        workoutsRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("workouts");
        readWorkouts();
        setClicks();
    }

    private void readWorkouts() {
        workoutsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                workouts.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Workout workout = child.getValue(Workout.class);
                    workout.setKey(child.getKey());
                    workouts.add(0, workout);
                }
                adapter.notifyDataSetChanged();
                if (workouts.isEmpty()) {
                    binding.tvHelp.setVisibility(View.GONE);
                } else {
                    binding.tvHelp.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HistoryActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        workoutsRef.addValueEventListener(workoutsListener);
    }

    private void setClicks() {
        binding.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        binding.lvWorkouts.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(HistoryActivity.this, WorkoutDetailsActivity.class);
                intent.putExtra(WorkoutDetailsActivity.EXTRA_KEY, workouts.get(position).getKey());
                startActivity(intent);
            }
        });
        binding.lvWorkouts.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                askBeforeDelete(workouts.get(position));
                return true;
            }
        });
    }

    private void askBeforeDelete(Workout workout) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle(R.string.delete_title);
        builder.setMessage(workout.toString());
        builder.setNegativeButton(R.string.cancel, null);
        builder.setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                workoutsRef.child(workout.getKey()).removeValue();
            }
        });
        builder.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        workoutsRef.removeEventListener(workoutsListener);
    }
}
