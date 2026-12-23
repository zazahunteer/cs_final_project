package com.liftlogic.app.ui;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;

import com.liftlogic.app.R;
import com.liftlogic.app.databinding.ActivityLibraryBinding;
import com.liftlogic.app.databinding.ItemLibraryExerciseBinding;
import com.liftlogic.app.logic.ExerciseCatalog;
import com.liftlogic.app.model.Exercise;

import java.util.ArrayList;

public class LibraryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityLibraryBinding binding = ActivityLibraryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        ArrayList<Exercise> exercises = new ExerciseCatalog().getAll();
        binding.tvCount.setText(getString(R.string.exercise_count, exercises.size()));
        binding.lvExercises.setAdapter(new ArrayAdapter<Exercise>(this, 0, exercises) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                return makeRow(getItem(position), parent);
            }
        });
    }

    private View makeRow(Exercise exercise, ViewGroup parent) {
        ItemLibraryExerciseBinding row = ItemLibraryExerciseBinding.inflate(
                getLayoutInflater(), parent, false);
        row.tvName.setText(exercise.getName());
        if (exercise.isWeighted()) {
            row.ivIcon.setImageResource(R.drawable.ic_eq_barbell);
            row.tvInfo.setText(getString(R.string.with_weight, exercise.getMuscle()));
        } else {
            row.ivIcon.setImageResource(R.drawable.ic_eq_bodyweight);
            row.tvInfo.setText(getString(R.string.without_weight, exercise.getMuscle()));
        }
        return row.getRoot();
    }
}
